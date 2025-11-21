package fr.gouv.lf.commons.core.enums.notification;

public enum MailTypeEnum {

  CREATION_COMPTE("e1e57110-85e7-11e8-a518-51ab8b973df7");

  private final String templateId;

  private MailTypeEnum(String templateId) {
      this.templateId = templateId;
  }

  public String getTemplateId() {
      return templateId;
  }

}
