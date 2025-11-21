package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Modele de reponse utilisee effectuer une requete afin de lister les questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
@Schema(description = "Résultat d'une requête pour lister les questions écrites parlementaires.")
public class QuestionsEcritesParlementairesListResponse extends Response {

  @Schema(description = "Facette listant les types de parlement (Assemblée ou Sénat)")
  private Facet typesParlement;

  @Schema(description = "Liste des résultats de la page")
  private List<EsQuestionsEcritesParlementaires> results = new ArrayList<>();

  @Schema(example = "20", description = "Nombre total de résultats")
  private long totalResultNumber;

  @Schema(example = "45,24 Ko", description = "Taille du fichier avec son unité")
  private String displaySize;

  public Facet getTypesParlement() {
    return typesParlement;
  }

  public void setTypesParlement(Facet typesParlement) {
    this.typesParlement = typesParlement;
  }

  public long getTotalResultNumber() {
    return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
    this.totalResultNumber = totalResultNumber;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public List<EsQuestionsEcritesParlementaires> getResults() {
    return results;
  }

  public void setResults(List<EsQuestionsEcritesParlementaires> results) {
    this.results = results;
  }

}
