package fr.gouv.lf.www.consult.comparaison;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Class utilitaire pour comparer des articles en les découpant en paragraphes et en comparant le contenu.
 */
public class ArticleCompareUtils {

  private static StringBuilder elementEnCours = new StringBuilder();

  private static StringBuilder paragraphEnCours = new StringBuilder();

  private static boolean inTable = false;

  private static List<String> linearisationContenu;

  private static final String SEPARATEUR_PARAGRAPHES = "NOUVEAU_PARAGRAPHE_SEPARATEUR";

  private static boolean tagPrecedentEstBR = false;

  private ArticleCompareUtils() {
      throw new IllegalStateException("Utility class");
  }

  /**
   * Découpe 2 articles en paragraphes et les compare
   *
   * @param article1 Premier article à comparer
   * @param article2 Deuxième article à comparer
   * @return Une liste de paragraphe comparant les 2 articles
   */
  public static List<Paragraphe> compareArticles(String article1, String article2) {
      String[] articleGaucheContenu = tokenizeContenuEtChargeLinearisationContenu(article1);
      String[] htmlGauche = recupereHTMLParagrapheDansLinearisation();
      String[] articleDroiteContenu = tokenizeContenuEtChargeLinearisationContenu(article2);
      String[] htmlDroite = recupereHTMLParagrapheDansLinearisation();

      return ListeCompareUtils.compareArticleDecoupe(articleGaucheContenu, htmlGauche,
            articleDroiteContenu, htmlDroite);
  }

  /**
   * Retourne la liste des paragraphe en nettoyant le contenu pour conserver uniquement les
   * tableaux
   *
   * @return La liste des paragraphes nettoyés
   */
  private static String[] recupereHTMLParagrapheDansLinearisation() {
      List<String> paragrapheEnConstruction = new ArrayList<>();
      List<String> listeParagraphes = new ArrayList<>();

      for (String elementCourant : linearisationContenu) {
        if (!SEPARATEUR_PARAGRAPHES.equals(elementCourant)) {
            // On ajoute l'élément
            paragrapheEnConstruction.add(elementCourant);
        } else {
            // Sinon on nettoie le nouveau paragraphe
            ajouteEtNettoieParagrapheEnConstruction(paragrapheEnConstruction, listeParagraphes);
            paragrapheEnConstruction = new ArrayList<>();
        }
      }

      ajouteEtNettoieParagrapheEnConstruction(paragrapheEnConstruction, listeParagraphes);

      String[] sortie = new String[listeParagraphes.size()];
      sortie = listeParagraphes.toArray(sortie);

      return (sortie);
  }

  /**
   * Ajoute le paragraphe en construction s'il est non vide à la liste des paragraphes passée en
   * paramètre
   *
   * @param paragrapheEnConstruction Le paragraphe en construction.
   * @param listeParagraphes La liste des paragraphes.
   */
  private static void ajouteEtNettoieParagrapheEnConstruction(
        List<String> paragrapheEnConstruction, List<String> listeParagraphes) {
      if (!paragrapheEnConstruction.isEmpty()) {
        String nouveauParagraphe = nettoieParagrapheEnConstruction(paragrapheEnConstruction);
        if (!nouveauParagraphe.isEmpty()) {
            listeParagraphes.add(nouveauParagraphe);
        }
      }
  }

  /**
   * Nettoie le HTML du paragraphe pour en faire un contenu propore. Seul le HTML des tableaux est
   * conservé
   *
   * @param paragrapheEnConstruction Le paragraphe en construction.
   * @return Le paragraphe nettoyé.
   */
  private static String nettoieParagrapheEnConstruction(List<String> paragrapheEnConstruction) {
      StringBuilder paragraphe = new StringBuilder();
      boolean premierElement = true;
      boolean ajouterTableau = false;

      // On parcourt les éléments et leur contenus linéarisés
      for (String elementCourant : paragrapheEnConstruction) {
        if (!isTagXML(elementCourant)) {
            // On ajoute systématiquement les contenus
            if (!premierElement) {
              paragraphe.append(" ");
            }
            paragraphe.append(elementCourant);
            premierElement = false;
        } else {
            // On regarde les balises à retenir
            ajouterTableau = gereAjoutTags(elementCourant, ajouterTableau, paragraphe);
        }
      }

      return paragraphe.toString();
  }

  /**
   * Ajoute seulement les tag tableaux et leur enfats dans le paragraphe. Les autres sont ignorés
   *
   * @param elementCourant L'élément courant
   * @param ajouterTableauCourant Indique si on doit ajouter le tableau courant
   * @param paragraphe Le paragraphe en cours
   * @return Indique si on doit ajouter le tableau
   */
  private static boolean gereAjoutTags(String elementCourant, boolean ajouterTableauCourant,
        StringBuilder paragraphe) {
      boolean ajouterTableau = ajouterTableauCourant;
      if (elementCourant.toLowerCase(Locale.ROOT).contains("table")) {
        if (elementCourant.contains("/")) {
            // C'est le table fermant, on ne retiendra plus les balises
            ajouterTableau = false;
            // On rajoute quand même le table fermant
            paragraphe.append(elementCourant);
        } else {
            // On a le table ouvrant, on retiendra les balises enfant
            ajouterTableau = true;
        }
      }
      if (ajouterTableau) {
        // Retient le table ouvrant et ses enfants
        paragraphe.append(elementCourant);
      }

      return ajouterTableau;
  }

