package fr.gouv.lf.commons.core.util.validation;

import fr.gouv.lf.commons.core.Pair;

public class CommonValidator {

  private static final ValidatorFunction<Object, Object> ALWAYS_TRUE = new ValidatorFunction<Object, Object>() {
      @Override
      protected Pair<Boolean, Object> validate(Object value) {
        return Pair.of(true, value);
      }
  };

  private static final ValidatorFunction<Object, Object> ALWAYS_FALSE = new ValidatorFunction<Object, Object>() {
      @Override
      protected Pair<Boolean, Object> validate(Object value) {
        return Pair.of(false, value);
      }
  };

  public static final <T> ValidatorFunction<T, T> none() {
      return alwaysTrue();
  }

  @SuppressWarnings("unchecked")
  public static final <T> ValidatorFunction<T, T> alwaysTrue() {
      return (ValidatorFunction<T, T>) ALWAYS_TRUE;
  }

  @SuppressWarnings("unchecked")
  public static final <T> ValidatorFunction<T, T> alwaysFalse() {
      return (ValidatorFunction<T, T>) ALWAYS_FALSE;
  }

  protected CommonValidator() {
  }

}
