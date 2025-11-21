/**
 *
 */
package fr.gouv.lf.www.shared.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import fr.gouv.lf.www.constants.GlobalConstants;

/**
 * @author lreignat
 *
 */
@RequestMapping(value = GlobalConstants.ERROR_URL)
public interface LegiErrorController extends ErrorController {

  @RequestMapping(value = "")
  public String renderErrorPage(HttpServletRequest httpRequest, Model model);

}
