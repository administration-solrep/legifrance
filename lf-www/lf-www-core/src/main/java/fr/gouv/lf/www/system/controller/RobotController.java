package fr.gouv.lf.www.system.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping(value = {"/robots", "/robot", "/robot.txt", "/robots.txt", "/null"})
public interface RobotController {

  @RequestMapping("")
  public void robot(HttpServletRequest request, HttpServletResponse response);

}
