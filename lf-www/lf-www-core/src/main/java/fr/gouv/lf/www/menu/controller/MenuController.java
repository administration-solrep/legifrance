package fr.gouv.lf.www.menu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping(value = "/menu")
public interface MenuController {

  @RequestMapping(value = "", method = RequestMethod.GET)
  public String redirecting(@PathVariable(value = "page") String page, Model model);

}
