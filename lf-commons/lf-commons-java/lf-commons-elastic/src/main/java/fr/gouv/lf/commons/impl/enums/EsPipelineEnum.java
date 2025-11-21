package fr.gouv.lf.commons.impl.enums;

import fr.gouv.lf.commons.es.config.IPipeline;

public enum EsPipelineEnum implements IPipeline {

  ATTACHMENT("attachment");

  private String id;

  @Override
  public String getId() {
      return id;
  }

  private EsPipelineEnum(String id) {
      this.id = id;
  }

}
