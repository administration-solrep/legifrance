package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Version {

  private Date dateDebut;
  private List<ArticleModificateur> articlesModificateurs = new ArrayList<>();

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public List<ArticleModificateur> getArticlesModificateurs() {
      return articlesModificateurs;
  }

}
