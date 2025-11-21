package fr.gouv.lf.www.consult.legi.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/articleComparaison")
public interface ArticleComparaisonController {

  public String compareArticles(HttpServletRequest request, HttpServletResponse response)
        throws ParseException;
}
