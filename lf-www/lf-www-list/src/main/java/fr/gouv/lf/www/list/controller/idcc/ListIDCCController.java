package fr.gouv.lf.www.list.controller.idcc;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface ListIDCCController {
  public String getListResults(HttpServletRequest request, Model model) throws ParseException;
}
