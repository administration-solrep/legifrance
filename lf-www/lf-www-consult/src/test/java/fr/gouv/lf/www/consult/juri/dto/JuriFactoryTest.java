package fr.gouv.lf.www.consult.juri.dto;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.commons.impl.model.texte.TexteSommaire;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link JuriFactory}.
 *
 * @author Sopra-Steria.
 */
public class JuriFactoryTest {

  @Test
  public void testBuildJuriTextDTO() {
    TextJuriDTO textJuriDTO = JuriFactory.buildJuriTextDTO(buildConsultJuriTextResponse(Fond.JURI));
    assertNotNull("Le DTO généré est nul.", textJuriDTO);
    assertEquals("JURITEXT000041975835", textJuriDTO.getId());
    assertEquals("19/008001", textJuriDTO.getNum());
    assertEquals("Cs", textJuriDTO.getFormation());
    assertEquals("CAPP", textJuriDTO.getProvenance());
    assertEquals("Cour d'appel de Nancy", textJuriDTO.getJuridiction());
    assertEquals("Cour d'appel de Nancy, 28 mai 2020, 19/008001", textJuriDTO.getTitle());
    assertEquals("Infirme partiellement, réforme ou modifie certaines dispositions de la décision déférée",textJuriDTO.getSolution());
    assertFalse(StringUtils.isEmpty(textJuriDTO.getHtml()));
  }

  @Test
  public void testBuildJufiTextDTO() {
    TextJufiDTO textJufiDTO = JuriFactory.buildJufiTextDTO(buildConsultJuriTextResponse(Fond.JUFI));
    assertNotNull("Le DTO généré est nul.", textJufiDTO);
    assertEquals("JUFITEXT000038033855", textJufiDTO.getId());
    assertEquals("Arrêt", textJufiDTO.getNature());
    assertEquals("COUR DES COMPTES", textJufiDTO.getJuridiction());
    assertEquals("C", textJufiDTO.getPublication());
    assertEquals("Troisième Chambre", textJufiDTO.getFormation());
    assertEquals("Solignac, Muriel", textJufiDTO.getRapporteur());
    assertEquals("Riou-Canals, Mireille", textJufiDTO.getCommissaire());
    assertEquals("JUFITEXT000038033855", textJufiDTO.getId());
    assertEquals("JUFITEXT000038033855", textJufiDTO.getId());
    assertTrue("Le DTO ne contient pas de texte.", StringUtils.isNotBlank(textJufiDTO.getHtml()));
    assertTrue("Le DTO ne contient pas de titre.", StringUtils.isNotBlank(textJufiDTO.getTitle()));
    assertTrue("Le DTO ne contient pas de descripteurs.", StringUtils.isNotBlank(textJufiDTO.getDescripteurs()));
    assertEquals("Centre communal d'action sociale", textJufiDTO.getResume());
    assertEquals("Sur les remboursements externes venant en déduction du débet d'un comptable, notamment Recueil 2008, p. 3. Sur la responsabilité du comptable pour faits d'un régisseur, voir une espèce très semblable, Recueil, 1997, p. 147. Il y a lieu d'observer que le régime de responsabilité personnelle et pécuniaire du comptable pour faits du régisseur a été largement changé par le décret 2005-1601 du 19 décembre 2005 qui a modifié les articles R. 1617-1 et suivants du code général des collectivités territoriales et aboutit à ce que le régisseur est désormais, en pratique, une sorte de comptable subordonné du comptable principal. Les faits ici invoqués sont antérieurs à ce texte", textJufiDTO.getCitation());
  }

  private ConsultJuriTextResponse buildConsultJuriTextResponse(Fond fund) {
    ConsultJuriTextResponse juriTextResponse = new ConsultJuriTextResponse();
    if (Fond.JUFI.equals(fund)) {
      juriTextResponse.setText(buildSimpleTextJUFI());
    } else if (Fond.JURI.equals(fund)) {
      juriTextResponse.setText(buildSimpleTextJURI());
    }
    return juriTextResponse;
  }

