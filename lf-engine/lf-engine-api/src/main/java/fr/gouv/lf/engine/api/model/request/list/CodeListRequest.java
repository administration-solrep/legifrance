package fr.gouv.lf.engine.api.model.request.list;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.enums.sort.CodeListSort;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Requête paginée pour lister les codes")
public class CodeListRequest extends PaginatedListRequest {

  @Schema(example="TITLE_ASC",description="Ordre de tri")
  private CodeListSort sort;

  @Schema(example="[\"VIGUEUR\", \"ABROGE\", \"VIGUEUR_DIFF\"]",description="Liste des états juridiques à filtrer")
  private List<EtatJuridique> states = new ArrayList<>();

  @Schema(example="Code civil",description="Titre de code à chercher")
  private String codeName;

  public CodeListRequest() {
      super();
  }

  public CodeListRequest(PaginatedListRequest request) {
      setPageNumber(request.getPageNumber());
      setPageSize(request.getPageSize());
  }

  public CodeListSort getSort() {
      return sort;
  }

  public void setSort(CodeListSort sort) {
      this.sort = sort;
  }

  public List<EtatJuridique> getStates() {
      return states;
  }

  public String getCodeName() {
      return codeName;
  }

  public void setCodeName(String codeName) {
      this.codeName = codeName;
  }

  @Override
  public CodeListRequest copy() {
      PaginatedListRequest request = super.copy();
      CodeListRequest codeRequest = new CodeListRequest(request);

      codeRequest.setSort(this.sort);
      codeRequest.getStates().addAll(this.states);
      codeRequest.setCodeName(this.codeName);
      return codeRequest;
  }

}
