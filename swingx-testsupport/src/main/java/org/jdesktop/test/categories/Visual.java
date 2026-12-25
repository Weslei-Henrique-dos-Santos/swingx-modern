package org.jdesktop.test.categories;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * A JUnit 5 category tag to mark tests that require a visual display (non-headless environment).
 * Tests annotated with {@code @Visual} can be excluded in headless CI runs via
 * {@code -Pheadless} or {@code -DexcludedGroups=visual}.
 *
 * @author kschaefer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Tag("visual")
public @interface Visual {}
