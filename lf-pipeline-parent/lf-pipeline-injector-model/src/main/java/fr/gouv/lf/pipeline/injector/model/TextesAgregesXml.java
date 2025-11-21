package fr.gouv.lf.pipeline.injector.model;

import fr.gouv.lf.commons.impl.model.article.DetailLectureChrono;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;

public class TextesAgregesXml implements LecteurChrono {

  private DetailLectureChrono detailLectureChrono;

  @Override
  public DetailLectureChrono detailLectureChrono() {
      return detailLectureChrono;
  }

  public DetailLectureChrono getDetailLectureChrono() {
      return detailLectureChrono;
  }

  public void setDetailLectureChrono(DetailLectureChrono detailLectureChrono) {
      this.detailLectureChrono = detailLectureChrono;
  }

}
