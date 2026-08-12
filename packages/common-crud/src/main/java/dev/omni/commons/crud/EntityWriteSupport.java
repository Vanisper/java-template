package dev.omni.commons.crud;

import jakarta.persistence.Transient;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public final class EntityWriteSupport {

    private EntityWriteSupport() {}

    public static void excludeReadOnly(Object entity) {
        for (Field field : allFields(entity.getClass())) {
            if (field.isAnnotationPresent(ReadOnly.class)) {
                setField(entity, field, null);
            }
        }
    }

    public static void copyNonNull(Object source, Object target) {
        for (Field field : allFields(source.getClass())) {
            if (shouldSkip(field)) {
                continue;
            }
            Object value = getField(source, field);
            if (value != null) {
                setField(target, field, value);
            }
        }
    }

    private static boolean shouldSkip(Field field) {
        if (Modifier.isStatic(field.getModifiers())) {
            return true;
        }
        if ("id".equals(field.getName())) {
            return true;
        }
        if (field.isAnnotationPresent(ReadOnly.class)) {
            return true;
        }
        return field.isAnnotationPresent(Transient.class);
    }

    private static Iterable<Field> allFields(Class<?> type) {
        java.util.List<Field> fields = new java.util.ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    private static Object getField(Object target, Field field) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read field: " + field.getName(), e);
        }
    }

    private static void setField(Object target, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot write field: " + field.getName(), e);
        }
    }
}
