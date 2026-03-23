package com.ntu.meetup.filter;

import jakarta.ws.rs.NameBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * JAX-RS {@link NameBinding} annotation used to mark resource methods or
 * classes that require a valid session token.
 *
 * <p>When applied to a resource method (or an entire resource class),
 * Jersey automatically routes the request through
 * {@link AuthenticationFilter} before invoking the resource. Methods
 * without this annotation are publicly accessible.</p>
 *
 * <p>Usage:</p>
 * <pre>
 *   &#64;GET
 *   &#64;Secured
 *   &#64;Path("/profile")
 *   public Response getProfile(&#64;Context ContainerRequestContext ctx) { ... }
 * </pre>
 */
@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Secured {
}
