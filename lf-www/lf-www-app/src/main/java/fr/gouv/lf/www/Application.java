package fr.gouv.lf.www;

import com.google.common.base.Joiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;

import java.net.InetAddress;
import java.net.UnknownHostException;

@SpringBootApplication
public class Application extends SpringBootServletInitializer {

  private static final Logger APPLI_LOGGER = LoggerFactory.getLogger(Application.class);

  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
      SpringApplicationBuilder builder;
      builder = application.sources(Application.class);
      return builder;
  }

  /**
   * Start the main application
   *
   * @param args
   * @throws UnknownHostException
   */
  public static void main(String[] args) throws UnknownHostException {

      SpringApplication application = new SpringApplication(Application.class);
      ConfigurableApplicationContext configurableApplicationContext = application.run(args);
      Environment env = configurableApplicationContext.getEnvironment();
      Joiner joiner = Joiner.on(",");

      String allActiveProfiles = joiner.join(env.getActiveProfiles());
      APPLI_LOGGER.info("Running with Spring profile(s) : {}", allActiveProfiles);

      APPLI_LOGGER.info("\n----------------------------------------------------------\n\t"
            + "Application '{}' is running! Access URLs:\n\t" + "Local: \t\thttp://localhost:{}\n\t"
            + "External: \thttp://{}:{}\n----------------------------------------------------------",
            env.getProperty("spring.application.name"), env.getProperty("server.port"),
            InetAddress.getLocalHost().getHostAddress(), env.getProperty("server.port"));

  }

  @Bean
  public static PropertySourcesPlaceholderConfigurer placeholderConfigurer() {
      PropertySourcesPlaceholderConfigurer propsConfig = new PropertySourcesPlaceholderConfigurer();
      propsConfig.setLocation(new ClassPathResource("git.properties"));
      propsConfig.setIgnoreResourceNotFound(true);
      propsConfig.setIgnoreUnresolvablePlaceholders(true);
      return propsConfig;
  }

}
