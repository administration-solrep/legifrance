package fr.gouv.lf.commons.impl.model.chrono;

import java.util.Date;

import fr.gouv.lf.commons.core.enums.nature.TextNature;

public class CibleChrono {

  private String name;
  private String id;
  private String cid;
  private String idParent;
  private String cidParent;
  private String cidText;
  private TextNature nature;
  private String sens;
  private String path;
  private Date dateDebut;
  private Date dateFin;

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

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getIdParent() {
      return idParent;
  }

  public void setIdParent(String idParent) {
      this.idParent = idParent;
  }

  public String getCidParent() {
      return cidParent;
  }

  public void setCidParent(String cidParent) {
      this.cidParent = cidParent;
  }

  public String getCidText() {
      return cidText;
  }

  public void setCidText(String cidText) {
      this.cidText = cidText;
  }

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

  public String getPath() {
      return path;
  }

  public String getSens() {
      return sens;
  }

  public void setSens(String sens) {
      this.sens = sens;
  }

  public void setPath(String path) {
      this.path = path;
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

}
