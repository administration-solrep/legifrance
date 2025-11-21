package fr.gouv.lf.www.consult.url.anciensite;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping(value = "/affichLoiPreparation.do")
public interface AffichLoiPreparationProxyController {

  @RequestMapping(value = "", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response) throws ParseException;

}
