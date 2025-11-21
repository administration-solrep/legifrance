package fr.gouv.lf.engine.controller;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.common.base.Strings;

import fr.gouv.lf.engine.api.hello.Greeting;
import fr.gouv.lf.engine.api.hello.HelloController;
import fr.gouv.lf.engine.api.hello.HelloRequestDTO;

@RestController
@ConditionalOnExpression("${hellocontroller.enabled:false}")
public class HelloControllerImpl implements HelloController {

  private static final String DEFAULT_PREFIX = "Hello ";
  private static final String DEFAULT_SUFFIX = " !";
  private static final String DEFAULT_NAME = "World";

  private static final String template = "%s%s%s";

  private final AtomicLong counter = new AtomicLong();

  public HelloControllerImpl() {
      super();
  }

  @Override
  public Greeting greeting() {
      return this.greeting(null, null, null);
  }

  @Override
  public Greeting greeting(@PathVariable(value = "name") String name, String prefix,
        String suffix) {

      if (Strings.isNullOrEmpty(name)) {
        name = DEFAULT_NAME;
      }

      if (Strings.isNullOrEmpty(prefix)) {
        prefix = DEFAULT_PREFIX;
      }

      if (Strings.isNullOrEmpty(suffix)) {
        suffix = DEFAULT_SUFFIX;
      }

      return new Greeting(counter.incrementAndGet(), String.format(template, prefix, name, suffix));
  }

  @Override
  public Greeting sayHello(@RequestBody HelloRequestDTO helloRequest) {
      Greeting greeting = new Greeting();

      String message = String.format(template, helloRequest.getPrefix(), helloRequest.getName(),
            helloRequest.getSuffix());
      long id = counter.incrementAndGet();

      greeting.setId(id);
      greeting.setContent(message);

      return greeting;
  }
}
