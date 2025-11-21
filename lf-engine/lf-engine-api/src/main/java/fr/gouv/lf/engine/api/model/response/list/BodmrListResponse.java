package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.bodmr.Bodmr;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les bulletins officiels des décorations, médailles et récompenses")
public class BodmrListResponse extends Response {

  @Schema(description="Facette listant les années disponibles")
  private Facet years;

  @Schema(description="Liste des résultats de la page")
  private List<Bodmr> results = new ArrayList<>();

  @Schema(example="12",description="Nombre de résultats")
  private long totalResultNumber;

  @Schema(example = "45,24 Ko", description = "Taille du fichier avec son unité")
  private String displaySize;

  @Schema(description = "Liste des metadata concernant les pdfs")
  private List<PdfMetadata> pdfMetadatas = new ArrayList<>();
  // Accesseurs / Mutateurs

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public long getTotalResultNumber() {
    return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
    this.totalResultNumber = totalResultNumber;
  }

  public Facet getYears() {
    return years;
  }

  public void setYears(Facet years) {
    this.years = years;
  }

  public List<Bodmr> getResults() {
    return results;
  }

  public void setResults(List<Bodmr> results) {
    this.results = results;
  }

  public List<PdfMetadata> getPdfMetadatas() {
    return pdfMetadatas;
  }

  public void setPdfMetadatas(List<PdfMetadata> pdfMetadatas) {
    this.pdfMetadatas = pdfMetadatas;
  }
}
