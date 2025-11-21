package fr.gouv.lf.www.list.controller.bodmr;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public interface ListBodmrController {

  public String getListResults(HttpServletRequest request, Model model) throws ParseException;
}
