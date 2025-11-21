package fr.gouv.lf.www.search.controller.lois;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchLodaController {

  public String getLawResults(HttpServletRequest request, Model model) throws ParseException;
}
