package fr.gouv.lf.engine.api.model.request.consult;

import java.util.Date;

/**
 * Requête de consultation pour un texte LODA
 */
public class LawDecreeConsultRequest extends LegiConsultRequest {

  /**
   * Do not use ! Jackson purpose only.
   */
  public LawDecreeConsultRequest() {
      super();
  }

  public LawDecreeConsultRequest(String textId, Date date,String searchedString) {
      super(textId, date,searchedString);
  }

  public LawDecreeConsultRequest(String textId, Date date) {
        super(textId, date);
    }

}
