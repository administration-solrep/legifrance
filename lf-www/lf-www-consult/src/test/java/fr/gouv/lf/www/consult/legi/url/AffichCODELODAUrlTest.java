package fr.gouv.lf.www.consult.legi.url;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;

public class AffichCODELODAUrlTest {
  /*private final String externalUrl = "http://localhost:8080";
  private final String dateDuJourText = LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd");
  private final Date dateText = LegifranceDateUtils.asDate("01/01/2018", "dd/MM/yyyy");*/

  @Test
  public void testUrlAffichCodeArticleVigueur() {
    StringBuilder urlRedirect = new StringBuilder("/");
    urlRedirect.append("codes/id/");

    Article article = buildArticleResponse("");
      assertNotNull(article);
      assertTrue(StringUtils.isNotBlank(article.getId()));
      assertFalse(article.getArticleVersions().isEmpty());

      ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), null, article.getId());
      assertNotNull(articleVersion);
      assertTrue(StringUtils.isNotBlank(articleVersion.getId()));
      assertEquals(articleVersion.getEtat(), "VIGUEUR");		// S'assurer que c'est bien la version en vigueur

      urlRedirect.append(articleVersion.getId() + "/");
      DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), articleVersion.getDateDebut(), articleVersion.getDateFin(), true);
      assertTrue(urlRedirect.toString().contains("LEGIARTI000036671287"));
      assertFalse(urlRedirect.toString().contains("2018-03-04"));	// s'assurer que la date n'est pas presente dans l'url
  }

  @Test
  public void testUrlAffichCodeArticleVigueurDiff() {
    StringBuilder urlRedirect = new StringBuilder("/");
    urlRedirect.append("codes/id/");

    Article article = buildArticleResponse("VIGUEUR_DIFF");
      assertNotNull(article);
      assertTrue(StringUtils.isNotBlank(article.getId()));
      assertFalse(article.getArticleVersions().isEmpty());

      ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), null, article.getId());
      assertNotNull(articleVersion);
      assertTrue(StringUtils.isNotBlank(articleVersion.getId()));
      assertEquals(articleVersion.getEtat(), "VIGUEUR_DIFF");		// S'assurer que c'est bien la version en vigueur

      urlRedirect.append(articleVersion.getId() + "/");
      DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), articleVersion.getDateDebut(), articleVersion.getDateFin(), true);
      assertTrue(urlRedirect.toString().contains("LEGIARTI000036671288"));
      assertTrue(urlRedirect.toString().contains("2999-01-01"));	// s'assurer que la date n'est pas presente dans l'url
  }

  @Test
  public void testUrlAffichCodeArticleInitiale() {
    StringBuilder urlRedirect = new StringBuilder("/");
    urlRedirect.append("codes/id/");

    Article article = buildArticleResponse("INITIALE");
      assertNotNull(article);
      assertTrue(StringUtils.isNotBlank(article.getId()));
      assertFalse(article.getArticleVersions().isEmpty());

      ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), null, article.getId());
      assertNotNull(articleVersion);
      assertTrue(StringUtils.isNotBlank(articleVersion.getId()));
      assertEquals(articleVersion.getVersion(), "INITIALE");
      assertEquals(articleVersion.getEtat(), "");					// S'assurer que c'est bien la version initiale

      urlRedirect.append(articleVersion.getId() + "/");
      DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), articleVersion.getDateDebut(), articleVersion.getDateFin(), true);
      assertTrue(urlRedirect.toString().contains("LEGIARTI000006832858"));
      assertFalse(urlRedirect.toString().contains("2000-09-21"));		// s'assurer que la date n'est pas presente dans l'url
  }

  @Test
  public void testUrlAffichCodeArticleModifie() {
    StringBuilder urlRedirect = new StringBuilder("/");
    urlRedirect.append("codes/id/");

    Article article = buildArticleResponse("MODIFIE");
      assertNotNull(article);
      assertTrue(StringUtils.isNotBlank(article.getId()));
      assertFalse(article.getArticleVersions().isEmpty());

      ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), null, article.getId());
      assertNotNull(articleVersion);
      assertTrue(StringUtils.isNotBlank(articleVersion.getId()));
      assertEquals(articleVersion.getEtat(), "MODIFIE");			// S'assurer que c'est bien la version Modifie

      urlRedirect.append(articleVersion.getId() + "/");
      DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), articleVersion.getDateDebut(), articleVersion.getDateFin(), true);
      assertTrue(urlRedirect.toString().contains("LEGIARTI000033038420"));
      assertTrue(urlRedirect.toString().contains("2017-01-01"));	// s'assurer que la date de debut est presente dans l'url
  }

  @Test
  public void testUrlAffichCodeArticleModifieAvecDate() {
    StringBuilder urlRedirect = new StringBuilder("/");
    urlRedirect.append("codes/id/");

    Article article = buildArticleResponse("MODIFIE");
      assertNotNull(article);
      assertTrue(StringUtils.isNotBlank(article.getId()));
      assertFalse(article.getArticleVersions().isEmpty());

      ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), LegifranceDateUtils.asDate("20160101", "yyyyMMdd"), article.getId());
      assertNotNull(articleVersion);
      assertTrue(StringUtils.isNotBlank(articleVersion.getId()));
      assertEquals(articleVersion.getEtat(), "MODIFIE");			// S'assurer que c'est bien la version Modifie

      urlRedirect.append(articleVersion.getId() + "/");
      Date validDate = new Date();
      if(StringUtils.isNotEmpty("20160101")) {
      Date dateTexteConvert = LegifranceDateUtils.asDate("20160101", "yyyyMMdd");
      validDate = articleVersion.getDateDebut();
      if (dateTexteConvert!=null && (articleVersion.getDateDebut().before(dateTexteConvert) || LegifranceDateUtils.isSameDay(articleVersion.getDateDebut(), dateTexteConvert))
            && articleVersion.getDateFin().after(dateTexteConvert)) {
        validDate = dateTexteConvert;
      }
    }
      DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), validDate, articleVersion.getDateFin(), true);
      assertTrue(urlRedirect.toString().contains("LEGIARTI000029738192"));
      assertTrue(urlRedirect.toString().contains("2016-01-01"));	// s'assurer que la date de debut est presente dans l'url
  }



  private Article buildArticleResponse(String version) {
    Article es = new Article();
      es.setIdEli("idEli");
      es.setIdEliAlias("idEliAlias");
      es.setNota("");
      es.setNotaHtml("");
      es.setDateDebut(DataValidationUtil.validateDate("2015-01-01", null, Action.DATE_ISO,"date de version"));
      es.setDateDebutExtension(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
      es.setDateFin(DataValidationUtil.validateDate("2017-01-01", null, Action.DATE_ISO,"date de version"));
      es.setDateFinExtension(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
      es.setId("LEGIARTI000029738192");
      es.setCid("LEGIARTI000006832858");
      es.setNature("Article");
      es.setNum("L121-1");
      es.setOrdre(42949);
      es.setOrigine("LEGI");
      es.setTexte("La Commission nationale du débat public, autorité administrative indépendante, est chargée de veiller au respect de la participation du public au processus d'élaboration des projets d'aménagement ou d'équipement d'intérêt national de l'Etat");
      es.setTexteHtml("<p>La Commission nationale du débat public, autorité administrative indépendante, est chargée de veiller au respect de la participation du public au processus d'élaboration des projets d'aménagement ou d'équipement d'intérêt national de l'Etat,</p>");
      es.setType("AUTONOME");
      es.setVersionArticle("4.0");
      es.setVersionPrecedente("LEGIARTI000022494192");
      es.setSectionParentCid("LEGISCTA000006176636");
      es.setSectionParentId("LEGISCTA000033038422");
      es.setSectionParentTitre("Section 1 : Missions de la Commission nationale du débat public");
      es.getComputedNums().add("L121-1");
      es.setEtat("MODIFIE");

      List<TextTitle> textTitles = new ArrayList<>();
      TextTitle textTile = new TextTitle();
      textTile.setId("LEGITEXT000006074220");
      textTile.setTitre("Code de l'environnement");
      textTile.setTitreLong("Code de l'environnement");
      textTile.setEtat("VIGUEUR");
      textTile.setDateDebut(DataValidationUtil.validateDate("2000-09-21", null, Action.DATE_ISO,"date de version"));
      textTile.setDateFin(DataValidationUtil.validateDate("2999-01-01T", null, Action.DATE_ISO,"date de version"));
      textTile.setCid("LEGITEXT000006074220");
      textTile.setDatePubli(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
      textTile.setDateTexte(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
      textTile.setNature("CODE");
      textTitles.add(textTile);
      es.getTextTitles().addAll(textTitles);

      /*es.getLienModifications().addAll(transformModifications(xml.getLiensModification()));
      es.getLienCitations().addAll(transformCitations(xml.getLiensCitation()));*/

      List<ArticleVersion> articleVersions = new ArrayList<>();
      ArticleVersion aVersion1 = new ArticleVersion();
      aVersion1.setId("LEGIARTI000006832858");
      aVersion1.setEtat("");
      aVersion1.setVersion("INITIALE");
      aVersion1.setDateDebut(DataValidationUtil.validateDate("2000-09-21", null, Action.DATE_ISO,"date de version"));
      aVersion1.setDateFin(DataValidationUtil.validateDate("2002-02-28", null, Action.DATE_ISO,"date de version"));
      articleVersions.add(aVersion1);

      if(!version.equalsIgnoreCase("INITIALE")) {
        ArticleVersion aVersion2 = new ArticleVersion();
        aVersion2.setId("LEGIARTI000006832859");
        aVersion2.setEtat("MODIFIE");
        aVersion2.setVersion("2.0");
        aVersion2.setDateDebut(DataValidationUtil.validateDate("2002-02-28", null, Action.DATE_ISO,"date de version"));
        aVersion2.setDateFin(DataValidationUtil.validateDate("2010-07-14", null, Action.DATE_ISO,"date de version"));
        articleVersions.add(aVersion2);
        ArticleVersion aVersion3 = new ArticleVersion();
        aVersion3.setId("LEGIARTI000022494192");
        aVersion3.setEtat("MODIFIE");
        aVersion3.setVersion("3.0");
        aVersion3.setDateDebut(DataValidationUtil.validateDate("2010-07-14", null, Action.DATE_ISO,"date de version"));
        aVersion3.setDateFin(DataValidationUtil.validateDate("2015-01-01", null, Action.DATE_ISO,"date de version"));
        articleVersions.add(aVersion3);
        ArticleVersion aVersion4 = new ArticleVersion();
        aVersion4.setId("LEGIARTI000029738192");
        aVersion4.setEtat("MODIFIE");
        aVersion4.setVersion("4.0");
        aVersion4.setDateDebut(DataValidationUtil.validateDate("2015-01-01", null, Action.DATE_ISO,"date de version"));
        aVersion4.setDateFin(DataValidationUtil.validateDate("2017-01-01", null, Action.DATE_ISO,"date de version"));
        articleVersions.add(aVersion4);
        ArticleVersion aVersion5 = new ArticleVersion();
        aVersion5.setId("LEGIARTI000033038420");
        aVersion5.setEtat("MODIFIE");
        aVersion5.setVersion("5.0");
        aVersion5.setDateDebut(DataValidationUtil.validateDate("2017-01-01", null, Action.DATE_ISO,"date de version"));
        aVersion5.setDateFin(DataValidationUtil.validateDate("2018-03-04", null, Action.DATE_ISO,"date de version"));
        articleVersions.add(aVersion5);

        if(version.equals("") || version.equalsIgnoreCase("VIGUEUR")){
          ArticleVersion aVersion6 = new ArticleVersion();
          aVersion6.setId("LEGIARTI000036671287");
          aVersion6.setEtat("VIGUEUR");
          aVersion6.setVersion("6.0");
          aVersion6.setDateDebut(DataValidationUtil.validateDate("2018-03-04", null, Action.DATE_ISO,"date de version"));
          aVersion6.setDateFin(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
          articleVersions.add(aVersion6);
        }

        if(version.equals("") || version.equalsIgnoreCase("VIGUEUR") || version.equalsIgnoreCase("VIGUEUR_DIFF")){
          ArticleVersion aVersion7 = new ArticleVersion();
          aVersion7.setId("LEGIARTI000036671288");
          aVersion7.setEtat("VIGUEUR_DIFF");
          aVersion7.setVersion("7.0");
          aVersion7.setDateDebut(DataValidationUtil.validateDate("2999-01-01", null, Action.DATE_ISO,"date de version"));
          aVersion7.setDateFin(DataValidationUtil.validateDate("2999-12-01", null, Action.DATE_ISO,"date de version"));
          articleVersions.add(aVersion7);
        }
      }
      es.getArticleVersions().addAll(articleVersions);

      return es;
  }

}
