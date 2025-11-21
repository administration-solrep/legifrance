package fr.gouv.lf.www.contactus.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/contact")
public interface ContactUsController {

  @GetMapping(value = "/message")
  ModelAndView getContactUs(HttpServletRequest request);

  @PostMapping(value = "/validation")
  ModelAndView submit(@RequestParam(value="courriel")String courriel, @RequestParam(value="description")String description , String resolutionEcran, String previousUrl, HttpServletRequest request);

}
