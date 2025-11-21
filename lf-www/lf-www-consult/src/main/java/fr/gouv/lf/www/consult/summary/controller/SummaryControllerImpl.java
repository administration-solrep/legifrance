package fr.gouv.lf.www.consult.summary.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.summary.service.IBuildSummaryService;

/**
 * Controller permettant la construction du sommaire pour :
 * <li>Un code</li>
 * <li>Un texte consolide</li>
 * <li>Un texte JORF</li>
 * <li>Un texte de convention collective</li>
 *
 * @author Sopra-Steria.
 */
@Controller
public class SummaryControllerImpl implements SummaryController {

  private static final Logger logger = LoggerFactory.getLogger(SummaryControllerImpl.class);

  @Autowired
  IBuildSummaryService<TextDTO> buildSummaryServiceTextdto;
  @Autowired
  IBuildSummaryService<JorfTextDTO> buildSummaryServiceJorfTextdto;
  @Autowired
  IBuildSummaryService<KaliContDTO> buildSummaryServiceKaliContdto;

  @Override
  public JSONResult buildSummaryTextDTO(HttpServletRequest request, HttpServletResponse response) {
    logger.debug("Chargement à la demande du sommaire pour un code/texte consolidé.");
    return this.buildSummaryServiceTextdto.buildSummary(request, response);
  }

  @Override
  public JSONResult buildSummaryJorfTextDTO(HttpServletRequest request, HttpServletResponse response) {
    logger.debug("Chargement à la demande du sommaire pour un texte JORF.");
    return this.buildSummaryServiceJorfTextdto.buildSummary(request, response);
  }

  @Override
  public JSONResult buildSummaryKaliTextDTO(HttpServletRequest request, HttpServletResponse response) {
    logger.debug("Chargement à la demande du sommaire pour un text KALI à partir du KALICONT.");
    return this.buildSummaryServiceKaliContdto.buildSummary(request, response);
  }

}
