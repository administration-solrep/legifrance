/**
 *
 */
package fr.gouv.lf.commons.core.bundle;

/**
 * @author lreignat
 *
 */
public enum DataValidationProperties {

  DEFAULT_NULL("data.default.null"),
  DEFAULT_BLANK("data.default.blank"),
  DEFAULT_ARRAY_BLANK("data.default.array.blank"),
  DEFAULT_TRUE("data.default.true"),
  DEFAULT_INSTANCE("data.default.instance"),

  DATA_ID_UNKNOWN("data.field.id.unkown"),
  DATA_PARAM_NOT_STRING("data.field.param.not.string"),
  DATA_PARAM_NOT_POSITIVE_NUMBER("data.field.param.not.positive.number"),
  DATA_FIELD_INCORRECT("data.field.incorrect"),
  DATA_FIELD_NULL("data.field.null"),
  DATA_FIELD_EMPTY("data.field.empty"),

  DATA_FIELD_DATE_DEFAULT("data.field.date.default"),
  DATA_FIELD_DATE_ISO("data.field.date.iso"),
  DATA_FIELD_DATE_FORMAT("data.field.date.format"),
  DATA_FIELD_DATE_RANGE("data.field.date.range")

  ;
  private String propKey;

  private DataValidationProperties(String propKey) {
      this.propKey = propKey;
  }

  public String getKey() {
      return this.propKey;
  }
}
