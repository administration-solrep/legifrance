package fr.gouv.lf.www.list.controller.circ;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface ListCircController {

  public String getListResults(HttpServletRequest request, Model model) throws ParseException;
}
