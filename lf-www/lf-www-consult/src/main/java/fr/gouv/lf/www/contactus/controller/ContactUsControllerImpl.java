package fr.gouv.lf.www.contactus.controller;

import fr.gouv.lf.www.email.service.EmailService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ContactUsControllerImpl extends AbstractController implements ContactUsController{

  @Autowired
  private EmailService emailService;

  private static Logger logger = LoggerFactory.getLogger(ContactUsControllerImpl.class);

  @Override
  public ModelAndView getContactUs(HttpServletRequest request) {

    ModelAndView mav = new ModelAndView("displayContactUs");
    getMyConsultTitleMenu(null, mav);
    return mav;
  }

  @Override
  public ModelAndView submit(String courriel , String description, String resolutionEcran, String previousUrl, HttpServletRequest request) {
    ModelAndView mav;
    if(StringUtils.isNotBlank(courriel) && StringUtils.isNotBlank(description)) {
      boolean isSuccessfullySended = emailService.sendMail(courriel, description, resolutionEcran, previousUrl);

      if (!isSuccessfullySended) {
        mav = new ModelAndView("displayContactUsError");
      } else {
        mav = new ModelAndView("displayContactUsSucceed");
      }
    }else{
      mav = new ModelAndView("displayContactUsMissingElement");
    }
    getMyConsultTitleMenu(null, mav);
    return mav;
  }

  @Override
    protected String getMyMenu() {
        return "NOUS_CONTACTER";
    }

}
