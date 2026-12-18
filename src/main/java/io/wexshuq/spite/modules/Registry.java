package io.wexshuq.spite.modules;


import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Registry {

    String name() default "null";
    String description() default "null";
    Category category() default Category.COMBAT;
    int bind () default -1;

}
