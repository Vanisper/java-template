package dev.omni.commons.crud;

import org.springframework.core.annotation.AnnotationUtils;

public final class CrudApiSupport {

    private CrudApiSupport() {}

    public static boolean isAllowed(Class<?> controller, CrudApi.Type type) {
        CrudApi annotation = AnnotationUtils.findAnnotation(controller, CrudApi.class);
        if (annotation == null) {
            return true;
        }
        if (annotation.include().length > 0) {
            for (CrudApi.Type included : annotation.include()) {
                if (included == type) {
                    return true;
                }
            }
            return false;
        }
        for (CrudApi.Type excluded : annotation.exclude()) {
            if (excluded == type) {
                return false;
            }
        }
        return true;
    }
}
