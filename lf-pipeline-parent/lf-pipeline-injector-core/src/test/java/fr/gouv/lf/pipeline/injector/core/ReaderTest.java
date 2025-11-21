package fr.gouv.lf.pipeline.injector.core;

import static org.junit.Assert.assertNotNull;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import fr.gouv.lf.commons.impl.model.conteneur.FlatConteneur;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.ArticleReader;
import fr.gouv.lf.pipeline.injector.core.reader.CirculaireReader;
import fr.gouv.lf.pipeline.injector.core.reader.ConteneurReader;
import fr.gouv.lf.pipeline.injector.core.reader.DossierLegislatifReader;
import fr.gouv.lf.pipeline.injector.core.reader.QuestionReponseReader;
import fr.gouv.lf.pipeline.injector.core.reader.SectionReader;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.ConteneurTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.TexteTransformer;
import fr.gouv.lf.pipeline.injector.core.validator.FlatConteneurValidator;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.ConteneurXml;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.CirculaireXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.MinistereXml;
import fr.gouv.lf.pipeline.injector.model.dl.DossierLegislatifXml;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponseXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSommaireXml;

public class ReaderTest {

  private static final String FILE_BASE_PATH = "src/test/resources/image_stock/platform/data/files/XML";

  @Test
  public void readArticleLegi() {
      String filePath = FILE_BASE_PATH
            + "/article/LEGI/ARTI/00/00/06/19/97/LEGIARTI000006199729.xml";
      ArticleReader reader = new ArticleReader();
      ArticleXml article = reader.process(filePath);

      Assert.assertNotNull("L'article ne devrait pas être null", article);
  }

  @Test
  public void readArticleJorf() {
      String filePath = FILE_BASE_PATH
            + "/article/JORF/ARTI/00/00/00/96/14/JORFARTI000000961436.xml";
      ArticleReader reader = new ArticleReader();
      ArticleXml article = reader.process(filePath);

      Assert.assertNotNull("L'article ne devrait pas être null", article);
  }

  @Test
  public void readArticleKali() {
      String filePath = FILE_BASE_PATH
            + "/article/KALI/ARTI/00/00/05/76/57/KALIARTI000005765715.xml";
      ArticleReader reader = new ArticleReader();
      ArticleXml article = reader.process(filePath);

      Assert.assertNotNull("L'article ne devrait pas être null", article);
  }

  @Test
  public void readTexteCnil() {
      String filePath = FILE_BASE_PATH
            + "/texte/cnil/CNIL/TEXT/00/00/17/65/17/CNILTEXT000017651752.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteCirculaire() {
      String filePath = FILE_BASE_PATH + "/circulaires/xml/2018/01/cir_42949.xml";
      CirculaireReader reader = new CirculaireReader(new HashMap<String, MinistereXml>());
      CirculaireXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteAdmin() {
      String filePath = FILE_BASE_PATH
            + "/texte/juri/admin/CETA/TEXT/00/00/29/92/66/CETATEXT000029926626.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Set<Entry<String, TexteSommaireXml>> sommaire = texte.getSommaire().entrySet();
      Assert.assertEquals(2, sommaire.size());
      Iterator<Entry<String, TexteSommaireXml>> iterator = sommaire.iterator();

      TexteSommaireXml texteSommaire = iterator.next().getValue();
      Assert.assertNull("La sommaire sct principal ne devrait pas être présent",
            texteSommaire.getSctPrincipal());
      Assert.assertNull("La sommaire sct ne devrait pas être présent",
            texteSommaire.getSctReference());
      Assert.assertNotNull("La sommaire ana devrait être présent", texteSommaire.getAna());

      TexteSommaireXml texteSommaire2 = iterator.next().getValue();
      Assert.assertNotNull("La sommaire sct principal devrait être présent",
            texteSommaire2.getSctPrincipal());
      Assert.assertNull("La sommaire sct ne devrait pas être présent",
            texteSommaire2.getSctReference());
      Assert.assertNull("La sommaire ana ne devrait pas être présent", texteSommaire2.getAna());

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteJudi() {
      String filePath = FILE_BASE_PATH
            + "/texte/juri/judi/JURI/TEXT/00/00/21/22/17/JURITEXT000021221771.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Set<Entry<String, TexteSommaireXml>> sommaires = texte.getSommaire().entrySet();
      Assert.assertEquals(1, sommaires.size());
      TexteSommaireXml texteSommaire = sommaires.iterator().next().getValue();
      Assert.assertNotNull("La sommaire sct principal devrait être présent",
            texteSommaire.getSctPrincipal());
      Assert.assertNotNull("La sommaire sct devrait être présent", texteSommaire.getSctReference());
      Assert.assertNotNull("La sommaire ana devrait être présent", texteSommaire.getAna());
      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteJorf() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/JORF/TEXT/00/00/00/15/81/JORFTEXT000000158197.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteJorfWithNotice() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/JORF/TEXT/00/00/33/74/84/JORFTEXT000033748429.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
      Assert.assertNotNull("Le notice ne devrait pas être null", texte.getNotice());
      Assert.assertNotNull("La notice au format html ne devrait pas être null",
            texte.getNoticeHtml());

  }

  @Test
  public void readTexteJorfWithPArutionData() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/JORF/TEXT/00/00/35/00/05/JORFTEXT000035000531.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
      Assert.assertNotNull("Le numéro de parution ne devrait pas être nul", texte.getNumParution());
      Assert.assertTrue("Le numéro de parution ne devrait pas être vide",
            StringUtils.isNotBlank(texte.getNumParution()));
  }

  @Test
  public void readTexteKali() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/KALI/TEXT/00/00/05/63/97/KALITEXT000005639794.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readTexteLegi() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/LEGI/TEXT/00/00/05/61/51/LEGITEXT000005615125.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
  }

