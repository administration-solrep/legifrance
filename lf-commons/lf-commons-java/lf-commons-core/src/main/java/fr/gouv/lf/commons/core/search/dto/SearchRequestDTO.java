package fr.gouv.lf.commons.core.search.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;

@Schema(description = "Requête paginée de recherche")
public class SearchRequestDTO implements Serializable {

  private static final long serialVersionUID = -2570158348802774378L;

  @Schema(description="Objet définissant la recherche", requiredMode = Schema.RequiredMode.REQUIRED)
  private RechercheSpecifiqueDTO recherche;

  @Schema(example="LODA_DATE", requiredMode = Schema.RequiredMode.REQUIRED,
                    description="Fonds sur lequel appliquer la recherche. Pour rechercher dans tous les fonds, il faut définir la valeur ALL."
                          + " Pour les fonds LODA et CODE il existe deux types de recherche : la recherche par date (_DATE) de version ou la recherche par état juridique (_ETAT)")
  private FondRecherche fond;

  @JsonIgnore
  @Schema(description="Liste des natures gardés en cache Java", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  private LinkedHashMap<String, List<String>> cachedData;

  public FondRecherche getFond() {
      return fond;
  }

  public void setFond(FondRecherche fond) {
      this.fond = fond;
  }

  public RechercheSpecifiqueDTO getRecherche() {
      return recherche;
  }

  public void setRecherche(RechercheSpecifiqueDTO recherche) {
      this.recherche = recherche;
  }

  public LinkedHashMap<String, List<String>> getCachedData() { return cachedData; }

  public void setCachedData(LinkedHashMap<String, List<String>> cachedData) { this.cachedData = cachedData; }

}
