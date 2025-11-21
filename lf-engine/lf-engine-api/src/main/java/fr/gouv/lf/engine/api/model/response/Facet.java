package fr.gouv.lf.engine.api.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Objet de transport pour les facettes et leurs valeurs
 *
 * @author gsimonet
 *
 */
@Schema(description = "Objet représentant une facette")
public class Facet {

  @Schema(example="JURIDICTION_NATURE",description="Nom de la facette")
  private String facetElem;
  /**
   * Champ sur lequel s'applique la facettes
   */
  @Schema(example="natureJuridiction",description="Nom du champ représentant la facette")
  private String field;
  /**
   * Valeurs de la facettes au format (valeur de la facette / nombre de résultats associés)
   *
   */
  @Schema(example="{\"COURS_COMPTES\" : 3295, \"COURS_APPEL\" : 35, \"TRIBUNAL_ADMINISTATIF\": 10}",
        description="Liste au format map des libellés d'une facette ainsi que le nombre de résultats associés")
  private Map<String, Integer> values = new LinkedHashMap<>();

  /**
   * Facettes enfants de la facette (valeur de la facette / facet enfant)
   */
  @Schema(example="{\"TRIBUNAL_ADMINISTATIF\" : {\"values\" : {\"Bordeaux\" : 2, \"Lille\": 8}}}",
        description="Liste au format map des éléments enfants d'un élément particulier d'une facette ainsi que le nombre de résultats associés. "
              + "La clé permet de déterminer le parent de cette liste dans les libellés values.")
  private Map<String, Facet> childs = new LinkedHashMap<>();

  /**
   * Champ sur on compte le nombre total d'elements facettes
   */
  @Schema(example="1560",description="1560")
  private long totalElement;

  // Accesseurs / Mutateurs

  public String getField() {
      return field;
  }

  public void setField(String field) {
      this.field = field;
  }

  public Map<String, Integer> getValues() {
      return values;
  }

  public void setValues(Map<String, Integer> values) {
      this.values = values;
  }

  public Map<String, Facet> getChilds() {
      return childs;
  }

  public String getFacetElem() {
      return facetElem;
  }

  public void setFacetElem(String facetElem) {
      this.facetElem = facetElem;
  }

  public long getTotalElement() {
  return totalElement;
  }

  public void setTotalElement(long totalElement) {
  this.totalElement = totalElement;
  }

}
