package fr.gouv.lf.www.consult.url.eli.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.shared.controller.AbstractController;

@Controller
@RequestMapping(value = "/eli")
public class EliControllerImpl extends AbstractController implements EliController {

  private static Logger logger = LoggerFactory.getLogger(EliControllerImpl.class);

  @Autowired
  JorfConsultService consultService;

  @Autowired
  private ConsultService legiConsultService;

  @Override
  public ModelAndView displayTextJo(@PathVariable(value = "year") String year,
      @PathVariable(value = "month") String month, @PathVariable(value = "day") String day,
      @PathVariable(value = "number") String number) throws ParseException {

    DataValidationUtil.validateAlways(year);
    DataValidationUtil.validateAlways(month);
    DataValidationUtil.validateAlways(day);
    DataValidationUtil.validateAlways(number);

    ModelAndView mav = new ModelAndView();
    mav.setStatus(HttpStatus.TEMPORARY_REDIRECT);
    mav.setView(new RedirectView("/jorf/jo/" + year + "/" + month + "/" + day + "/" + number));
    return mav;

  }

  @Override
  protected String getMyMenu() {
    return "JO";
  }

  @Override
  public JorfTextDTO getJoCidWithEliOrAlias(String textidEliOrAlias, HttpServletRequest request)
      throws ParseException {
    logger.debug("Eli or Alias : {}", textidEliOrAlias);
    return consultService.getJoCidWithEliOrAlias(textidEliOrAlias);
  }

  @Override
  public GetArticleResponse getArticleWithIdEliOrAlias(String idEliOrAlias) {
    logger.debug("Eli or Alias : {}", idEliOrAlias);
    return this.legiConsultService.getArticleWithIdEliOrAlias(idEliOrAlias);
  }

}
