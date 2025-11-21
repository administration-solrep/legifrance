package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.nature.TextNature;

public class ParentChrono {

  private String name;
  private String id;
  private String cid;
  private String cidText;
  private TextNature nature;
  private List<CibleChrono> articlesCibles = new ArrayList<>();
  private List<CibleChrono> sectionsCibles = new ArrayList<>();
  private Date dateDebut;

  private CibleChrono texteCible = null;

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

  public List<CibleChrono> getArticlesCibles() {
      return articlesCibles;
  }

  public List<CibleChrono> getSectionsCibles() {
      return sectionsCibles;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public CibleChrono getTexteCible() {
      return texteCible;
  }

  public void setTexteCible(CibleChrono texteCible) {
      this.texteCible = texteCible;
  }



}
