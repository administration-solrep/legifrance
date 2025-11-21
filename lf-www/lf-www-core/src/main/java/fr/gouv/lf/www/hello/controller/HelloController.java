package fr.gouv.lf.www.hello.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping("/hello")
public interface HelloController {

  @RequestMapping(value = "", method = RequestMethod.GET)
  public String greeting(@PathVariable(value = "name") String name, Model model);

  @RequestMapping(value = "/info/{code:.+}", method = RequestMethod.GET)
  public String debugInfo(@PathVariable(value = "code") String code, Model model);

}
