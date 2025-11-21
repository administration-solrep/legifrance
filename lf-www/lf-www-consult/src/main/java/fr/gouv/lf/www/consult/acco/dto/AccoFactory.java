package fr.gouv.lf.www.consult.acco.dto;

import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;

public class AccoFactory {

  private AccoFactory() {

  }

  public static AccoDTO buildTextDTO(ConsultAccoResponse response) {
      AccoDTO resText = new AccoDTO();

      resText.setDereferenced(response.isDereferenced());
      resText.setId(response.getAcco().getId());
      resText.setId(response.getAcco().getId());
      resText.setOrigine(response.getAcco().getOrigine());
      resText.setUrl(response.getAcco().getUrl());
      resText.setNature(response.getAcco().getNature());
      resText.setTitreTexte(response.getAcco().getTitreTexte());
      resText.setAttachementUrl(response.getAcco().getAttachementUrl());
      resText.setFileSize(response.getAcco().getFileSize());
      resText.setData(response.getAcco().getData());
      resText.setNumero(response.getAcco().getNumero());
      resText.setSiret(response.getAcco().getSiret());
      resText.setCodeUniteSignataire(response.getAcco().getCodeUniteSignataire());
      resText.setDateMaj(response.getAcco().getDateMaj());
      resText.setDateDepot(response.getAcco().getDateDepot());
      resText.setDateTexte(response.getAcco().getDateTexte());
      resText.setDateEffet(response.getAcco().getDateEffet());
      resText.setDateFin(response.getAcco().getDateFin());
      resText.setDateDiffusion(response.getAcco().getDateDiffusion());
      resText.setCodeApe(response.getAcco().getCodeApe());
      resText.setCodeIdcc(response.getAcco().getCodeIdcc());
      resText.setRaisonSociale(response.getAcco().getRaisonSociale());
      resText.setConformeVersionIntegrale(response.getAcco().isConformeVersionIntegrale());
      resText.setSecteur(response.getAcco().getSecteur());
      resText.setThemes(response.getAcco().getThemes());
      resText.setSyndicats(response.getAcco().getSyndicats());
      resText.setSignataires(response.getAcco().getSignataires());
      resText.setAdressesPostales(response.getAcco().getAdressesPostales());
      resText.setAttachment(response.getAcco().getAttachment());

      return resText;
  }

}
