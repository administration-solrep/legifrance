package fr.gouv.lf.www.list.controller.documentadmin;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface ListDocAdminController {

  public String getListResults(HttpServletRequest request, Model model) throws ParseException;
}