  @Test
  public void readHtmlDataLegi() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/LEGI/TEXT/00/00/31/70/62/LEGITEXT000031706219.xml";
      TexteReader reader = new TexteReader();
      TexteXml texte = reader.process(filePath);

      Assert.assertNotNull("Le texte ne devrait pas être null", texte);
      Assert.assertFalse("Les visas ne devraient pas être vide",
            StringUtils.isBlank(texte.getVisas()));
      assertNotNull(texte.getVisasHtml());
      Assert.assertFalse("Les visas au format HTML ne devraient pas être vide",
            StringUtils.isBlank(texte.getVisasHtml()));
      assertNotNull("Les notas html ne devraient pas être null", texte.getNotaHtml());
      assertNotNull("Les signataires html ne devraient pas être null", texte.getSignatairesHtml());
      assertNotNull("Les travaux préparatoires html ne devraient pas être null",
            texte.getTravauxPreparatoiresHtml());
  }

  @Test
  public void readStuctureJorf() {
      String filePath = FILE_BASE_PATH
            + "/texte/struct/JORF/TEXT/00/00/00/15/81/JORFTEXT000000158197.xml";
      StructureReader reader = new StructureReader();
      StructureXml structure = reader.process(filePath);

      Assert.assertNotNull("La structure de texte ne devrait pas être null", structure);
  }

  @Test
  public void readStuctureKali() {
      String filePath = FILE_BASE_PATH
            + "/texte/struct/KALI/TEXT/00/00/05/63/97/KALITEXT000005639794.xml";
      StructureReader reader = new StructureReader();
      StructureXml structure = reader.process(filePath);

      Assert.assertNotNull("La structure de texte ne devrait pas être null", structure);
  }

  @Test
  public void readStuctureLegi() {
      String filePath = FILE_BASE_PATH
            + "/texte/struct/LEGI/TEXT/00/00/05/61/51/LEGITEXT000005615126.xml";
      StructureReader reader = new StructureReader();
      StructureXml structure = reader.process(filePath);

      Assert.assertNotNull("La structure de texte ne devrait pas être null", structure);
  }

  @Test
  public void readSectionJorf() {
      String filePath = FILE_BASE_PATH
            + "/section_ta/JORF/SCTA/00/00/00/88/93/JORFSCTA000000889390.xml";
      SectionReader reader = new SectionReader();
      SectionXml section = reader.process(filePath);

      Assert.assertNotNull("La section ne devrait pas être null", section);
  }

  @Test
  public void readSectionKali() {
      String filePath = FILE_BASE_PATH
            + "/section_ta/KALI/SCTA/00/00/05/68/96/KALISCTA000005689696.xml";
      SectionReader reader = new SectionReader();
      SectionXml section = reader.process(filePath);

      Assert.assertNotNull("La section ne devrait pas être null", section);
  }

  @Test
  public void readSectionLegi() {
      String filePath = FILE_BASE_PATH
            + "/section_ta/LEGI/SCTA/00/00/06/08/28/LEGISCTA000006082889.xml";
      SectionReader reader = new SectionReader();
      SectionXml section = reader.process(filePath);

      Assert.assertNotNull("La section ne devrait pas être null", section);
  }

  @Test
  public void readConteneurJorf() {
      String filePath = FILE_BASE_PATH
            + "/conteneur/JORF/CONT/00/00/35/00/05/JORFCONT000035000526.xml";
      ConteneurReader reader = new ConteneurReader("JO");
      ConteneurXml conteneurXml = reader.process(filePath);
      FlatConteneur conteneur = ConteneurTransformer.getInstance().transform(conteneurXml);
      FlatConteneurValidator.getInstance().validate(conteneur);

      Assert.assertNotNull("Le conteneur ne devrait pas être null", conteneur);
      // Test de la rêgle d'indexation des conteneurs jorf => le titre doit commencer par jorf
      Assert.assertTrue(conteneur.getTitre().startsWith("JORF"));
  }

  @Test
  public void readConteneurJoce() {
      String filePath = FILE_BASE_PATH
            + "/conteneur/JORF/CONT/00/00/00/00/11/JORFCONT000000001102.xml";
      ConteneurReader reader = new ConteneurReader("JO");
      ConteneurXml conteneurXml = reader.process(filePath);
      FlatConteneur conteneur = ConteneurTransformer.getInstance().transform(conteneurXml);
      FlatConteneurValidator.getInstance().validate(conteneur);

      Assert.assertNotNull("Le conteneur ne devrait pas être null", conteneur);
      // Test de la rêgle d'indexation des conteneurs jorf => le titre doit commencer par jorf ce
      // qui n'est pas le cas ici
      Assert.assertFalse(conteneur.getTitre().startsWith("JORF"));
  }

  @Test
  public void readConteneurKali() {
      String filePath = FILE_BASE_PATH
            + "/conteneur/KALI/CONT/00/00/05/63/50/KALICONT000005635082.xml";
      ConteneurReader reader = new ConteneurReader("IDCC");
      ConteneurXml conteneur = reader.process(filePath);

      Assert.assertNotNull("Le conteneur ne devrait pas être null", conteneur);
  }

  @Test
  public void readQuestionReponseAN() {
      String filePath = FILE_BASE_PATH
            + "/ANQUE_SENQUE/ANQUE/ANQUE_20180313_MASTER.xml";
      QuestionReponseReader reader = new QuestionReponseReader();
      QuestionReponseXml qr = reader.process(filePath);

      Assert.assertNotNull("La qr ne devrait pas être null", qr);
  }

  @Test
  public void readQuestionReponseQE() {
      String filePath = FILE_BASE_PATH
            + "/ANQUE_SENQUE/SENQUE/SENQUE_20180315_MASTER.xml";
      QuestionReponseReader reader = new QuestionReponseReader();
      QuestionReponseXml qr = reader.process(filePath);

      Assert.assertNotNull("La qr ne devrait pas être null", qr);
  }

  @Test
  public void readDossierLegislatif() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/17/76/04/JORFDOLE000017760476.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);
  }

  @Test
  public void readDossierLegislatif2() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/18/03/73/JORFDOLE000018037360.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);
  }

  @Test
  public void readDossierLegislatifTitre() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/17/76/04/JORFDOLE000017760457.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);

  }

  @Test
  public void readDossierLegislatifTitreEtContenu() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/17/76/10/JORFDOLE000017761075.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);
  }

  @Test
  public void readDossierLegislatifLienData() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/34/89/59/JORFDOLE000034895964.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);
  }

  @Test
  public void readDossierLegislatifProjetLoi() {
      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/25/34/41/JORFDOLE000025344180.xml";
      DossierLegislatifReader reader = new DossierLegislatifReader();
      DossierLegislatifXml dl = reader.process(filePath);

      Assert.assertNotNull("Le dossier législatif ne devrait pas être null", dl);
  }

  @Test
  public void readJorfAvecDossierLegislatif() {
      String filePath = FILE_BASE_PATH
            + "/texte/version/JORF/TEXT/00/00/27/64/89/JORFTEXT000027648959.xml";
      TexteReader reader = new TexteReader();
      TexteXml xml = reader.process(filePath);
      TexteSimple es = TexteTransformer.getInstance().transform(xml);

      Assert.assertNotNull("Le texte xml ne devrait pas être null", xml);
      Assert.assertNotEquals("Le texte xml devrait avoir au moins dossier legislatif", 0,
            xml.getDossiersLegislatifsIds().size());

      Assert.assertNotNull("Le texte es ne devrait pas être null", es);
      Assert.assertNotEquals("Le texte es devrait avoir au moins dossier legislatif", 0,
            es.getDossiersLegislatifs().size());
  }

}
