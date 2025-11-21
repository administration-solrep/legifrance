package fr.gouv.lf.www.consult.comparaison;

public class ConvolutionCompareUtils {

  private ConvolutionCompareUtils() {
      throw new IllegalStateException("Utility class");
  }

  /**
   * Retourne le produit de convolution des mots dans tring1 et string2 normalisé par rapport à
   * celle qui a le plus petit nombre de mots
   *
   * Ce produit est compris entre 0 et 1. 1 est l'égalité parfaite 0 est la différence complète
   *
   * @param string1
   * @param string2
   * @return
   */
  public static double stringWordConvolution(String string1, String string2) {
      String[] string1Mots = casseUneChaineEnMots(string1);
      String[] string2Mots = casseUneChaineEnMots(string2);
      // Inverse l'ordre si nécessaire
      if (string2Mots.length <= string1Mots.length) {
        return stringWordConvolutionOrdonnee(string1Mots, string2Mots);
      } else {
        return stringWordConvolutionOrdonnee(string2Mots, string1Mots);
      }
  }

  /**
   * Sépare les mots de la chaîne et les retourne dans un paragraphe
   *
   * @param chaine
   * @return
   */
  public static String[] casseUneChaineEnMots(String chaine) {
      return chaine.replaceAll("^\\s*", "").replaceAll("  ", " ").split(" ");
  }

  /**
   * Calcul la convoluton des mots dans les 2 tableaux. La longueur de string1Mots doit être
   * supérieure ou égale à string2Mots car on fait la convolution de celui qui a le plus d'éléments
   * par celui qui en a le moins
   *
   * @param string1Mots
   * @param string2Mots
   * @return
   */
  private static double stringWordConvolutionOrdonnee(String[] string1Mots, String[] string2Mots) {
      double convolutionMax = 0.0;

      // Boucle de convolution
      for (int i = 0; i < (string1Mots.length + string2Mots.length - 1); i++) {
        int debutMots1 = zeroSiNegatif(i - string2Mots.length + 1);
        int debutMots2 = zeroSiNegatif(string2Mots.length - i - 1);
        int nbComparaison = maxSiSuperieur(debutMots1 + (string2Mots.length - debutMots2),
              string1Mots.length) - debutMots1;

        // On compare les éléments
        double somme = 0.0;
        for (int k = 0; k < nbComparaison; k++) {
            // On compte le nombre d'éléments identiques
            if (string1Mots[debutMots1 + k].equals(string2Mots[debutMots2 + k])) {
              somme += 1;
            }
        }

        // On garde la plus grande valeur
        if (somme >= convolutionMax) {
            convolutionMax = somme;
        }
      }

      // On normalise par rapport au nombre d'éléments qui a le moins de mots
      return convolutionMax / ((double) string2Mots.length);
  }

  /**
   * Retourne 0 si négatif, sinon retourne valeur
   *
   * @param valeur
   * @return
   */
  private static int zeroSiNegatif(int valeur) {
      if (valeur < 0) {
        return 0;
      } else {
        return valeur;
      }
  }

  /**
   * Retourne max si valeur est supérieur à max, sinon retourne valeur
   *
   * @param valeur
   * @param max
   * @return
   */
  private static int maxSiSuperieur(int valeur, int max) {
      if (valeur > max) {
        return max;
      } else {
        return valeur;
      }
  }
}
