package test.java.com.example.task.presentation.controller;

import org.springframework.security.test.context.support.WithSecurityContext;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = test.java.com.example.task.presentation.controller.WithMockCustomUserSecurityContextFactory.class)
public @interface WithMockCustomUser {
    String userId() default "00000000-0000-0000-0000-000000000001";
}