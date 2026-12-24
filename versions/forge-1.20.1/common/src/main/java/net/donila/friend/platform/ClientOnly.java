package net.donila.friend.platform;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks code that only exists on the client.
 *
 * <p>The shared sources compile into a single jar for both sides, so this marker is what
 * tells a reader (and, later, a Forge module) that the annotated class must never be
 * loaded on a dedicated server. It replaces the loader-specific environment annotation
 * so that nothing under {@code common/} depends on a loader API.
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.CONSTRUCTOR})
public @interface ClientOnly {
}
