package fr.gouv.lf.engine.api.hello;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import fr.gouv.lf.engine.api.controller.EngineController;

@RequestMapping("/hello")
public interface HelloController extends EngineController {

  @RequestMapping(value = "", method = RequestMethod.GET)
  public Greeting greeting();

  @RequestMapping(value = "/{name}", method = RequestMethod.GET)
  public Greeting greeting(@PathVariable(value = "name") String name,
        @RequestParam(value = "prefix", required = false) String prefix,
        @RequestParam(value = "suffix", required = false) String suffix);

  @RequestMapping(value = "sayhello", method = RequestMethod.POST)
  public Greeting sayHello(@RequestBody HelloRequestDTO helloRequest);

}
