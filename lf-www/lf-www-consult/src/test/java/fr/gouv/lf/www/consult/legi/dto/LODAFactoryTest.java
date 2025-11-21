package fr.gouv.lf.www.consult.legi.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.engine.api.model.response.consult.ConsultArticle;
import fr.gouv.lf.engine.api.model.response.consult.ConsultSection;
import fr.gouv.lf.engine.api.model.response.consult.ConsultSubPart;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.www.consult.legi.dto.LODAFactory;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

public class LODAFactoryTest {
  private final String externalUrl = "http://localhost:8080";
  private final Date dateText = LegifranceDateUtils.asDate("01/01/2018", "dd/MM/yyyy");
  private final Date dateTextEnd = LegifranceDateUtils.asDate("01/01/2022", "dd/MM/yyyy");

  @Test
  public void testBuildEmptyText() {
      TextDTO builtText = LODAFactory.buildTextDTO(new ConsultTextResponse(), externalUrl);

      assertNotNull(builtText);
      assertTrue(StringUtils.isBlank(builtText.getId()));
      assertTrue(StringUtils.isBlank(builtText.getTitle()));

      assertEquals(0, builtText.getLstSubParts().size());

  }

  @Test
  public void testBuildLegiVersionOnlyText() {
      TextDTO builtText = LODAFactory.buildTextDTO(buildFakeTextResponse("LEGITEXT000024533541",
            dateText, dateTextEnd, EtatJuridique.VIGUEUR, true), externalUrl);

      checkCommonData(builtText);

      assertEquals("LEGITEXT000024533541", builtText.getId());
      assertEquals("LEGITEXT000024533541", builtText.getCid());

      assertTrue(StringUtils.isNotBlank(builtText.getEli()));
      assertEquals(externalUrl + "/eli/arrete/2011/7/5/AGRM1114981A/jo/texte", builtText.getEli());

      checkSubParts(builtText.getLstSubParts());

  }

  @Test
  public void testBuildVersionnedText() {
      TextDTO builtText = LODAFactory.buildTextDTO(buildFakeTextResponse("JORFTEXT000024532201",
            dateText, dateTextEnd, EtatJuridique.VIGUEUR, true), externalUrl);
      checkCommonData(builtText);

      assertEquals("JORFTEXT000024532201", builtText.getId());
      assertEquals("JORFTEXT000024532201", builtText.getCid());

      assertTrue(StringUtils.isNotBlank(builtText.getEli()));
      assertEquals(externalUrl + "/eli/arrete/2011/7/5/AGRM1114981A/jo/texte", builtText.getEli());

      checkSubParts(builtText.getLstSubParts());
  }

  @Test
  public void testBuildTextWithMinimalData() {
      TextDTO builtText = LODAFactory.buildTextDTO(
            buildFakeTextResponse("JORFTEXT000024532201", null, null, EtatJuridique.VIGUEUR, false),
            null);
      checkCommonData(builtText);
      assertNull(builtText.getEli());
      assertNotNull(builtText.getLstSubParts());
      assertEquals(0, builtText.getLstSubParts().size());

  }

  private void checkCommonData(TextDTO builtText) {
      assertNotNull(builtText);

      assertTrue(StringUtils.isNotBlank(builtText.getVisa()));
      assertTrue(StringUtils.isNotBlank(builtText.getSigners()));

      assertTrue(StringUtils.isNotBlank(builtText.getId()));
      assertTrue(StringUtils.isNotBlank(builtText.getTitle()));
      assertEquals(
            "Arrêté du 5 juillet 2011 portant répartition des quotas d'effort de pêche alloués à la France dans le cadre de la reconstitution de certains stocks d'eau profonde et de cabillaud des zones CIEM III a, IV, VI a, VII a et VII d ainsi que dans les eaux communautaires des zones CIEM II a et V b et dans le cadre de la dérogation prévue dans les zones de reconstitution du stock de cabillaud pour l'année 2011",
            builtText.getTitle());

      assertTrue(StringUtils.isNotBlank(builtText.getNor()));
      assertEquals("AGRM1114981A", builtText.getNor());

      assertTrue(StringUtils.isNotBlank(builtText.getJorfText()));
      assertEquals("JORF n°0205 du 4 septembre 2011", builtText.getJorfText());

      assertTrue(StringUtils.isNotBlank(builtText.getJorfUrl()));
      assertEquals("/jorf/jo/2011/09/04/0205", builtText.getJorfUrl());

      assertTrue(StringUtils.isNotBlank(builtText.getTextNumber()));
      assertEquals("10", builtText.getTextNumber());

      assertNotNull(builtText.getLstSubParts());

  }

