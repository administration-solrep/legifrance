package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.ModificationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Schema(description = "Objet définissant une action effectuée par un article sur un texte")
public class ActionChronoDTO implements ChronoArbre {

  @Schema(description="Action effectuée", example="MODIFICATION")
  private ModificationType action;

  @Schema(description="Map listant les noeuds parents sur lesquels les actions sont faites (texte, section..)."
        + " La clé correspond à l'ID du parent.")
  private SortedMap<String, ParentChronoDTO> parents = new TreeMap<>();

  public ModificationType getAction() {
      return action;
  }

  public void setAction(ModificationType action) {
      this.action = action;
  }

  public SortedMap<String, ParentChronoDTO> getParents() {
      return parents;
  }

  public void setParents(SortedMap<String, ParentChronoDTO> parents) {
      this.parents = parents;
  }

  @Override
  public boolean clefExiste(String clef) {
      return parents.containsKey(clef);
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
      return parents.get(clef);
  }

  @Override
  public void ajouteElementVide(String clef) {
      parents.put(clef, new ParentChronoDTO());

  }

  /**
   * [ALM-341][Mantis-12456] ajouter les lien modifie et abroge (differents de modife par et abroge par)
   * pour ce faire, il faut se baser au niveau du sens du lien sens=source=>modifie, sens=cible=>modifie par
   * true=>sens=source, else=>false
   * @return
   */
  public boolean estUnLienSource() {
    if((this.getAction().equals(ModificationType.MODIFICATION) || this.getAction().equals(ModificationType.ABROGATION) || this.getAction().equals(ModificationType.DENONCIATION))
      && this.getParents()!=null && !this.getParents().isEmpty()) {
      List<String> sensLinks = this.getParents().entrySet().stream()
          .filter(x -> (x.getValue()!=null && x.getValue().getArticlesCibles()!=null && !x.getValue().getArticlesCibles().isEmpty()))
          .flatMap(x -> x.getValue().getArticlesCibles().entrySet().stream()
              .filter(y -> (y.getValue()!=null && y.getValue().getSens()!=null))
              .map(y->y.getValue().getSens()))
          .collect(Collectors.toList());

      if(sensLinks!=null && !sensLinks.isEmpty() && sensLinks.contains("source")) {
        return true;
      }
    }
    return false;
  }

}
