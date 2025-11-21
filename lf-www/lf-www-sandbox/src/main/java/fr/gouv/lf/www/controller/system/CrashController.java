package fr.gouv.lf.www.controller.system;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@RequestMapping(value = "/oups")
public interface CrashController {


    @RequestMapping(value = "", method = RequestMethod.GET)
    public String triggerException();


}
