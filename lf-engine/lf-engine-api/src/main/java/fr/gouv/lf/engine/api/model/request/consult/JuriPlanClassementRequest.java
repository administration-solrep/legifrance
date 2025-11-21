package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation pour un plan de classement des fonds JURI avec id
 */
@Schema(description = "requête de consultation d'un jurinome du fonds JURI")
public class JuriPlanClassementRequest {

  @Schema(example = "JURINOME000007644451", description = "id du JURINOME")
  private String id;

  @Schema(example = "procedure civile", description = "id du JURINOME")
  private String libelle;

  @Schema(example = "false", description = "recherche par suggestion")
  private boolean searchSuggest = false;

  @Schema(example = "false", description = "recherche par niveau")
  private boolean searchByNiveau = false;

  @Schema(example = "0", description = "niveau ou nous nous trouvons")
  private int niveau;

  @Schema(example = "juri", description = "le fond a rechercher")
  private String fond;

  @Schema(example = "1", description = "la requete ELK")
  private int page = 1;

  public JuriPlanClassementRequest() {
    super();
  }

  public JuriPlanClassementRequest(String id) {
    super();
    this.id = id;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getLibelle() {
    return libelle;
  }

  public void setLibelle(String libelle) {
    this.libelle = libelle;
  }

  public boolean isSearchByNiveau() {
    return searchByNiveau;
  }

  public void setSearchByNiveau(boolean searchByNiveau) {
    this.searchByNiveau = searchByNiveau;
  }

  public int getNiveau() {
    return niveau;
  }

  public void setNiveau(int niveau) {
    this.niveau = niveau;
  }

  public boolean isSearchSuggest() {
    return searchSuggest;
  }

  public void setSearchSuggest(boolean searchSuggest) {
    this.searchSuggest = searchSuggest;
  }

  public String getFond() {
    return fond;
  }

  public void setFond(String fond) {
    this.fond = fond;
  }

  public int getPage() {
    return page;
  }

  public void setPage(int page) {
    this.page = page;
  }
}
