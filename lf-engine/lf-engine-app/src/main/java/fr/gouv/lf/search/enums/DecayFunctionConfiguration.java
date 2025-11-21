package fr.gouv.lf.search.enums;

import fr.gouv.lf.search.util.BoostConfiguration;

public enum DecayFunctionConfiguration {

  EXPONENTIAL
  ;

  private static final String KEY_FORMAT = "DECAY_FUNCTION.%s.%s";

  private Object scale;
  private Object offset;
  private Double decay;

  public Object getScale() {
      if (scale == null) {
        scale = BoostConfiguration.getKey(Object.class, decayFunctionKey("scale"), "10000d");
      }
      return scale;
  }

  public Object getOffset() {
      if (offset == null) {
        offset = BoostConfiguration.getKey(Object.class, decayFunctionKey("offset"), 0);
      }
      return offset;
  }

  public Double getDecay() {
      if (decay == null) {
        decay = BoostConfiguration.getKey(Double.class, decayFunctionKey("decay"), 0.5d);
      }
      return decay;
  }

  private String decayFunctionKey(String key) {
      return String.format(KEY_FORMAT, this.name(), key);
  }

}
