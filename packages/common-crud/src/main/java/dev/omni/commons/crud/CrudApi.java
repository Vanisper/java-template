package dev.omni.commons.crud;

import java.lang.annotation.*;

/**
 * 控制 Controller 暴露的 CRUD 接口
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CrudApi {

    Type[] include() default {};

    Type[] exclude() default {};

    enum Type {
        CREATE, UPDATE, DELETE, GET, LIST, PAGE
    }
}