  private TexteSimple buildSimpleTextJURI() {
    TexteSimple simpleTextJURI = new TexteSimple();
    simpleTextJURI.setId("JURITEXT000041975835");
    simpleTextJURI.setNumeroAffaire(List.of("19/008001"));
    simpleTextJURI.setOrigine("JURI");
    simpleTextJURI.setNature("ARRET");
    simpleTextJURI.setJuridiction("Cour d'appel de Nancy");
    simpleTextJURI.setSolution("Infirme partiellement, réforme ou modifie certaines dispositions de la décision déférée");
    simpleTextJURI.setPublicationRecueil("C");
    simpleTextJURI.setFormation("CS");
    simpleTextJURI.setProvenance("CAPP");
    simpleTextJURI.setSiegeAppel("NANCY");
    simpleTextJURI.setTitre("Cour d'appel de Nancy, 28 mai 2020, 19/008001");
    simpleTextJURI.setJuridictionJudiciaire("Juridictions d'appel");
    simpleTextJURI.setTitreLong("Cour d'appel de Nancy, 28 mai 2020, 19/008001");
    simpleTextJURI.setTexteHtml("ARRÊT No /2020 PH DU 28 MAI 2020 No RG 19/00800 - No Portalis DBVR-V-B7D-EKSI PN/MA Conseil de Prud'hommes - Formation paritaire d'EPINAL 18/0114 31 janvier 2019 COUR D'APPEL DE NANCY CHAMBRE SOCIALE - SECTION 2 APPELANTE : ASSOCIATION DÉPARTEMENTALE DES AMIS ET PARENTS D‘ENFANTS INADAPTÉS DES VOSGES - ADAPEI 88 représentée par son président pour ce domicilié au siège [...] [...]");
    return simpleTextJURI;
  }

  private TexteSimple buildSimpleTextJUFI() {
    TexteSimple simpleTextJUFI = new TexteSimple();
    simpleTextJUFI.setId("JUFITEXT000038033855");
    simpleTextJUFI.setOrigine("JUFI");
    simpleTextJUFI.setNature("Arrêt");
    simpleTextJUFI.setNum("S-2018-4015");
    simpleTextJUFI.setJuridiction("COUR DES COMPTES");
    simpleTextJUFI.setNatureJuridiction("COURS_COMPTES");
    simpleTextJUFI.setDateTexte(null);
    simpleTextJUFI.setPublicationRecueil("C");
    simpleTextJUFI.setFormation("Troisième Chambre");
    simpleTextJUFI.setRapporteur("Solignac, Muriel");
    simpleTextJUFI.setCommissaire("Riou-Canals, Mireille");
    simpleTextJUFI.setNature("Arrêt");
    simpleTextJUFI.setTitre(
        "COUR DES COMPTES - Troisième Chambre - Arrêt - 21/12/2018 - Institut d'études politiques (IEP) d'Aix-en-Provence - Exercices 2011 à 2013 - n° S-2018-4015");
    simpleTextJUFI.setTitreLong(
        "COUR DES COMPTES - Troisième Chambre - Arrêt - 21/12/2018 - Institut d'études politiques (IEP) d'Aix-en-Provence - Exercices 2011 à 2013 - n° S-2018-4015");
    simpleTextJUFI.setTexteHtml("La Cour, Vu le réquisitoire n°2017-21 RQ-DB en date du 9 mai 2017, par lequel le Procureur général près la Cour des comptes a saisi la troisième chambre de la Cour des comptes ...");
    simpleTextJUFI.getSommaire().addAll(buildListTexteSommaire());
    simpleTextJUFI.setCitationJpHtml("<br clear='none'/>Sur les remboursements externes venant en déduction du débet d'un comptable, <I _fckxhtmljob='1'> notamment Recueil 2008, p. 3. Sur la responsabilité du comptable pour faits d'un régisseur, voir une espèce très semblable, Recueil, 1997, p. 147. Il y a lieu d'observer que le régime de responsabilité personnelle et pécuniaire du comptable pour faits du régisseur a été largement changé par le décret 2005-1601 du 19 décembre 2005 qui a modifié les articles R. 1617-1 et suivants du code général des collectivités territoriales et aboutit à ce que le régisseur est désormais, en pratique, une sorte de comptable subordonné du comptable principal. Les faits ici invoqués sont antérieurs à ce texte<br clear='none'/><br clear='none'/>");
    return simpleTextJUFI;
  }

  private List<TexteSommaire> buildListTexteSommaire() {
    List<TexteSommaire> lstSommaire = new ArrayList<>();
    TexteSommaire ts = new TexteSommaire();
    ts.setAbstrats(
        "Statuant en appel, la Cour avait enjoint à un comptable de reverser le manquant en deniers résultant, dans la caisse du centre communal d'action sociale, de détournements opérés par une régisseuse placée sous son autorité. En réponse, le comptable exposait que depuis lors un remboursement partiel était intervenu et qu'une sûreté suffisante avait été prise sur les biens de cette personne, décédée depuis. Un manquant subsistant cependant tant que la sûreté n'avait pas été réalisée, la Cour a constitué le comptable en débet pour le montant restant dû.");
    ts.setResumePrincipal("Centre communal d'action sociale<br/>");
    lstSommaire.add(ts);
    return lstSommaire;
  }
}
