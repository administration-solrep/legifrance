package fr.gouv.lf.www.consult.legi.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/chronolegi")
public interface ChronolegiController {

  public String getChronoLegi(HttpServletRequest request, HttpServletResponse response) throws ParseException;


  @RequestMapping(
        value = "/getYear",
        method = RequestMethod.GET)
  public String getVersionByTextCidAndDate(HttpServletRequest request, HttpServletResponse response);

}
