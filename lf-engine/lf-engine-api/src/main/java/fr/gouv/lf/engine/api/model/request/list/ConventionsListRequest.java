package fr.gouv.lf.engine.api.model.request.list;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Requête paginée pour lister les conventions collectives")
public class ConventionsListRequest extends PaginatedListRequest {

  @Schema(example="DATE_PUBLI_ASC",description="Ordre de tri")
  private ConventionsListSort sort;

  @Schema(example="ID_ASC",description="Ordre de tri")
  private ConventionsListSort secondSort;

  @Schema(example="489",description="IDCC permettant de filtrer le résultat")
  private String idcc;

  @Schema(example="Industrie",description="Texte à rechercher dans les titres permettant de filtrer le résultat")
  private String titre;

  @Schema(example="[\"VIGUEUR\", \"ABROGE\", \"VIGUEUR_DIFF\"]",description="Liste des états juridique à filtrer")
  private List<EtatJuridique> legalStatus = new ArrayList<>();

  @Schema(example="[\"ABATTOIRS\", \"CHAUX HYDRAULIQUES\"]",description="Liste des mots clés à filtrer")
  private List<String> keyWords = new ArrayList<>();

  private List<TextesBase> textesBase = new ArrayList<>();

  public ConventionsListRequest() {
      super();
  }

  public ConventionsListRequest(PaginatedListRequest request) {
      setPageNumber(request.getPageNumber());
      setPageSize(request.getPageSize());
  }

  public ConventionsListSort getSort() {
      return sort;
  }

  public void setSort(ConventionsListSort sort) {
      this.sort = sort;
  }

  public ConventionsListSort getSecondSort() {
      return secondSort;
  }

  public void setSecondSort(ConventionsListSort secondSort) {
      this.secondSort = secondSort;
  }

  public List<EtatJuridique> getLegalStatus() {
      return legalStatus;
  }

  public List<String> getKeyWords() {
      return keyWords;
  }

  public List<TextesBase> getTextesBase() {
        return textesBase;
    }

  public String getIdcc() {
    return idcc;
  }

  public void setIdcc(String idcc) {
    this.idcc = idcc;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }


  @Override
  public ConventionsListRequest copy() {
      PaginatedListRequest request = super.copy();
      ConventionsListRequest conventionsRequest = new ConventionsListRequest(request);

      conventionsRequest.setSort(this.sort);
      conventionsRequest.setIdcc(this.idcc);
      conventionsRequest.setTitre(this.titre);
      conventionsRequest.getKeyWords().addAll(this.keyWords);
      conventionsRequest.getLegalStatus().addAll(this.legalStatus);
      conventionsRequest.getTextesBase().addAll(this.textesBase);
      return conventionsRequest;
  }

}
