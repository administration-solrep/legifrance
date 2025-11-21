package fr.gouv.lf.www.consult.juri.dto;

import java.util.stream.Collectors;

import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.commons.impl.model.texte.TexteSommaire;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListPlanClassementJuriResponse;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;

public class JuriFactory {

  private JuriFactory() {

  }

  public static TextDTO buildTextDTO(ConsultJuriTextResponse engineText) {
      TextDTO resText = new TextDTO();

      resText.setDereferenced(engineText.isDereferenced());
      resText.setId(engineText.getText().getId());
      resText.setCid(engineText.getText().getCid());
      resText.setTitle(engineText.getText().getTitre());
      resText.setHtml(engineText.getText().getTexteHtml().replaceAll("<BR></BR>", "<BR/>"));
      resText.setModifDate(engineText.getText().getDateDerniereModif());
      return resText;
  }

  public static TextAdminDTO buildAdminTextDTO(ConsultJuriTextResponse engineText) {
      TexteSimple text = engineText.getText();

      TextAdminDTO resText = new TextAdminDTO();
      resText.setId(text.getId());
      resText.setCid(text.getCid());
      resText.setTitle(text.getTitre());
      resText.setHtml(text.getTexteHtml().replaceAll("<BR></BR>", "<BR/>"));
      resText.setModifDate(text.getDateDerniereModif());
      resText.setAbstrats(
              text.getSommaire().stream().filter(sommaire -> sommaire.getAbstrats() != null)
                        .map(TexteSommaire::getAbstrats).collect(Collectors.joining("<br>")));
      resText.setResume(
              text.getSommaire().stream().filter(sommaire -> sommaire.getResumePrincipal() != null)
                      .map(TexteSommaire::getResumePrincipal).collect(Collectors.joining("<br>")));
      resText.setPresident(text.getPresident());
      resText.setAvocats(text.getAvocats());
      resText.setCommissaire(text.getCommissaire());
      resText.setFormation(text.getFormation());
      resText.setRapporteur(text.getRapporteur());
      resText.setJuridiction(text.getJuridiction());
      resText.setNature(text.getNature());
      resText.setOrigine(text.getOrigine());
      resText.setNum(text.getNum());
      resText.setEcli(text.getEcli());
      resText.setPublication(text.getPublicationRecueil());
      resText.setDateLecture(text.getDateTexte());
      resText.setCitation(text.getCitationJpHtml());
      resText.setDereferenced(engineText.isDereferenced());

      return resText;
  }

  /**
   * Methode permettant de construire le DTO pour un texte consulte du fonds JUFI.
   *
   * @param engineText Donnees provenant de lf-engine.
   * @return Le DTO pour un texte consulte du fonds JUFI.
   */
  public static TextJufiDTO buildJufiTextDTO(ConsultJuriTextResponse engineText) {
    TextJufiDTO textJufiDTO = new TextJufiDTO();
    TexteSimple simpleText = engineText.getText();
    if (simpleText != null) {
      textJufiDTO.setId(simpleText.getId());
      textJufiDTO.setCid(simpleText.getCid());
      textJufiDTO.setDemandeur(simpleText.getDemandeur());
      textJufiDTO.setTitle(simpleText.getTitre() + " " + textJufiDTO.getLabelOfPublication());
      textJufiDTO.setHtml(simpleText.getTexteHtml().replaceAll("<BR></BR>", "<BR/>"));
      textJufiDTO.setModifDate(simpleText.getDateDerniereModif());
            //[1.8.0][ALM-978] 13451: [JUFI] - pour la section analyse, descripteurs=contenuResume et resume=contenuAbstrats
      String descripteurs = (DtoFactoryUtils.clearTagsInChain(
          simpleText.getSommaire().stream().filter(sommaire -> sommaire.getResumePrincipal() != null)
              .map(TexteSommaire::getResumePrincipal).collect(Collectors.joining("<br>"))));
      textJufiDTO.setDescripteurs(descripteurs);
      textJufiDTO.setResume((
          simpleText.getSommaire().stream().filter(sommaire -> sommaire.getAbstrats() != null)
              .map(TexteSommaire::getAbstrats).collect(Collectors.joining("<br>OOOOO"))));
      textJufiDTO.setPresident(simpleText.getPresident());
      textJufiDTO.setAvocats(simpleText.getAvocats());
      textJufiDTO.setCommissaire(simpleText.getCommissaire());
      textJufiDTO.setFormation(simpleText.getFormation());
      textJufiDTO.setRapporteur(simpleText.getRapporteur());
      textJufiDTO.setJuridiction(simpleText.getJuridiction());
      textJufiDTO.setNature(simpleText.getNature());
      textJufiDTO.setOrigine(simpleText.getOrigine());
      textJufiDTO.setNum(simpleText.getNum());
      textJufiDTO.setEcli(simpleText.getEcli());
      textJufiDTO.setPublication(simpleText.getPublicationRecueil());
      textJufiDTO.setDateLecture(simpleText.getDateTexte());
      textJufiDTO.setCitation(DtoFactoryUtils.clearTagsInChain(simpleText.getCitationJpHtml()));
      textJufiDTO.setDereferenced(engineText.isDereferenced());
    }
    return textJufiDTO;
  }



