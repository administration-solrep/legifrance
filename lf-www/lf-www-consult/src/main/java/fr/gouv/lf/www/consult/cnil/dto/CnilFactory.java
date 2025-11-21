package fr.gouv.lf.www.consult.cnil.dto;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;

public class CnilFactory {

  private CnilFactory() {

  }

  public static TextDTO buildTextDTO(ConsultCnilTextResponse engineText) {
      TextDTO resText = new TextDTO();

      resText.setDereferenced(engineText.isDereferenced());
      resText.setId(engineText.getText().getId());
      resText.setCid(engineText.getText().getCid());
      resText.setTitle(engineText.getText().getTitre());
      resText.setTitreLong(engineText.getText().getTitreLong());
      resText.setHtml(engineText.getText().getTexteHtml());
      resText.setModifDate(engineText.getText().getDateDerniereModif());
      if (engineText.getText().getNor() != null) {
        resText.setNor(engineText.getText().getNor());
      }
      resText.setNumDeliberation(engineText.getText().getNum());
      resText.setNatureDeliberation(engineText.getText().getNatureDelib());
      EtatJuridique currentEtat = EtatJuridique.getEnumFromString(engineText.getText().getEtat());
      resText.setEtat(currentEtat.getValue());
      resText.setDatePublication(engineText.getText().getDatePubli());
      return resText;
  }

}
