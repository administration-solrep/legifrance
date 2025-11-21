package fr.gouv.lf.www.search.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.www.shared.dto.SearchBase;

@Controller
@RequestMapping("/searchbase")
public interface BaseSelectorController {

  @GetMapping("/facets/{base}")
  public ModelAndView getFacetsForBase(Model model, @PathVariable("base") SearchBase base);

}