  private void checkSubParts(List<SubPartDTO> lstSubParts) {

      assertEquals(4, lstSubParts.size());

      assertTrue(lstSubParts.get(0).isArticle());
      assertEquals("JORFARTI000024532214", lstSubParts.get(0).getId());

      assertTrue(lstSubParts.get(1).isArticle());
      assertEquals("JORFARTI000024532215", lstSubParts.get(1).getId());
      assertTrue(lstSubParts.get(2).isArticle());
      assertEquals("JORFARTI000024532216", lstSubParts.get(2).getId());
      assertTrue(lstSubParts.get(3).isSection());
      assertEquals("JORFSCT000024532218", lstSubParts.get(3).getId());
      assertTrue(lstSubParts.get(3).containsSection());
      assertEquals("Titre 1er", ((SectionDTO) lstSubParts.get(3)).getTitle());

  }

  private Set<ConsultSubPart> buildConsultSubPart() {
      Set<ConsultSubPart> subParts = new LinkedHashSet<>();
      ConsultArticle articleAnnexe = new ConsultArticle();
      ConsultSection sectionAnnexe = new ConsultSection();
      ConsultArticle article0 = new ConsultArticle();
      ConsultArticle article0bis = new ConsultArticle();
      ConsultArticle article1 = new ConsultArticle();
      ConsultArticle article2 = new ConsultArticle();
      ConsultArticle article3 = new ConsultArticle();
      ConsultSection sectionParente = new ConsultSection();

      article1.setCid("JORFARTI000024532214");
      article1.setComporteLiens(false);
      article1.setContent("<p>\n" + "<br/>\n"
            + "L'effort de pêche alloué à la France est réparti entre les organisations de producteurs et les navires non adhérents à une organisation de producteur, tel que défini :\n"
            + "<br/>\n"
            + "― à l'appendice de l'annexe II A du règlement (UE) n° 57/2011 du Conseil du 18 janvier 2011 établissant pour 2011 les possibilités de pêche et les conditions associées pour certains stocks halieutiques et groupes de stocks halieutiques, applicable dans les eaux communautaires et, pour les navires communautaires, dans les eaux soumises à des limitations de captures ;\n"
            + "<br/>\n"
            + "― à l'article 11 du règlement (UE) n° 57/2011 du 18 janvier 2011 établissant pour 2011 les possibilités de pêche et les conditions associées pour les navires français titulaires d'un permis de pêche spécial « espèces d'eau profonde ».</p>");
      article1.setEtat(EtatJuridique.VIGUEUR.toString());
      article1.setId("JORFARTI000024532214");
      article1.setIntOrdre(1);
      article1.setNum("1");
      article1.setModificatorCid("XXXX");
      article1.setModificatorDate(new Date());
      article1.setArticleVersion("1.0");

      article2.setCid("JORFARTI000024532215");
      article2.setComporteLiens(true);
      article2.setContent("<p>\n" + "<br/>\n"
            + "Les quotas d'effort de pêche relatifs au règlement (CE) n° 1342/2008 du Conseil du 18 décembre 2008 établissant un plan à long terme pour les stocks de cabillaud et les pêcheries exploitant ces stocks et abrogeant le règlement (CE) n° 423/2004 :\n"
            + "<br/>\n"
            + "― dans le Skagerrak, la partie de la zone CIEM III a non couverte par le Skagerrak et le Kattegat, la zone CIEM IV et les eaux communautaires de la zone CIEM II a, la zone CIEM VII d, avec :\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 100 mm ;\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 70 mm et inférieur à 100 mm ;\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 16 mm et inférieur à 32 mm ;\n"
            + "<br/>\n"
            + "― chaluts à perche d'un maillage supérieur ou égal à 80 mm et inférieur à 120 mm ;\n"
            + "<br/>\n" + "― filets maillants et filets emmêlants, à l'exception des trémails ;\n"
            + "<br/>\n" + "― trémails ;\n" + "<br/>\n" + "― palangres ;\n" + "<br/>\n"
            + "― dans la zone CIEM VII a, avec :\n" + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 100 mm ;\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 70 mm et inférieur à 100 mm ;\n"
            + "<br/>\n" + "― filets maillants et filets emmêlants, à l'exception des trémails ;\n"
            + "<br/>\n"
            + "― dans la zone CIEM VI a et les eaux communautaires de la zone CIEM V b, avec :\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 100 mm ;\n"
            + "<br/>\n"
            + "― chaluts de fond, sennes danoises et engins traînants similaires, à l'exception des chaluts à perche, d'un maillage supérieur ou égal à 70 mm et inférieur à 100 mm ;\n"
            + "<br/>\n" + "― filets maillants et filets emmêlants, à l'exception des trémails ;\n"
            + "<br/>\n" + "― palangres,\n" + "<br/>\n"
            + "alloués à la France pour l'année 2011 conformément à l'annexe II A du règlement (UE) n° 57/2011 du Conseil du 18 janvier 2011 établissant, pour 2011, les possibilités de pêche et les conditions associées pour certains stocks halieutiques et groupes de stocks halieutiques, applicables dans les eaux communautaires et, pour les navires communautaires, dans les eaux soumises à des limitations de captures, sont répartis comme fixé aux annexes 1, 2 et 6 du présent arrêté.</p>");
      article2.setEtat(EtatJuridique.VIGUEUR.toString());
      article2.setId("JORFARTI000024532215");
      article2.setIntOrdre(2);
      article2.setNum("2");
      article2.setModificatorCid("XXXX");
      article2.setModificatorDate(new Date());
      article2.setArticleVersion("1.0");

      article3.setCid("JORFARTI000024532216");
      article3.setComporteLiens(false);
      article3.setContent("pouet");
      article3.setEtat(EtatJuridique.VIGUEUR.toString());
      article3.setId("JORFARTI000024532216");
      article3.setIntOrdre(3);
      article3.setNum("3");
      article3.setModificatorCid("XXXX");
      article3.setModificatorDate(new Date());
      article3.setArticleVersion("3.0");

      article0.setCid("JORFARTI000024532212");
      article0.setComporteLiens(false);
      article0.setEtat(EtatJuridique.ABROGE.toString());
      article0.setId("JORFARTI000024532212");
      article0.setIntOrdre(1);
      article0.setNum("0");
      article0.setModificatorCid("XXXX");
      article0.setModificatorDate(new Date());
      article0.setArticleVersion("INITIALE");

      article0bis.setCid("JORFARTI000024532213");
      article0bis.setComporteLiens(false);
      article0bis.setEtat(EtatJuridique.ABROGE.toString());
      article0bis.setId("JORFARTI000024532213");
      article0bis.setIntOrdre(2);
      article0bis.setNum("0 bis");
      article0bis.setModificatorCid("XXXX");
      article0bis.setModificatorDate(new Date());
      article0bis.setArticleVersion("1.0");

      articleAnnexe.setCid("JORFARTI000024532217");
      articleAnnexe.setComporteLiens(false);
      articleAnnexe.setContent("pouet");
      articleAnnexe.setEtat(EtatJuridique.VIGUEUR.toString());
      articleAnnexe.setId("JORFARTI000024532217");
      articleAnnexe.setIntOrdre(1);
      articleAnnexe.setModificatorCid("XXXX");
      articleAnnexe.setModificatorDate(new Date());
      articleAnnexe.setArticleVersion("1.0");

      sectionParente.setCid("JORFSCT000024532218");
      sectionParente.setId("JORFSCT000024532218");
      sectionParente.setEtat(EtatJuridique.VIGUEUR.toString());
      sectionParente.setIntOrdre(4);
      sectionParente.setTitle("Titre 1er");

      sectionAnnexe.setCid("JORFSCT000024532219");
      sectionAnnexe.setId("JORFSCT000024532219");
      sectionAnnexe.setEtat(EtatJuridique.VIGUEUR.toString());
      sectionAnnexe.setIntOrdre(4);
      sectionAnnexe.setTitle("Annexe");

      sectionParente.getArticles().add(article0);
      sectionParente.getArticles().add(article0bis);
      sectionParente.getSections().add(sectionAnnexe);

      sectionAnnexe.getArticles().add(articleAnnexe);

      subParts.add(article2);
      subParts.add(article3);
      subParts.add(article1);
      subParts.add(sectionParente);

      return subParts;
  }

