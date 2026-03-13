package com.mobile.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to attach metadata to test methods.
 * Values are picked up by TestListener and added to Extent Reports.
 *
 * Usage:
 *   @TestMetadata(author = "John", module = "Login", feature = "Authentication")
 *   @Test
 *   public void testValidLogin() { ... }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TestMetadata {

    String author() default "SDET Team";

    String module() default "";

    String feature() default "";

    String priority() default "MEDIUM";
}