  private static boolean isTagXML(String element) {
      if (element == null) {
        return false;
      }
      return element.startsWith("<") && element.endsWith(">");
  }

  /**
   * Découpe un article en parapgraphes
   *
   * @param contenu Le contenu de l'article.
   * @return Un tableau de paragraphe.
   */
  private static String[] tokenizeContenuEtChargeLinearisationContenu(String contenu) {
      // On ignore les retours chariots dans le contenu qui n'engendrent pas la création d'un
      // nouveau paragraphe
      String[] tableauCaracteres = splitChaine(contenu.replaceAll("(\\r|\\n)", ""));
      elementEnCours = new StringBuilder();
      paragraphEnCours = new StringBuilder();
      List<String> paragraphes = new ArrayList<>();
      inTable = false;
      linearisationContenu = new ArrayList<>();

      // On parcourt le contenu caractère par caractère
    for (String caractere : tableauCaracteres) {
      // C'est le début d'une balise
      if ("<".equals(caractere)) {
        gereOuvertureBalise();
      } else if (">".equals(caractere)) {
        // C'est la fin d'une balise
        elementEnCours.append(caractere);
        gereFermetureBalise(paragraphes);
      } else {
        // Sinon, on récupère juste le contenu
        elementEnCours.append(caractere);
      }
    }

      ajouteLaFinDuContenu(paragraphes);

      String[] sortie = new String[paragraphes.size()];
      sortie = paragraphes.toArray(sortie);

      return (sortie);
  }

  /**
   * Ajoute le contenu en cours à la fin des paragraphes.
   * @param paragraphes La liste des paragraphes.
   */
  private static void ajouteLaFinDuContenu(List<String> paragraphes) {
      if (elementEnCours.length() > 0) {
        // On rajoute ce morceau au paragraphe en cours
        if (!paragraphEnCours.toString().isEmpty()) {
            // En rajoutant un espace si le paragraphe est non vide
            paragraphEnCours.append(" ");
        }
        paragraphEnCours.append(elementEnCours);
        linearisationContenu.add(elementEnCours.toString());
      }
      // Si on a un paragraphe en cours, on le rajoute
      if (paragraphEnCours.length() > 0) {
        // Le contenu est non vide
        paragraphes.add(paragraphEnCours.toString());
      }
  }

  /**
   * Gère la fermeture d'une balise.
   * @param paragraphes La liste des paragraphes.
   */
  private static void gereFermetureBalise(List<String> paragraphes) {
      boolean nouveauParagraphe = false;
      if (isElementImpliqueNouveauParagraphe(elementEnCours.toString())) {
        // Elle implique la création d'un nouveau paragraphe
        if (paragraphEnCours.length() > 0) {
            // Le contenu est non vide
            paragraphes.add(paragraphEnCours.toString());
        }
        // On prépare le suivant
        paragraphEnCours = new StringBuilder();
        nouveauParagraphe = true;
      }

      // On ajoute la balise dans la linéarisation
      if (nouveauParagraphe) {
        linearisationContenu.add(SEPARATEUR_PARAGRAPHES);
      } else {
        linearisationContenu.add(elementEnCours.toString());
      }

      // On prépare le prochain contenu
      elementEnCours = new StringBuilder();
  }

  /**
   * Gère l'ouverture d'une balise.
   */
  private static void gereOuvertureBalise() {
      // Ce n'est pas la première balise en début de contenu
      if (elementEnCours.length() > 0) {
        // On rajoute ce morceau au paragraphe en cours
        paragraphEnCours.append(elementEnCours);
        // On ajoute le contenu dans la linéarisation
        linearisationContenu.add(elementEnCours.toString());
      }
      elementEnCours = new StringBuilder("<");
  }

  /**
   * Détermine si l'élément implique la création d'un nouveau paragraphe
   *
   * @param element L'élément à tester.
   * @return Vrai si l'élément implique la création d'un nouveau paragraphe.
   */
  private static boolean isElementImpliqueNouveauParagraphe(String element) {
      // Indique si on est dans un tableau
      if (element.toLowerCase(Locale.ROOT).contains("table")) {
        inTable = !element.toLowerCase(Locale.ROOT).contains("/");
      }

      // On regarde si on un double br/ pour créer un nouveau paragraphe
      // On ignore ceux à l'intérieur d'un tableau
      if ((!inTable) && (Pattern.matches("<br/>", element))) {
        if (tagPrecedentEstBR) {
            tagPrecedentEstBR = false;
            return true;
        } else {
            tagPrecedentEstBR = true;
        }
      } else {
        tagPrecedentEstBR = false;
      }

      // On ne coupe pas les tableaux au milieu
      return (!inTable) && (Pattern.matches("</p>", element));
  }

  /**
   * Casse une String en un tableau de String d'un caractère
   *
   * @param string La chaine à casser.
   * @return Un tableau de String.
   */
  private static String[] splitChaine(String string) {
      char[] chars = string.toCharArray();
      String[] strings = new String[chars.length];
      for (int i = 0; i < chars.length; i++) {
        strings[i] = String.valueOf(chars[i]);
      }
      return strings;
  }
}
