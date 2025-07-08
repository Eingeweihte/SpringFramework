package der.eingeweihte.newsportal.aspect.annotation;

import der.eingeweihte.newsportal.aspect.OwnerVerifierAspect;
import der.eingeweihte.newsportal.aspect.TokenVerifierAspect;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Certify user permissions before invoke the annotated method.
 *
 * @see OwnerVerifierAspect
 * @see TokenVerifierAspect
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Authenticate { }