  public static TextJuriDTO buildJuriTextDTO(ConsultJuriTextResponse engineText) {
      TexteSimple text = engineText.getText();

      TextJuriDTO resText = new TextJuriDTO();
      resText.setId(text.getId());
      resText.setCid(text.getCid());
      resText.setTitle(text.getTitre());
      resText.setHtml(text.getTexteHtml().replaceAll("<BR></BR>", "<BR/>"));
      resText.setModifDate(text.getDateDerniereModif());
      for (TexteSommaire sommaire : text.getSommaire()) {
        resText.getSommaire().add(sommaire);
      }
      resText.setPresident(text.getPresident());
      resText.setAvocats(text.getAvocats());
      resText.setAvocatsGl(text.getAvocatGl());
      resText.setRapporteur(text.getRapporteur());
      resText.setFormation(text.getFormation());
      resText.setJuridiction(text.getJuridiction());
      resText.setNature(text.getNature());
      resText.setOrigine(text.getOrigine());
      resText.setNum(text.getNumeroAffaire().stream().collect(Collectors.joining(", ")));
      resText.setProvenance(text.getProvenance());
      resText.setEcli(text.getEcli());
      resText.setSolution(text.getSolution());
      resText.setDecision(text.getDecisionAttaquee());
      resText.setTypePublicationBulletin(text.getTypePublicationBulletin());
      resText.setCitation(text.getCitationJpHtml());
      resText.setDateLecture(text.getDateTexte());
      resText.setPublication(text.getOriginePubli());
      resText.setDereferenced(engineText.isDereferenced());
      for (TexteLien lien : text.getLiens()) {
        if ("SUITE_PROCEDURALE".equalsIgnoreCase(lien.getTypeLien())) {
            resText.getLiensInterne().add(lien);
        } else {
            resText.getLiensExterne().add(lien);
        }
      }

      return resText;
  }

  public static TextConstitDTO buildConstitTextDTO(ConsultJuriTextResponse engineText) {
      TextConstitDTO resText = new TextConstitDTO();

      TexteSimple text = engineText.getText();
      resText.setId(text.getId());
      resText.setCid(text.getCid());
      resText.setTitle(text.getTitre());
      resText.setHtml(text.getTexteHtml().replaceAll("<BR></BR>", "<BR/>"));
      resText.setNum(text.getNum());
      resText.setEcli(text.getEcli());
      resText.setNature(text.getNature());
      resText.setOrigine(text.getOrigine());
      resText.setNor(text.getNor());
      resText.setTitreJo(text.getTitreJo());
      resText.setJorfText(text.getIdTexteJo());
      resText.setUrlConstit(text.getUrlCC());
      resText.setDateJo(text.getDateJo());
      resText.setNumJo(text.getNumJo());
      resText.setIdConteneur(text.getIdConteneur());
      resText.setCitation(text.getCitationJpHtml());
      resText.setDereferenced(engineText.isDereferenced());

      return resText;
  }

  public static TextJuriDTO buildJuriPlanClassementDTO(GetListPlanClassementJuriResponse enginePlanClassement){
      TextJuriDTO resText = new TextJuriDTO();
      resText.getListPlanClassement().addAll(enginePlanClassement.getListPlanClassementJuri());
      resText.setTotalHitPdc(enginePlanClassement.getTotalNbResult());

      return resText;
  }


}
