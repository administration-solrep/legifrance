package fr.gouv.lf.commons.impl.model.chrono;

import java.util.Date;

import fr.gouv.lf.commons.core.enums.nature.TextNature;

public class LiensRelatifs {

  private String name;
  private String id;
  private String idParent;
  private String idText;
  private Date dateVigeur;
  private TextNature nature;

  public String getName() {
      return name;
  }

  public void setName(String name) {
      this.name = name;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getIdParent() {
      return idParent;
  }

  public void setIdParent(String idParent) {
      this.idParent = idParent;
  }

  public String getIdText() {
      return idText;
  }

  public void setIdText(String idText) {
      this.idText = idText;
  }

  public Date getDateVigeur() {
      return dateVigeur;
  }

  public void setDateVigeur(Date dateVigeur) {
      this.dateVigeur = dateVigeur;
  }

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

}
