package org.agent.aigccore.aop;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OpLog {
    String module() default "";
    String action() default "";
    String level() default "INFO";
}



