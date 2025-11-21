
package fr.gouv.lf.commons.core.util.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.function.Function;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;

import com.google.common.base.Supplier;
import com.google.common.collect.Iterables;
import com.google.common.collect.ObjectArrays;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.bundle.DataValidationProperties;
import fr.gouv.lf.commons.core.bundle.ValidationMessages;
import fr.gouv.lf.commons.core.exceptions.DataValidationException;

/**
 * Utilities class for data validation
 *
 * This class define several validate method in order to mak validation. All this method are
 * generics with T for the input value and U validation result objects
 *
 * @author flacreuse
 * @author lreignat
 *
 */
public final class DataValidationUtil {

  /**
   * This is a final class, and can not instanciate this
   */
  private DataValidationUtil() {
      super();
  }

  /**
   * Validate id field
   *
   * @param id
   * @return
   */
  public static final <T extends CharSequence> T validateId(T id) {
      return validate(id, StringValidator.id(),
            Pair.values(DataValidationProperties.DATA_ID_UNKNOWN, id));
  }

  public static final Date validateDate(String date, String pattern, Action action,
        String fieldName) {

      if (Action.DATE_ISO.equals(action)) {
        return validate(date, StringValidator.dateIso(),
              Pair.values(DataValidationProperties.DATA_FIELD_DATE_ISO, fieldName));
      }

      if (Action.DATE.equals(action)) {
        return validate(date, StringValidator.date(),
              Pair.values(DataValidationProperties.DATA_FIELD_DATE_DEFAULT, fieldName));
      }

      return validate(date, StringValidator.date(pattern),
            Pair.values(DataValidationProperties.DATA_FIELD_DATE_FORMAT, fieldName));
  }

  public static final String validatePeriod(String period, String fieldName) {

      return validate(period, StringValidator.dateRange(),
            Pair.values(DataValidationProperties.DATA_FIELD_DATE_RANGE, fieldName));
  }

  public static final <T extends CharSequence> T validateText(T texte, Action action,
        String fieldName) {

      if (Action.NOT_EMPTY.equals(action)) {
        return validate(texte, StringValidator.notEmpty(),
              Pair.values(DataValidationProperties.DATA_FIELD_EMPTY, fieldName));
      }

      if (Action.POSITIVE_NUMBER.equals(action)) {
        return validate(texte, "[0-9]",
              Pair.values(DataValidationProperties.DATA_PARAM_NOT_POSITIVE_NUMBER, fieldName));
      }

      return validate(texte, StringValidator.texte(),
            Pair.values(DataValidationProperties.DATA_PARAM_NOT_STRING, fieldName));
  }

  public static final String[] validateText(String[] textes, Action action) {

      if (Action.NOT_EMPTY.equals(action)) {
        return validate(textes, String.class, StringValidator.notEmpty(), null);
      }

      return validate(textes, String.class, StringValidator.texte(), null);
  }

  public static Boolean validateBool(String value) {
      return validate(value, StringValidator.bool(), null);
  }

  public static <T> T validateAlways(T data) {
      return validate(data, CommonValidator.none(), null);
  }

  /**
   * Validate that input value match the String regexp representation
   *
   * @param value
   * @param regex
   * @return
   * @see #validate(CharSequence, Pattern)
   */
  public static final <T extends CharSequence> T validate(T value, String regex,
        Pair<DataValidationProperties, Object[]> message) {
      return validate(value, Pattern.compile(regex), message);
  }

  /**
   * Validate that input value match the Pattern
   *
   * @param value
   * @param pattern
   * @return
   */
  public static final <T extends CharSequence> T validate(T value, Pattern pattern,
        Pair<DataValidationProperties, Object[]> message) {
      return validate(value, StringValidator.regex(pattern), message);
  }

  /**
   * Validates that any value in {@code Iterable} are valid and return {@code Collection} of valid
   * results
   *
   * @param values
   * @param collectionSupplier
   * @param function
   * @return
   * @see #validate(Object, Function)
   */
  public static final <T, U> Collection<U> validate(Iterable<T> values,
        Supplier<Collection<U>> collectionSupplier, Function<? super T, Pair<Boolean, U>> function,
        Pair<DataValidationProperties, Object[]> message) {
      Collection<U> collection = collectionSupplier.get();
      if (values == null) {
        return collection;
      }
      for (T value : values) {
        U result = validate(value, function, message);
        if (result != null) {
            collection.add(result);
        }
      }
      return collection;
  }

  /**
   * Validates that any values in Array are valid and return {@code Collection} of valid results
   *
   * @param values
   * @param function
   * @return
   * @see #validate(Object[], Supplier, Function)
   */
  public static final <T, U> U[] validate(T[] values, Class<U> clazz,
        Function<? super T, Pair<Boolean, U>> function,
        Pair<DataValidationProperties, Object[]> message) {
      if (values == null) {
        return ObjectArrays.newArray(clazz, 0);
      }
      return Iterables.toArray(validate(values, ArrayList::new, function, message), clazz);
  }

  /**
   * Validates that any values in Array are valid and return {@code Collection} of valid results
   *
   * @param values
   * @param collectionSupplier
   * @param function
   * @return
   * @see #validate(Iterable, Supplier, Function)
   */
  public static final <T, U> Collection<U> validate(T[] values,
        Supplier<Collection<U>> collectionSupplier, Function<? super T, Pair<Boolean, U>> function,
        Pair<DataValidationProperties, Object[]> message) {
      return validate(Arrays.asList(values), collectionSupplier, function, message);
  }

  /**
   * Validate that value is valid and return the result
   *
   * @param value
   * @param function
   * @return
   */
  public static final <T, U> U validate(T value, Function<? super T, Pair<Boolean, U>> function,
        Pair<DataValidationProperties, Object[]> message) {
      if (function == null) {
        throw new IllegalStateException("Le paramètre function ne peut pas être null.");
      }
      Pair<Boolean, U> result = function.apply(value);
      if (!Boolean.TRUE.equals(result.getLeft())) {
        throw new DataValidationException(getErrorMessage(message, value.toString()));
      }
      return result.getRight();
  }

  private static final String getErrorMessage(Pair<DataValidationProperties, Object[]> message,
        String value) {

      if (message != null && ValidationMessages.contains(message.getLeft().getKey())) {
      String msg = ValidationMessages.getMessage(message.getLeft().getKey(), message.getRight());

      // [ALM-529][Mantis-12746] : encoder en htmlEntities pour eviter l'exécution des scripts JS
      if(StringUtils.isNotEmpty(msg)) {
        msg = StringEscapeUtils.escapeHtml4(msg);
      }

        return msg;
      }

      return String.format("Erreur lors de la validation de la donnée '%s'", StringEscapeUtils.escapeHtml4(value));
  }

  public enum Action {
      DATE_ISO,
      DATE,
      DATE_RANGE,
      REGEXP,
      ID,
      EMPTY,
      NOT_EMPTY,
      POSITIVE_NUMBER,
      TEXT,
      BOOL;
  }

}
