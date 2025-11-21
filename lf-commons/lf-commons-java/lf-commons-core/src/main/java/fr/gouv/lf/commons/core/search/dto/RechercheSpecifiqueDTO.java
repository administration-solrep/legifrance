package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet permettant de créer une recherche")
public class RechercheSpecifiqueDTO implements Serializable {

  private static final long serialVersionUID = 271493925017588291L;

  @Schema(description="Liste des champs dans lesquels appliquer la recherche", requiredMode = Schema.RequiredMode.REQUIRED,
              example="[{"
                  + "\"criteres\":[{"
                  + "\"criteres\": ["
                  + "{\"typeRecherche\": \"UN_DES_MOTS\",\"valeur\": \"soins\",\"operateur\": \"ET\"},"
                  + "{\"typeRecherche\": \"TOUS_LES_MOTS_DANS_UN_CHAMP\",\"valeur\": \"fonction publique\",\"proximite\": \"3\",\"operateur\": \"ET\"}"
                  + "],"
                  + "\"operateur\": \"ET\","
                  + "\"proximite\": 2,"
                  + "\"typeRecherche\": \"UN_DES_MOTS\""
                  + ",\"valeur\": \"dispositions\""
                  + "}],"
                  + "\"operateur\": \"ET\","
                  + "\"typeChamp\": \"TITLE\"}"
                  + "]")
  private List<ChampDTO> champs = new ArrayList<>();

  @Schema(description="Liste des filtres à appliquer. La requête est effectuée automatiquement avec un opérateur ET entre les filtres listés.",
                    example="[{\"facette\":\"NATURE\",\"valeurs\": [\"LOI\",\"ORDONNANCE\",\"ARRETE\"]},{\"facette\":\"DATE_SIGNATURE\",\"dates\": {\"start\":\"2015-01-01\", \"end\" : \"2018-01-31\"}}]")
  private List<FiltreDTO> filtres = new ArrayList<>();

  @Schema(description="Numéro de la page à consulter", example="1", requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer pageNumber;

  @Schema(description="Nombre d'éléments par page (max=100)", example="10", requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer pageSize;

  @Schema(description="Tri des éléments trouvés (Les tris possibles dépendent du fonds recherché)", example="SIGNATURE_DATE_DESC", requiredMode = Schema.RequiredMode.REQUIRED)
  private String sort;

  @Schema(description="Tri des éléments trouvés (Les tris possibles dépendent du fonds recherché)", example="ID")
  private String secondSort;

  @Schema(description="Opérateur entre les champs de recherche", example="ET", requiredMode = Schema.RequiredMode.REQUIRED)
  private Operateur operateur;

  @Schema(description="Déterminer s'il s'agit d'une recherche avancée", example="false")
  private boolean fromAdvancedRecherche= false;

  @Schema(description="Type de pagination. "
        + "Spécifique pour les recherches dans les articles d'un texte, dans les autres cas la valeur sera toujours DEFAULT. "
        + "Lors de la navigation dans plusieurs pages, il est nécessaire de passer la valeur reçue dans la réponse précédente.",
        example="DEFAUT", requiredMode = Schema.RequiredMode.REQUIRED)
  private TypePagination typePagination = TypePagination.DEFAUT;

  public List<ChampDTO> getChamps() {
      return champs;
  }

  public void setChamps(List<ChampDTO> champs) {
      this.champs = champs;
  }

  public List<FiltreDTO> getFiltres() {
      return filtres;
  }

  public void setFiltres(List<FiltreDTO> filtres) {
      this.filtres = filtres;
  }

  public Integer getPageNumber() {
      return pageNumber;
  }

  public void setPageNumber(Integer pageNumber) {
      this.pageNumber = pageNumber;
  }

  public Integer getPageSize() {
      return pageSize;
  }

  public void setPageSize(Integer pageSize) {
      this.pageSize = pageSize;
  }

  public String getSort() {
      return sort;
  }

  public void setSort(String sort) {
      this.sort = sort;
  }

  public String getSecondSort() {
      return secondSort;
  }

  public void setSecondSort(String secondSort) {
      this.secondSort = secondSort;
  }

  public Operateur getOperateur() {
      return operateur;
  }

  public void setOperateur(Operateur operateur) {
      this.operateur = operateur;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

  public boolean isFromAdvancedRecherche() {
      return fromAdvancedRecherche;
  }

  public void setFromAdvancedRecherche(boolean fromAdvancedRecherche) {
      this.fromAdvancedRecherche = fromAdvancedRecherche;
  }
}
