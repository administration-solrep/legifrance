package fr.gouv.lf.www.list.controller.debatsparlementaires;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;
import fr.gouv.lf.www.list.dto.ListFactory;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;

/**
 * Classe abstraite utilisee pour les tests sur les controllers.
 *
 * @author Sopra-Steria.
 *
 */
public abstract class AbstractDebatParlementaireControllerTest {

  /**
   * Methode permettant de construire une reponse DTO.
   *
   * @return Reponse DTO.
   */
  protected ResultContainerDTO buildResponseDTO() {
    DebatsParlementairesListResponse debatListResponse = new DebatsParlementairesListResponse();
    debatListResponse.getResults().add(buildDebat());
    debatListResponse.setTotalResultNumber(1);
    return ListFactory.constructDebatsParlementairesResult(debatListResponse, new SearchDebatsParlementairesForm());
  }

  /**
   * Methode permettant de construire un debat parlementaire.
   *
   * @return Un objet {@code Debat}.
   */
  protected Debat buildDebat() {
    Debat debat = new Debat();
    debat.setAttachmentUrl("SENAT_11122019.pdf");
    debat.setDisplaySize("1,5 Mo");
    debat.setTypeAssemblee("SN");
    debat.setOrigine("Sénat");
    return debat;
  }
}
