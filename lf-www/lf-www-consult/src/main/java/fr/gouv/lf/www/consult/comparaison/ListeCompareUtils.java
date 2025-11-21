package fr.gouv.lf.www.consult.comparaison;

import java.util.ArrayList;
import java.util.List;

public class ListeCompareUtils {
  private static final double SEUIL_MODIFICATION_BASE = 0.3;

  private static final double SEUIL_EGALITE = 1.0;

  private static double seuilModificationCourant = 0.3;

  private ListeCompareUtils() {
      throw new IllegalStateException("Utility class");
  }

  public static List<Paragraphe> compareArticleDecoupe(String[] leftList, String[] leftListHTML,
        String[] rightList, String[] rightListHTML) {
      List<Paragraphe> comparaisonRetenue;
      List<Paragraphe> comparaisonCourante;
      double seuilStep = 0.1;

      // On commence au seuil de base
      seuilModificationCourant = SEUIL_MODIFICATION_BASE;
      comparaisonRetenue = compareArticleDecoupeSeuil(leftList, leftListHTML, rightList,
            rightListHTML);

      // On augmente le seuil pour tenter quelque chose ce meilleur
      for (seuilModificationCourant = SEUIL_MODIFICATION_BASE
            + seuilStep; seuilModificationCourant <= 1.0; seuilModificationCourant += seuilStep) {
        // On compare avec le nouveau seuil
        comparaisonCourante = compareArticleDecoupeSeuil(leftList, leftListHTML, rightList,
              rightListHTML);
        // On garde toujours la comparaison qui as le moins de paragraphes
        if (comparaisonCourante.size() > comparaisonRetenue.size()) {
            return comparaisonRetenue;
        } else {
            comparaisonRetenue = comparaisonCourante;
        }
      }

      return comparaisonRetenue;
  }

  /**
   * Détecte les ajouts, suppression, modifications et égalité de paragraphes et retourne cette
   * comparaison qui liste chaque type d'évolution
   *
   * @param leftList
   * @param rightList
   * @return
   */
  public static List<Paragraphe> compareArticleDecoupeSeuil(String[] leftList,
        String[] leftListHTML, String[] rightList, String[] rightListHTML) {
      List<Paragraphe> paragraphes = new ArrayList<>();
      int leftPtr = 0;
      int rightPtr = 0;
      double wordConvolution;

      // On parcourt la liste de gauche
      while (leftPtr < leftList.length) {
        if (rightPtr >= rightList.length) {
            // On est arrivé à la fin de la liste de droite et il reste des paragraphes dans la
            // liste de gauche
            leftPtr = ajouteParagraphesGauche(leftPtr, leftList, leftListHTML, paragraphes);
        } else if ((wordConvolution = ConvolutionCompareUtils.stringWordConvolution(
              leftList[leftPtr], rightList[rightPtr])) > seuilModificationCourant) {
            // Les 2 paragraphes en cours sont modifiés ou égaux
            paragraphes.add(new Paragraphe(leftListHTML[leftPtr], rightListHTML[rightPtr],
                  calculTypeModificationByConvolution(wordConvolution,
                        ConvolutionCompareUtils.casseUneChaineEnMots(leftList[leftPtr]).length,
                        ConvolutionCompareUtils.casseUneChaineEnMots(rightList[rightPtr]).length)));
            rightPtr++;
        } else {
            // Sinon on va voir si la suite des paragraphes de droite correspondent au paragraphe de
            // gauche courant
            rightPtr = ajouteParagraphesIntermediaires(rightPtr, paragraphes, leftList,
                  leftListHTML, rightList, rightListHTML, leftPtr);
        }

        leftPtr++;
      }

      // On est arrivé à la fin, on s'il reste des paragraphes dans la liste de droite qu'il faut
      // rajouter
      if (rightPtr < rightList.length) {
        for (int k = rightPtr; k < rightList.length; k++) {
            paragraphes.add(new Paragraphe("", rightListHTML[rightPtr], EvolutionParagraphe.AJOUT));
            rightPtr++;
        }
      }
      return paragraphes;
  }

  /**
   * Ajoute le paragraphe courant et les paragraphes intermédiaires
   *
   * @param inRightPtr
   * @param paragraphes
   * @param leftList
   * @param rightList
   * @param leftPtr
   * @return
   */
  private static int ajouteParagraphesIntermediaires(int inRightPtr, List<Paragraphe> paragraphes,
        String[] leftList, String[] leftListHTML, String[] rightList, String[] rightListHTML,
        int leftPtr) {
      int rightPtr = inRightPtr;
      boolean equivalenceTrouvee = false;
      double wordConvolution;
      int i = rightPtr;

      while (i < rightList.length) {
        // On parcourt les paragraphes de droite
        if ((wordConvolution = ConvolutionCompareUtils.stringWordConvolution(leftList[leftPtr],
              rightList[i])) > seuilModificationCourant) {
            // On a trouvé le premier qui est identique ou modifié
            equivalenceTrouvee = true;
            if (i != rightPtr) {
              // On regarde s'il y en entre qui ont été modifiés
              for (int k = rightPtr; k < i; k++) {
                  paragraphes.add(
                        new Paragraphe("", rightListHTML[rightPtr], EvolutionParagraphe.AJOUT));
                  rightPtr++;
              }
            }
            // On le rajoute à la liste et on continu
            i = rightList.length;
            paragraphes.add(new Paragraphe(leftListHTML[leftPtr], rightListHTML[rightPtr],
                  calculTypeModificationByConvolution(wordConvolution,
                        ConvolutionCompareUtils.casseUneChaineEnMots(leftList[leftPtr]).length,
                        ConvolutionCompareUtils.casseUneChaineEnMots(rightList[rightPtr]).length)));
            rightPtr++;
        }
        i++;
      }
      if (!equivalenceTrouvee) {
        // Pas d'équivalence, celui de gauche a été supprimé
        paragraphes
              .add(new Paragraphe(leftListHTML[leftPtr], "", EvolutionParagraphe.SUPPRESSION));
      }
      return rightPtr;
  }

  /**
   * Ajoute les derniers paragraphes de gauche
   *
   * @param inLeftPtr
   * @param leftList
   * @param paragraphes
   * @return
   */
  private static int ajouteParagraphesGauche(int inLeftPtr, String[] leftList,
        String[] leftListHTML, List<Paragraphe> paragraphes) {
      int leftPtr = inLeftPtr;
      for (int k = leftPtr; k < leftList.length; k++) {
        // On les rajoute
        paragraphes
              .add(new Paragraphe(leftListHTML[leftPtr], "", EvolutionParagraphe.SUPPRESSION));
        leftPtr++;
      }
      return leftPtr;
  }

  /**
   *
   * @param convoluition
   * @return
   */
  private static EvolutionParagraphe calculTypeModificationByConvolution(double convolution,
        int nbMotsGauche, int nbMotsDroite) {
      if ((convolution == SEUIL_EGALITE) && (nbMotsGauche == nbMotsDroite)) {
        return EvolutionParagraphe.EGALITE;
      }
      return EvolutionParagraphe.MODIFICATION;
  }
}
