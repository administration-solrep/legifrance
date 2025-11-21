package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.nature.TextNature;

public class Article {

  private String name;
  private String id;
  private String idParent;
  private String idText;
  private TextNature nature;
  private Date dateDebut;
  private Date dateFin;
  private List<Modification> modifications = new ArrayList<>();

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

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public List<Modification> getModifications() {
      return modifications;
  }

}
