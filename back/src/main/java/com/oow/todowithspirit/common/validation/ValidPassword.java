package com.oow.todowithspirit.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * 비밀번호 정책: 8~20자, 영문·숫자·특수문자 중 2가지 이상 포함.
 * 공백과 한글 등 그 외 문자는 허용하지 않는다. null은 통과(@NotBlank로 따로 검사).
 */
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordPolicyValidator.class)
public @interface ValidPassword {

    String message() default "Password must be 8-20 characters and contain at least 2 of letters, numbers, and special characters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
