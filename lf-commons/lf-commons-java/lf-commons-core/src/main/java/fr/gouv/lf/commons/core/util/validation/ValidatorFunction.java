package fr.gouv.lf.commons.core.util.validation;

import java.util.function.Function;

import fr.gouv.lf.commons.core.Pair;

public abstract class ValidatorFunction<T, U> implements Function<T, Pair<Boolean, U>> {

  protected abstract Pair<Boolean, U> validate(T value);

  @Override
  public final Pair<Boolean, U> apply(T value) {
      switch (mandatoryMode()) {
      case OPTIONAL:
        if (value == null) {
            return Pair.of(true, null);
        }
        if (missing(value)) {
            return Pair.of(true, getDefaultValue(value));
        }
        break;
      case REQUIRED:
        if (missing(value)) {
            if (value == null) {
              return Pair.of(false, null);
            }
            if (missing(value)) {
              return Pair.of(false, getDefaultValue(value));
            }
        }
        break;
      case NONE:
      default:
        break;
      }

      return validate(value);
  }

  public ValidatorFunction<T, U> required() {
      return new ValidatorFunction<T, U>() {
        @Override
        protected Pair<Boolean, U> validate(T value) {
            return ValidatorFunction.this.validate(value);
        }

        @Override
        protected MandatoryMode mandatoryMode() {
            return MandatoryMode.REQUIRED;
        }
      };
  }

  public ValidatorFunction<T, U> optional() {
      return new ValidatorFunction<T, U>() {
        @Override
        protected Pair<Boolean, U> validate(T value) {
            return ValidatorFunction.this.validate(value);
        }

        @Override
        protected MandatoryMode mandatoryMode() {
            return MandatoryMode.OPTIONAL;
        }
      };
  }

  public ValidatorFunction<T, U> noMandatoryMode() {
      return new ValidatorFunction<T, U>() {
        @Override
        protected Pair<Boolean, U> validate(T value) {
            return ValidatorFunction.this.validate(value);
        }

        @Override
        protected MandatoryMode mandatoryMode() {
            return MandatoryMode.NONE;
        }
      };
  }

  protected boolean missing(T value) {
      return value == null;
  }

  protected U getDefaultValue(T value) {
      return null;
  }

  protected MandatoryMode mandatoryMode() {
      return MandatoryMode.OPTIONAL;
  }
}
