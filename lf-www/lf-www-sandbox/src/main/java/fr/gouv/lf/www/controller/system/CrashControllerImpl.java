package fr.gouv.lf.www.controller.system;

import org.springframework.stereotype.Controller;


@Controller
public class CrashControllerImpl implements CrashController {

  @Override
  public String triggerException() {
        throw new RuntimeException(
                "Expected: controller used to showcase what " + "happens when an exception is thrown");
    }

}
