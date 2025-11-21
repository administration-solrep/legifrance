package fr.gouv.lf.www.system.controller;

import java.io.InputStream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Controller;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;

@Controller
public class RobotControllerImpl implements RobotController {

  @Override
  public void robot(HttpServletRequest request, HttpServletResponse response) {
      ClassLoader classLoader = getClass().getClassLoader();
      try(InputStream resourceAsStream = classLoader.getResourceAsStream("robots.txt")){
            response.addHeader("Content-disposition", "filename=robot.txt");
            response.setContentType("text/plain");
            IOUtils.copy(resourceAsStream, response.getOutputStream());
            response.flushBuffer();
      } catch (Exception e) {

        throw new TechnicalException("Fichier robot non trouvé");
      }

  }



}
