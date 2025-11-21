package fr.gouv.lf.engine.api.model.request.list;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.impl.enums.sort.LODAListSort;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Requête paginée pour lister les textes Lois, Décrets, Arrêtés")
public class LODAListRequest extends PaginatedListRequest {

  @Schema(example="PUBLICATION_DATE_ASC",description="Ordre de tri")
  private LODAListSort sort;

  @Schema(example="PUBLICATION_DATE_ASC",description="Ordre de tri")
  private LODAListSort secondSort;

  @Schema(example="[\"VIGUEUR\", \"ABROGE\", \"VIGUEUR_DIFF\"]",description="Liste des états juridiques à filtrer")
  private List<EtatJuridique> legalStatus = new ArrayList<>();

  @Schema(example="[\"LOI\", \"ORDONNANCE\", \"DECRET\"]",description="Liste des natures à filtrer")
  private List<LODANature> natures = new ArrayList<>();

  @Schema(description="Date ou période de signature")
  private DatePeriod signatureDate;

  @Schema(description="Date ou période de publication")
  private DatePeriod publicationDate;

  public LODAListRequest() {
      super();
  }

  public LODAListRequest(PaginatedListRequest request) {
      setPageNumber(request.getPageNumber());
      setPageSize(request.getPageSize());
  }

  public LODAListSort getSort() {
      return sort;
  }

  public void setSort(LODAListSort sort) {
      this.sort = sort;
  }

  public LODAListSort getSecondSort() {
      return secondSort;
  }

  public void setSecondSort(LODAListSort secondSort) {
      this.secondSort = secondSort;
  }

  public List<EtatJuridique> getLegalStatus() {
      return legalStatus;
  }

  public List<LODANature> getNatures() {
      return natures;
  }

  public DatePeriod getSignatureDate() {
      return signatureDate;
  }

  public void setSignatureDate(DatePeriod signatureDate) {
      this.signatureDate = signatureDate;
  }

  public DatePeriod getPublicationDate() {
      return publicationDate;
  }

  public void setPublicationDate(DatePeriod publicationDate) {
      this.publicationDate = publicationDate;
  }

  @Override
  public LODAListRequest copy() {
      PaginatedListRequest request = super.copy();
      LODAListRequest codeRequest = new LODAListRequest(request);

      codeRequest.setSort(this.sort);
      codeRequest.getLegalStatus().addAll(this.legalStatus);
      codeRequest.getNatures().addAll(this.natures);
      codeRequest.setPublicationDate(this.publicationDate);
      codeRequest.setSignatureDate(this.signatureDate);

      return codeRequest;
  }

}
