package dev.omni.commons.crud;

import jakarta.persistence.Transient;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class QueryHelper {

    private QueryHelper() {}

    public enum Mode {
        EQUAL, LIKE_PREFIX, LIKE_CONTAINS
    }

    public record Criterion(String path, Mode mode, Object value) {}

    public static List<Criterion> describe(Object filter) {
        if (filter == null) {
            return List.of();
        }
        List<Criterion> criteria = new ArrayList<>();
        for (Field field : allFields(filter.getClass())) {
            field.setAccessible(true);
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (field.isAnnotationPresent(Transient.class)) {
                continue;
            }
            if (Collection.class.isAssignableFrom(field.getType())) {
                continue;
            }
            Object value;
            try {
                value = field.get(filter);
            } catch (IllegalAccessException e) {
                continue;
            }
            if (value == null) {
                continue;
            }
            if (value instanceof String s) {
                if (s.isEmpty()) {
                    continue;
                }
                Search search = field.getAnnotation(Search.class);
                if (search != null) {
                    if (search.fullLike()) {
                        criteria.add(new Criterion(field.getName(), Mode.LIKE_CONTAINS, s));
                    } else {
                        criteria.add(new Criterion(field.getName(), Mode.LIKE_PREFIX, s));
                    }
                } else {
                    criteria.add(new Criterion(field.getName(), Mode.EQUAL, s));
                }
            } else if (value instanceof Number || value instanceof Boolean) {
                criteria.add(new Criterion(field.getName(), Mode.EQUAL, value));
            } else {
                Object id = invokeGetId(value);
                if (id != null) {
                    criteria.add(new Criterion(field.getName() + ".id", Mode.EQUAL, id));
                }
            }
        }
        return criteria;
    }

    public static <E> Specification<E> toSpecification(E filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }
            List<Criterion> criteria = describe(filter);
            if (criteria.isEmpty()) {
                return cb.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>();
            for (Criterion c : criteria) {
                Path<?> path = resolvePath(root, c.path());
                switch (c.mode()) {
                    case EQUAL -> predicates.add(cb.equal(path, c.value()));
                    case LIKE_PREFIX -> predicates.add(cb.like(path.as(String.class), c.value() + "%"));
                    case LIKE_CONTAINS -> predicates.add(cb.like(path.as(String.class), "%" + c.value() + "%"));
                }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Sort resolveSort(Class<?> entityClass, String field, String direction) {
        Sort.Direction dir;
        if ("ASC".equalsIgnoreCase(direction)) {
            dir = Sort.Direction.ASC;
        } else if ("DESC".equalsIgnoreCase(direction)) {
            dir = Sort.Direction.DESC;
        } else {
            dir = Sort.Direction.DESC;
        }
        if (!isPersistentField(entityClass, field)) {
            return Sort.by(Sort.Direction.DESC, "id");
        }
        return Sort.by(dir, field);
    }

    private static Object invokeGetId(Object value) {
        Method getId = findGetIdMethod(value.getClass());
        if (getId == null) {
            return null;
        }
        try {
            getId.setAccessible(true);
            return getId.invoke(value);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Method findGetIdMethod(Class<?> type) {
        try {
            return type.getMethod("getId");
        } catch (NoSuchMethodException e) {
            try {
                return type.getDeclaredMethod("getId");
            } catch (NoSuchMethodException e2) {
                return null;
            }
        }
    }

    private static Path<?> resolvePath(Root<?> root, String path) {
        String[] parts = path.split("\\.");
        Path<?> current = root.get(parts[0]);
        for (int i = 1; i < parts.length; i++) {
            current = current.get(parts[i]);
        }
        return current;
    }

    private static boolean isPersistentField(Class<?> entityClass, String fieldName) {
        for (Class<?> c = entityClass; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getName().equals(fieldName)
                        && !Modifier.isStatic(field.getModifiers())
                        && !field.isAnnotationPresent(Transient.class)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<Field> allFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                fields.add(field);
            }
        }
        return fields;
    }
}
