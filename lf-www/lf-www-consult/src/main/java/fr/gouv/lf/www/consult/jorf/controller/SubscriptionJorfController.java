package fr.gouv.lf.www.consult.jorf.controller;

import java.rmi.RemoteException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/abo_jorf")
public interface SubscriptionJorfController {

  @PostMapping(value = "/abonnement")
  public ModelAndView subscribe(@RequestParam(value = "email") String email, ModelMap model);

  @PostMapping(value = "/desabonnement")
  public ModelAndView unsubscribe(@RequestParam(value = "email") String email, ModelMap model);

  @GetMapping(value = "/confirmation-abonnement")
  public ModelAndView confirmSubscribe(@RequestParam(value = "key") String key) throws RemoteException;

  @GetMapping(value = "/confirmation-desabonnement")
  public ModelAndView confirmUnsubscribe(@RequestParam(value = "key") String key) throws RemoteException;

  @GetMapping(value = "/email/abonnement")
  public ModelAndView renderEmailSubscription(@RequestParam(value = "key") String key) throws RemoteException;

  @GetMapping(value = "/email/desabonnement")
  public ModelAndView renderEmailUnsubscription(@RequestParam(value = "key") String key) throws RemoteException;

}
