package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.nature.TextNature;

public class ArticleModificateur {

  private String title;
  private String id;
  private TextNature nature;
  private Date dateDebutCible;
  private List<ActionChrono> actions = new ArrayList<>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

  public List<ActionChrono> getActions() {
      return actions;
  }

  public Date getDateDebutCible() {
      return dateDebutCible;
  }

  public void setDateDebutCible(Date dateDebutCible) {
      this.dateDebutCible = dateDebutCible;
  }

}
