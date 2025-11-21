package fr.gouv.lf.www.controller.theme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ThemeControllerImpl implements ThemeController {

  private static final Logger LOGGER = LoggerFactory.getLogger(ThemeControllerImpl.class);

  @Override
  public String theme() {
    return "views/theme/theme";
  }




  @Override
  public String item(@PathVariable("name") String name) {

    LOGGER.info("ThemeControllerImpl -> name="+name);

    return "views/theme/"+name;
  }

}
