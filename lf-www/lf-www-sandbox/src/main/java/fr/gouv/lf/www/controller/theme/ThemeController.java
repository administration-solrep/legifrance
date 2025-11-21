package fr.gouv.lf.www.controller.theme;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping("/theme")
public interface ThemeController {


  @RequestMapping(value="", method=RequestMethod.GET)
  public String theme();


  @RequestMapping(value="/item/{name}", method=RequestMethod.GET)
  public String item(@PathVariable("name") String name);


}
