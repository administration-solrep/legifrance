package fr.gouv.lf.www.consult.comparaison;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class ComparaisonTest {

  @Test
  public void testComparaison() {
      String[] a = { "a", "b", "c", "d", "f", "g", "k", "l" };
      String[] b = { "a", "c", "e", "c", "f", "h", "g", "m", "n" };

      List<Paragraphe> comparaison = ListeCompareUtils.compareArticleDecoupe(a, a, b, b);

      assertNotNull(comparaison);
  }

  @Test
  public void testComparaisonArticlesKali() {
      String article1 = "<p><i>La grille de classification comporte vingt et un emplois repères avec une échelle à douze niveaux. Le descriptif détaillé de tous les emplois repères figure aux annexes I à V de l'accord de classification signé le 21 mars 2014. </i></p><table border=\"1\"><tbody><tr><td rowSpan=\"2\"> échelle </td><td colSpan=\"5\"><p align=\"center\"> DOMAINES</p></td></tr><tr><td align=\"center\">Enfant </td><td align=\"center\">Adulte </td><td align=\"center\">Espaces de vie </td><td align=\"center\">Environnement technique </td><td align=\"center\">Environnement externe </td></tr><tr><td align=\"center\">I </td><td align=\"center\">Baby-sitter </td><td/><td align=\"center\">Employé (e) familial (e) A </td><td/><td align=\"center\">Employé (e) d'entretien et petits travaux/ homme, femme toutes mains A </td></tr><tr><td align=\"center\" rowSpan=\"2\">II </td><td/><td/><td align=\"center\">Employé (e) familial (e) B </td><td align=\"center\">Accompagnateur (trice), personne de compagnie </td><td align=\"center\">Employé (e) d'entretien et petits travaux/ homme, femme toutes mains B </td></tr><tr><td/><td/><td/><td/><td align=\"center\">Gardien (ne) A </td></tr><tr><td align=\"center\" rowSpan=\"2\">III </td><td align=\"center\">Garde d'enfant (s) A </td><td align=\"center\">Assistant (e) de vie A </td><td align=\"center\">Employé (e) familial (e) auprès d'enfant (s) </td><td align=\"center\">Secrétaire particulier (ère) </td><td align=\"center\">Gardien (ne) B </td></tr><tr><td align=\"center\">Garde d'enfant (s) B </td><td/><td/><td/><td/></tr><tr><td align=\"center\">IV </td><td/><td align=\"center\">Assistant (e) de vie B </td><td/><td/><td/></tr><tr><td align=\"center\">V </td><td/><td align=\"center\">Assistant (e) de vie C </td><td/><td/><td/></tr><tr><td align=\"center\" rowSpan=\"2\">VI </td><td/><td align=\"center\">Assistant (e) de vie D </td><td/><td align=\"center\">Enseignant (e) particulier (ère) <br/>(élémentaire) A </td><td/></tr><tr><td/><td/><td/><td align=\"center\">Assistant (e) informatique A </td><td/></tr><tr><td align=\"center\" rowSpan=\"2\">VII </td><td/><td/><td/><td align=\"center\">Enseignant (e) particulier (ière) <br/>(collège, lycée) B </td><td/></tr><tr><td/><td/><td/><td align=\"center\">Assistant (e) informatique B </td><td/></tr><tr><td align=\"center\">VIII </td><td/><td/><td/><td align=\"center\">Enseignant (e) particulier (ière) <br/>(études supérieures) C </td><td/></tr><tr><td align=\"center\">IX </td><td/><td/><td/><td/><td/></tr><tr><td align=\"center\">X </td><td/><td/><td/><td/><td/></tr><tr><td align=\"center\">XI </td><td/><td/><td/><td/><td/></tr><tr><td align=\"center\">XII</td><td/></tr></tbody></table>";
      String article2 = "<table border=\"1\" cellPadding=\"0\" cellSpacing=\"0\"><tbody><tr><td vAlign=\"top\" width=\"53\"><p>NIVEAU</p></td><td vAlign=\"top\" width=\"96\"><p>CRITÈRE</p></td><td vAlign=\"top\" width=\"96\"><p>EMPLOI MÉNAGER ET FAMILIAL</p></td><td vAlign=\"top\" width=\"96\"><p>POSTE D'EMPLOI À CARACTÈRE FAMILIAL (PECF)</p></td><td vAlign=\"top\" width=\"84\"><p>EMPLOI SPÉCIFIQUE</p></td></tr><tr><td vAlign=\"top\" width=\"53\"><p>I</p></td><td vAlign=\"top\" width=\"96\"><p>Exécutant. Sous la responsabilité de l'employeur.</p></td><td vAlign=\"top\" width=\"96\"><p>Employé de maison.</p></td><td vAlign=\"top\" width=\"96\"/><td vAlign=\"top\" width=\"84\"><p>Repasseuse familiale. </p></td></tr><tr><td vAlign=\"top\" width=\"53\"><p>II</p></td><td vAlign=\"top\" width=\"96\"><p>Compétences acquises dans la profession et capacités d'initiatives. </p><p>Sens des responsabilités (employeur présent ou non) </p><p>ou</p><p>Certificat d'employé familial polyvalent (titre homologué) (1).</p></td><td vAlign=\"top\" width=\"96\"><p>Employé de maison.</p><p>Employé familial titulaire du certificat d'employé familial polyvalent.</p></td><td vAlign=\"top\" width=\"96\"><p>Assistant de vie 1.</p><p>Employé familial auprès d'enfants. </p><p>Dame ou homme de compagnie.</p></td><td vAlign=\"top\" width=\"84\"><p>Homme et femme toutes mains.</p><p>Accompagnement scolaire. Garde partagée : </p><p>Salarié non titulaire du CQP \"Garde d'enfants au domicile de l'employeur\".</p></td></tr><tr><td vAlign=\"top\" width=\"53\"><p>III</p></td><td vAlign=\"top\" width=\"96\"><p>Responsabilité.</p><p>Autonomie.</p><p>Expérience,</p><p>ou</p><p>Certificats de qualification professionnelle (CQP) reconnus par la branche :</p><p>- assistant de vie ;</p><p>- garde d'enfants au domicile de l'employeur.</p></td><td vAlign=\"top\" width=\"96\"/><td vAlign=\"top\" width=\"96\"><p>Assistant de vie 2 pour personne dépendante.</p><p>Assistant de vie, titulaire du CQP.</p><p>Employé familial auprès d'enfants, titulaire du CQP.</p><p>Garde-malade de jour, à l'exclusion de soins.</p></td><td vAlign=\"top\" width=\"84\"><p>Cuisinier qualifié.</p><p>Femme de chambre.</p><p>Valet de chambre.</p><p>Lingère.</p><p>Repasseuse qualifiée.</p><p>Secrétaire particulier. </p><p>Garde partagée :</p><p>Salarié titulaire du CQP \"Garde d'enfants au domicile de l'employeur\".</p></td></tr><tr><td vAlign=\"top\" width=\"53\"><p>IV</p></td><td vAlign=\"top\" width=\"96\"><p>Responsabilité entière.</p><p>Autonomie totale.</p><p>Expérience.</p><p>Qualification.</p></td><td vAlign=\"top\" width=\"96\"><p>Employé de maison,</p><p>ou</p><p>Employé familial très qualifié avec responsabilité de l'ensemble des travaux ménagers et familiaux.</p></td><td vAlign=\"top\" width=\"96\"><p>Garde-malade de nuit, à l'exclusion de soins. </p></td><td vAlign=\"top\" width=\"84\"/></tr><tr><td vAlign=\"top\" width=\"53\"><p>V</p></td><td vAlign=\"top\" width=\"96\"><p>Hautement qualifié.</p></td><td vAlign=\"top\" width=\"96\"/><td vAlign=\"top\" width=\"96\"><p>Nurse.</p><p>Gouvernante d'enfants.</p></td><td vAlign=\"top\" width=\"84\"><p>Maître d'hôtel.</p><p>Chauffeur.</p><p>Chef cuisinier.</p><p>Secrétaire particulier bilingue. </p></td></tr></tbody></table><p><font color=\"#808080\" size=\"1\"><em>(1) Par arrêté d'extension du 20 janvier 1998 (Journal officiel du 5 février 1998).</em></font></p>";

      List<Paragraphe> comparaison = ArticleCompareUtils.compareArticles(article1, article2);

      assertNotNull(comparaison);
      assertTrue("L'élément affiché devrait comporter du html",
            comparaison.get(1).getGauche().length() > 0
                  ? comparaison.get(1).getGauche().contains("<table")
                  : comparaison.get(1).getDroite().contains("<table"));
      assertTrue("L'élément affiché devrait comporter du html",
            comparaison.get(2).getGauche().length() > 0
                  ? comparaison.get(2).getGauche().contains("<table")
                  : comparaison.get(2).getDroite().contains("<table"));

  }
}
