package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "réponse de consultation d'une liste de sections par son Chronical CID")
public class GetListSectionResponse extends Response {

  @Schema(description="Liste des sections")
  private List<Section> listSection = new ArrayList<>();

  public  List<Section> getListSection() {
      return listSection;
  }

  public void setListSection(List<Section> listSection) {
      this.listSection = listSection;
  }

}
