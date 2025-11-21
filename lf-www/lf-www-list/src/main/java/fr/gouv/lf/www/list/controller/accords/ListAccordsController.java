package fr.gouv.lf.www.list.controller.accords;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface ListAccordsController {

  public String getListResults(HttpServletRequest request, Model model) throws ParseException;
}
