package com.sd.common.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StatusValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidStatus {
    String message() default "无效的状态值";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    int[] values() default {};
} 