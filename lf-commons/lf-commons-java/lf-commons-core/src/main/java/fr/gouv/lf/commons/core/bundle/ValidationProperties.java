/**
 *
 */
package fr.gouv.lf.commons.core.bundle;

/**
 * @author lreignat
 *
 */
public enum ValidationProperties {

  DEFAULT_NULL("default.null"),
  DEFAULT_BLANK("default.blank"),
  DEFAULT_VALUE_INCLUSIVE("default.value.inclusive"),
  DEFAULT_ARRAY_BLANK("default.array.blank"),
  DEFAULT_TRUE("default.true"),
  DEFAULT_INSTANCE("default.instance"),

  ES_CONTEXT_NULL("es.context.null"),

  REQUEST_NULL("request.null"),
  REQUEST_FIELD_NULL("request.field.null"),
  REQUEST_FIELD_BLANK("request.field.blank"),

  RESPONSE_NULL("response.null"),
  RESPONSE_RESULTS_SIZE("response.results.size"),
  RESPONSE_BAD_OPTION("response.bad.option");

  private String propKey;

  private ValidationProperties(String propKey) {
      this.propKey = propKey;
  }

  public String getKey() {
      return this.propKey;
  }
}