  private ConsultTextResponse buildFakeTextResponse(String cid, Date textBeginDate,
        Date textEndDate, EtatJuridique etatJur, boolean withArticlesOrSection) {
      ConsultTextResponse response = new ConsultTextResponse();
      response.setId(cid);
      response.setTitle(
            "Arrêté du 5 juillet 2011 portant répartition des quotas d'effort de pêche alloués à la France dans le cadre de la reconstitution de certains stocks d'eau profonde et de cabillaud des zones CIEM III a, IV, VI a, VII a et VII d ainsi que dans les eaux communautaires des zones CIEM II a et V b et dans le cadre de la dérogation prévue dans les zones de reconstitution du stock de cabillaud pour l'année 2011");

      response.setJurisState(etatJur.toString());
      response.setCid(cid);
      response.setModifDate(textBeginDate);
      response.setJurisDate(textBeginDate, textEndDate);
      response.setNor("AGRM1114981A");
      response.setJorfText("JORF n°0205 du 4 septembre 2011");
      response.setDateParution(LegifranceDateUtils.asDate("04-09-2011", "dd-MM-yyyy"));
      response.setEli("/eli/arrete/2011/7/5/AGRM1114981A/jo/texte");
      response.setNumParution("0205");
      response.setTextNumber("10");

      if (withArticlesOrSection) {
        response.setSubParts(buildConsultSubPart());
      }

      response.setVisa("<p align=\"left\">\n" + "<br/>\n"
            + "Le ministre de l'agriculture, de l'alimentation, de la pêche, de la ruralité et de l'aménagement du territoire,\n"
            + "<br/>\n" + "Vu le traité sur le fonctionnement de l'Union européenne ;\n" + "<br/>\n"
            + "Vu le règlement (CEE) n° 2807/83 de la Commission du 22 septembre 1983 définissant les modalités particulières de l'enregistrement des informations relatives aux captures de poisson par les Etats membres ;\n"
            + "<br/>\n"
            + "Vu le règlement (CE) n° 2347/2002 du Conseil du 16 décembre 2002 établissant des conditions spécifiques d'accès aux pêcheries des stocks d'eau profonde et fixant les exigences y afférentes ;\n"
            + "<br/>\n"
            + "Vu le règlement (CE) n° 2371/2002 du Conseil du 20 décembre 2002 relatif à la conservation et à l'exploitation durable des ressources halieutiques dans le cadre de la politique commune de la pêche ;\n"
            + "<br/>\n"
            + "Vu le règlement (CE) n° 1342/2008 du Conseil du 18 décembre 2008 établissant un plan à long terme pour les stocks de cabillaud et les pêcheries exploitant ces stocks et abrogeant le règlement CE n° 423/2004 ;\n"
            + "<br/>\n"
            + "Vu le règlement (CE) n° 1224/2009 du Conseil du 20 novembre 2009 instituant un régime communautaire de contrôle afin d'assurer le respect des règles de la politique commune de la pêche, modifiant les règlements (CE) n° 847/96, (CE) n° 2371/2002, (CE) n° 811/2004, (CE) n° 768/2005, (CE) n° 2115/2005, (CE) n° 2166/2005, (CE) n° 388/2006, (UE) n° 509/2007, (UE) n° 676/2007, (UE) n° 1098/2007, (UE) n° 1300/2008, (UE) n° 1342/2008 et abrogeant les règlements (CEE) n° 2847/93, (CE) n° 1627/94 et (CE) n° 1966/2006 ;\n"
            + "<br/>\n"
            + "Vu le règlement (UE) n° 1225/2010 du Conseil du 13 décembre 2010 établissant, pour 2011 et 2012, les possibilités de pêche des navires de l'Union européenne pour des stocks de poissons de certaines espèces d'eau profonde ;\n"
            + "<br/>\n"
            + "Vu le règlement (UE) n° 57/2011 du Conseil du 18 janvier 2011 établissant, pour 2011, les possibilités de pêche pour certains stocks halieutiques et groupes de stocks halieutiques, applicables dans les eaux de l'UE et, pour les navires de l'UE, dans certaines eaux n'appartenant pas à l'UE ;\n"
            + "<br/>\n" + "Vu le code rural et de la pêche maritime ;\n" + "<br/>\n" + "Vu le\n"
            + "<a alt=\"Décret n°90-94 du 25 janvier 1990 (M)\" href=\"/affichTexte.do?cidTexte=JORFTEXT000000525077&categorieLien=cid\">décret n° 90-94 du 25 janvier 1990</a>\n"
            + "pris pour l'application des articles 3 et 13 du décret du 9 janvier 1852 modifié sur l'exercice de la pêche maritime ;\n"
            + "<br/>\n" + "Vu le\n"
            + "<a alt=\"Décret n°90-95 du 25 janvier 1990 (V)\" href=\"/affichTexte.do?cidTexte=JORFTEXT000000708331&categorieLien=cid\">décret n° 90-95 du 25 janvier 1990</a>\n"
            + "modifié pris pour l'application de l'article 3 du décret du 9 janvier 1852 modifié fixant les conditions générales d'exercice de la pêche maritime dans les zones de pêche non couvertes par la réglementation de conservation et de gestion ;\n"
            + "<br/>\n" + "Vu le\n"
            + "<a alt=\"Décret n°2010-130 du 11 février 2010 (V)\" href=\"/affichTexte.do?cidTexte=JORFTEXT000021817062&categorieLien=cid\">décret n° 2010-130 du 11 février 2010</a>\n"
            + "relatif à l'organisation et aux missions des directions interrégionales de la mer ;\n"
            + "<br/>\n" + "Vu le\n"
            + "<a alt=\"Décret n°2010-315 du 22 mars 2010 (V)\" href=\"/affichTexte.do?cidTexte=JORFTEXT000022009995&categorieLien=cid\">décret n° 2010-315 du 22 mars 2010</a>\n"
            + "relatif à l'expérimentation de la fixation de limitations individuelles des captures et de l'effort de pêche ;\n"
            + "<br/>\n"
            + "Vu l'arrêté du 10 février 1984 déterminant les limites des circonscriptions des affaires maritimes ;\n"
            + "<br/>\n"
            + "Vu l'arrêté du 26 décembre 2006 établissant les modalités de répartition et de gestion collective des possibilités de pêche (quotas de captures et quotas d'effort de pêche) des navires français immatriculés dans la Communauté européenne ;\n"
            + "<br/>\n"
            + "Vu l'arrêté du 22 septembre 2010 établissant les modalités de mise en œuvre du\n"
            + "<a alt=\"Décret n°2010-315 du 22 mars 2010 (V)\" href=\"/affichTexte.do?cidTexte=JORFTEXT000022009995&categorieLien=cid\">décret n° 2010-315 du 22 mars 2010</a>\n"
            + "relatif à l'expérimentation de la fixation de limitations individuelles des captures et de l'effort de pêche pour l'année 2011 ;\n"
            + "<br/>\n"
            + "Vu l'avis du Comité national des pêches maritimes et des élevages marins en date du 29 juin 2011 ;\n"
            + "<br/>\n" + "Vu les avis des organisations professionnelles concernées,\n" + "<br/>\n"
            + "Arrête :</p>");
      response.setSigners("<p align=\"left\">\n" + "<br> Fait le 5 juillet 2011.</br>\n" + "</p>\n"
            + "<p align=\"center\">\n" + "<br>Pour le ministre et par délégation :</br>\n"
            + "<br>Le directeur des pêches maritimes</br>\n" + "<br>et de l'aquaculture,</br>\n"
            + "<br>P. Mauguin</br>\n" + "</p>\n" + "<p align=\"left\">\n" + "<br> </br>\n"
            + "</p>");

      return response;
  }
}
