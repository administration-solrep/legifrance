/**
 *
 */
package fr.gouv.lf.commons.core.util;

import java.util.Optional;

import org.apache.commons.lang3.Validate;

import fr.gouv.lf.commons.core.bundle.ValidationMessages;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.exceptions.ValidationException;

/**
 * This class is a wrapper of commons.lang3.Validate
 *
 * @author lreignat
 */
public class EngineValidate {

  private EngineValidate() {
      super();
  }

  /**
   * Validate that the specified argument character sequence is not blank. A blank value is : -
   * {@code null} - length of the {@code CharSequence} equals to 0 - empty - whitespace only
   *
   * @param <T>
   *           Represents a {@code CharSequence} object
   *
   * @param chars
   *           the character sequence to check
   * @param message
   *           the {@link String#format(String, Object...)} exception message if invalid, not null
   * @param values
   *           the optional values for the formatted exception message, null array not recommended
   * @return the validated {@code CharSequence}
   * @throws {@link
   *            ValidationException} if the specified {@code CharSequence} is not valid
   *
   * @see Validate#notBlank(CharSequence, String, Object...)
   */
  public static <T extends CharSequence> T notBlank(final T chars,
        final ValidationProperties property, final Object... values) {

      try {
        notNull(chars, property, values);
        Validate.notBlank(chars);
      } catch (IllegalArgumentException iae) {
        throwError(ValidationProperties.DEFAULT_BLANK, Optional.of(property), values);
      }

      return chars;
  }

  /**
   * Call {@link #notBlank(CharSequence, String, Object...)} with defaultl message
   *
   * @see #notBlank(CharSequence, String, Object...)
   * @see Validate#notBlank(CharSequence)
   */
  public static <T extends CharSequence> T notBlank(final T chars) {
      return notBlank(chars, null);
  }

  // -- notNull
  /**
   * Validate that the specified argument object is not null.
   *
   * @param <T>
   *           the object type
   * @param object
   *           the object to check
   * @param message
   *           the {@link String#format(String, Object...)} exception message if invalid, not null
   * @param values
   *           the optional values for the formatted exception message, null array not recommended
   * @return the validated {@code Object}
   *
   * @throws {@code
   *            ValidationException} if the object is {@code null}
   */
  public static <T> T notNull(final T object, final ValidationProperties property,
        final Object... values) {

      try {
        Validate.notNull(object);
      } catch (NullPointerException npe) {
        throwError(ValidationProperties.DEFAULT_NULL, Optional.of(property), values);
      }

      return object;
  }

  /**
   * Call {@link #notNull(CharSequence, String, Object...)} with defaultl message
   *
   * @see #notNull(CharSequence, String, Object...)
   * @see Validate#notNull(CharSequence)
   */
  public static <T> T notNull(final T object) {
      return notNull(object, ValidationProperties.REQUEST_FIELD_NULL);
  }

  // -- inclusiveBetween
  public static void inclusiveBetween(final Long start, Long end, Long value,
        ValidationProperties property, Object... params) {
      try {
        Validate.inclusiveBetween(start, end, value);
      } catch (IllegalArgumentException iae) {
        throwError(ValidationProperties.DEFAULT_VALUE_INCLUSIVE, Optional.of(property), params);
      }
  }

  /**
   * @param start
   * @param end
   * @param value
   * @see Validate#inclusiveBetween(long, long, long)
   */
  public static void inclusiveBetween(final long start, final long end, final long value) {
      inclusiveBetween(start, end, value, null);
  }

  // --notEmpty

  /**
   *
   * @param array
   * @return
   */
  public static <T> T[] notEmpty(final T[] array) {
      return notEmpty(array, ValidationProperties.DEFAULT_ARRAY_BLANK);
  }

  /**
   *
   * @param array
   * @param message
   * @param values
   * @return
   */
  public static <T> T[] notEmpty(final T[] array, final ValidationProperties property,
        final Object... values) {
      notNull(array);

      try {
        Validate.notEmpty(array);
      } catch (IllegalArgumentException iae) {
        throwError(ValidationProperties.DEFAULT_ARRAY_BLANK, Optional.of(property), values);
      }

      return array;
  }

  // -- isTrue
  /**
   *
   * @param expression
   */
  public static void isTrue(final boolean expression) {
      isTrue(expression, ValidationProperties.DEFAULT_TRUE);
  }

  /**
   *
   * @param expression
   * @param message
   * @param values
   */
  public static void isTrue(final boolean expression, final ValidationProperties property,
        final Object... values) {

      try {
        Validate.isTrue(expression);
      } catch (IllegalArgumentException iae) {
        throwError(ValidationProperties.DEFAULT_TRUE, java.util.Optional.of(property), values);
      }
  }

  // isInstanceOf
  // ---------------------------------------------------------------------------------
  /**
   *
   * @param expected
   * @param actual
   */
  public static void isInstanceOf(final Class<?> expected, final Object actual) {
      isInstanceOf(expected, actual, null);
  }

  public static void isInstanceOf(final Class<?> expected, final Object actual,
        ValidationProperties property, Object... params) {

      try {
        Validate.isInstanceOf(expected, actual);
      } catch (IllegalArgumentException iae) {
        throwError(ValidationProperties.DEFAULT_INSTANCE, Optional.of(property), params);
      }
  }

  /**
   * Throw an ValidationException Throw property message if not null defaultProperty message
   * otherwise
   *
   * @param defaultProperty
   * @param property
   * @param params
   */
  private static void throwError(ValidationProperties defaultProperty,
        Optional<ValidationProperties> property, Object... params) {

      ValidationProperties currentPorperty = property.orElse(null);

      if (currentPorperty == null) {
        currentPorperty = defaultProperty;
      }

      String exMessage = getMessage(currentPorperty.getKey(), params);

      throw new ValidationException(exMessage, currentPorperty.name());

  }

  private static String getMessage(String propertyKey, Object... params) {
      return ValidationMessages.getMessage(propertyKey, params);
  }

}
