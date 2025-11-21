package fr.gouv.lf.www.hello.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.debug.service.DebugInfoService;

@Controller
public class HelloControllerImpl implements HelloController {

  private static final String HELLO_VIEW = "hello";

  @Autowired
  private DebugInfoService debugService;

  @Override
  public String greeting(String name, Model model) {

      if (name == null) {
        name = "World !";
      }

      model.addAttribute("name", name);
      return HELLO_VIEW;
  }

  @Override
  public String debugInfo(@PathVariable(value = "code") String code, Model model) {

      // XXX : Data validation
      DataValidationUtil.validateText(code, Action.TEXT, "code");

      if ("swordC1bm2p".equals(code)) {
        model.addAttribute("debugEsInfo", debugService.getElasticStatInfo());

        return "debugInfo";
      }

      return "welcome";
  }

}
