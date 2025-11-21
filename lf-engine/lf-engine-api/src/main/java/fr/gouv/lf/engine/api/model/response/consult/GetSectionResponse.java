package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.Section;

public class GetSectionResponse extends ConsultResponse {

  private Section section;

  public Section getSection() {
      return section;
  }

  public void setSection(Section section) {
      this.section = section;
  }

}
