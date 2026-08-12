package dev.omni.commons.crud;

public final class CrudApiSupport {

    private CrudApiSupport() {}

    public static boolean isAllowed(Class<?> controller, CrudApi.Type type) {
        CrudApi annotation = controller.getAnnotation(CrudApi.class);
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
