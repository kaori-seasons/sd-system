package com.sd.common.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class StatusValidator implements ConstraintValidator<ValidStatus, Integer> {
    
    private int[] validValues;
    
    @Override
    public void initialize(ValidStatus constraintAnnotation) {
        this.validValues = constraintAnnotation.values();
    }
    
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // 允许null值，如果需要必填，使用@NotNull注解
        }
        
        for (int validValue : validValues) {
            if (value == validValue) {
                return true;
            }
        }
        
        return false;
    }
} 