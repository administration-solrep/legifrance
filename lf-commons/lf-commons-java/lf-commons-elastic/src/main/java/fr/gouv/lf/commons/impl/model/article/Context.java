package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Schema(description = "Objet représentant le contexte d'un élément")
public class Context {
  private static final Logger logger = LoggerFactory.getLogger(Context.class);

  @Schema(description="Liste des sections parentes de l'élément")
  private List<DetailContext> titresTM = new ArrayList<>();

  @Schema(description="Nombre de versions existantes pour le parent", example="1")
  private int nombreVersionParent = 0;

  @Schema(description="Longueur du chemin", example="53")
  private int longeurChemin = 0;

  @Schema(description="Liste des versions de titres pour le texte parent")
  private List<DetailContext> titreTxt = new ArrayList<>();

  /**
   * Retourne la suite des cid des parents
   *
   * @return
   */
  @Transient
  public String getPathSansTexte() {
      StringBuilder chemin = new StringBuilder("");
      Map<String, String> cidUniques = new HashMap<>();

      for (DetailContext contextCourant : titresTM) {
        if (!cidUniques.containsKey(contextCourant.getCid())) {
            chemin.append("/");
            chemin.append(contextCourant.getCid());
            cidUniques.put(contextCourant.getCid(), null);
        }
      }
      return chemin.toString();
  }

  /**
   * Retourne les detail du parent correspondant à la date de début donnée
   *
   * @param dateDebut
   * @return
   */
  public DetailContext getDetailParent(String dateDebut, String cidTexte) {
      DetailContext contextParent = new DetailContext("", "", "PAS DE PARENT TROUVE", "", "", "");
      List<DetailContext> versionsParent = retourneVersionsParent();
      if (getNombreVersionParent() == 0) {
        // On a a aucune, le texte est le parent on retourne null
        DetailContext detailContext = titreTxt.get(titreTxt.size() - 1);
        detailContext.setCid(cidTexte);
        return detailContext;
      } else if (getNombreVersionParent() == 1) {
        // Si on a qu'une seule version pas de problème
        return versionsParent.iterator().next();
      } else {
        // Sinon, il y en a plusieurs et il faut regarder les dates
        // On commence par chercher si la date de début de l'objet est supérieur ou égal à la date
        // de début du parent, ou inférieur strictement à la date de fin
        for (DetailContext contextCourant : versionsParent) {
            // On compare les string car les dates ont une format permettant de le faire
            if ((dateDebut.compareTo(contextCourant.getDebut()) >= 0)
                  && (dateDebut.compareTo(contextCourant.getFin()) < 0)) {
              contextParent = contextCourant;
              return contextParent;
            }
        }
        // Si on trouve pas, on prend pas défaut le parent le plus récent
        for (DetailContext contextCourant : versionsParent) {
            contextParent = contextCourant;

        }

        logger.debug("Pas de parent trouvé !!!");
        return contextParent;
      }
  }

  /**
   * Ajoute le détail de contexte à la liste et les infos concernant le nombre de version parentes
   *
   * @param nouveauContext
   */
  public void ajouteDetail(DetailContext nouveauContext) {
      int longeurNouveauContext = nouveauContext.getxPath().length();
      if (longeurNouveauContext > longeurChemin) {
        longeurChemin = longeurNouveauContext;
        nombreVersionParent = 1;
      } else if (longeurNouveauContext == longeurChemin) {
        nombreVersionParent++;
      }
      titresTM.add(nouveauContext);
  }

  /**
   * Retourne la liste des versions du parent
   *
   * @return
   */
  public List<DetailContext> retourneVersionsParent() {
      List<DetailContext> versionsParent = new ArrayList<>();
      for (DetailContext contextCourant : titresTM) {
        if (contextCourant.getxPath().length() == longeurChemin) {
            versionsParent.add(contextCourant);
        }
      }
      return versionsParent;
  }

  public List<DetailContext> getTitresTM() {
      return titresTM;
  }

  public void setTitresTM(List<DetailContext> titresTM) {
      this.titresTM = titresTM;
  }

  public int getNombreVersionParent() {
      return nombreVersionParent;
  }

  public void setNombreVersionParent(int nombreVersionParent) {
      this.nombreVersionParent = nombreVersionParent;
  }

  public int getLongeurChemin() {
      return longeurChemin;
  }

  public void setLongeurChemin(int longeurChemin) {
      this.longeurChemin = longeurChemin;
  }

  public List<DetailContext> getTitreTxt() {
      return titreTxt;
  }

}
