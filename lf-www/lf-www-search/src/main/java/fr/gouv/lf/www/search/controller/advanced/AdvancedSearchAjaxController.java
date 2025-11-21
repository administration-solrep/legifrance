package fr.gouv.lf.www.search.controller.advanced;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.www.shared.dto.SearchBase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = "/search")
public interface AdvancedSearchAjaxController {

  @GetMapping("/createRule")
  public String createRule(HttpServletRequest request, HttpServletResponse response);

  @GetMapping("/createBlock")
  public String createBlock(HttpServletRequest request, HttpServletResponse response);

  @GetMapping("/advancedFacet/{base}")
  public String getFacetsForBase(HttpServletResponse response, HttpServletRequest request, SearchBase base);


}
