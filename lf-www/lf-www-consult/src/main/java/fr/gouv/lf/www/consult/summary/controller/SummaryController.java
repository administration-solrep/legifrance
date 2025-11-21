package fr.gouv.lf.www.consult.summary.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;

/**
 * Interface d'acces au controller permettant la construction du sommaire pour :
 * <li>Un code</li>
 * <li>Un texte consolide</li>
 * <li>Un texte JORF</li>
 * <li>Un texte de convention collective</li>
 *
 * @author Sopra-Steria.
 */
@Controller
@RequestMapping(value = "/sommaire")
public interface SummaryController {

  @ResponseBody
  @GetMapping(value = "/textdto")
  JSONResult buildSummaryTextDTO(HttpServletRequest request, HttpServletResponse response);

  @ResponseBody
  @GetMapping(value = "/jorfTextdto")
  JSONResult buildSummaryJorfTextDTO(HttpServletRequest request, HttpServletResponse response);

  @ResponseBody
  @GetMapping(value = "/kaliTextdto")
  JSONResult buildSummaryKaliTextDTO(HttpServletRequest request, HttpServletResponse response);
}
