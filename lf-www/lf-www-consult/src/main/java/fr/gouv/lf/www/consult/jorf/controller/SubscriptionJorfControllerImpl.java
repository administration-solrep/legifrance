package fr.gouv.lf.www.consult.jorf.controller;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.www.consult.jorf.service.SubscriptionJorfService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;

@Controller
public class SubscriptionJorfControllerImpl extends AbstractController implements SubscriptionJorfController{


  private static Logger logger = LoggerFactory.getLogger(SubscriptionJorfControllerImpl.class);

  @Value("${server.externalUrl:}")
  private String externalURL;

  @Autowired
  private SubscriptionJorfService subscriptionService;

  @Override
  public ModelAndView subscribe(String email, ModelMap model) {
    // reception de l'action 's'abonner' depuis le bloc d'abonnement du sommaire JO
    email = email.toLowerCase();
    logger.debug("requete d'abonnement avec "+email);
    ModelAndView mav = new ModelAndView("displaySubscriptionMailConfirmation");
    mav.addObject("email", email);
    getAboConsultTilteMenu(true, mav);
    try {
      if (isValidEmail(email))
        subscriptionService.subscribe(email);
      else {
        ModelAndView mav2 = new ModelAndView("displaySubUnsubscriptionMailError");
        mav2.addObject("email", email);
        getAboConsultTilteMenu(true, mav2);
        return mav2;
      }
    } catch (RemoteException | RuntimeException e) {
      logger.error("Erreur lors de l'appel RMI", e);
      // TODO forward avec message d'erreur
      return new ModelAndView("forward:/jorf/jo");
    }
    return mav;
  }

  @Override
  public ModelAndView unsubscribe(String email, ModelMap model) {
    // reception de l'action 'se desabonner' depuis le bloc d'abonnement du sommaire JO
    email = email.toLowerCase();
    logger.debug("requete de desabonnement avec "+email);
    ModelAndView mav = new ModelAndView("displayUnsubscriptionMailConfirmation");
    mav.addObject("email", email);
    getAboConsultTilteMenu(false, mav);
    try {
      if (isValidEmail(email))
        subscriptionService.unsubscribe(email);
      else {
        ModelAndView mav2 = new ModelAndView("displaySubUnsubscriptionMailError");
        mav2.addObject("email", email);
        getAboConsultTilteMenu(false, mav2);
        return mav2;
      }
    } catch (RemoteException | RuntimeException  e) {
      logger.error("Erreur lors de l'appel RMI", e);
      // TODO forward avec message d'erreur
      return new ModelAndView("forward:/jorf/jo");
    }
    return mav;
  }

  @Override
  protected String getMyMenu() {
    return Menu.JO.toString();
  }

  @Override
  public ModelAndView confirmSubscribe(String key) throws RemoteException {
    // reception de l'action de confirmation d'abonnement depuis le mail
    logger.info("requete de confirmation d'abonnement avec le hash {}", key);
    boolean success = subscriptionService.confirmSubscribe(key);
    ModelAndView mav = new  ModelAndView("displaySubscriptionConfirmation");
    mav.addObject("success", success);
    getAboConsultTilteMenu(true, mav);
    return mav;
  }

  @Override
  public ModelAndView confirmUnsubscribe(String key) throws RemoteException {
    // reception de l'action de confirmation de desabonnement depuis le mail
    logger.info("requete de confirmation de desabonnement avec le hash {}", key);
    subscriptionService.confirmUnsubscribe(key);
    ModelAndView mav = new ModelAndView("displayUnsubscriptionConfirmation");
    getAboConsultTilteMenu(false, mav);
    return mav;
  }

  @Override
  public ModelAndView renderEmailSubscription(String key) throws RemoteException {
    ModelAndView mav = new ModelAndView("displayEmailSubscription");
    mav.addObject("externalURL",externalURL);
    mav.addObject("key", key);
    return mav;
  }

  @Override
  public ModelAndView renderEmailUnsubscription(String key) throws RemoteException {
    ModelAndView mav = new ModelAndView("displayEmailUnsubscription");
    mav.addObject("externalURL",externalURL);
    mav.addObject("key", key);
    return mav;
  }

  /**
   * Gestion du libelle du menu ariane des abonnements
   * @param isAbo à true si abonnement et false si desabonnement
   * @param mav
   */
  private void getAboConsultTilteMenu(boolean isAbo, ModelAndView mav){
    Map<String, String> mapTitle = new TreeMap<>();
    if(isAbo) {
      mapTitle.put(Menu.ABO_JO.toString(),Menu.ABO_JO.getResourceLabel());
      getMyConsultTitleMenu(mapTitle, mav, Menu.ABO_JO.getResourceLabel());
    } else {
      mapTitle.put(Menu.DEABO_JO.toString(),Menu.DEABO_JO.getResourceLabel());
      getMyConsultTitleMenu(mapTitle, mav, Menu.DEABO_JO.getResourceLabel());
    }
    getMyMetaDescription(mapTitle, mav);
  }

  /**
   * Gestion de la validation de l'email
   * @param email
   * @return boolean
   */
  private boolean isValidEmail(String email){
    if (StringUtils.isEmpty(email)) {
      return false;
    }else {
      try {
        String regex ="^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
      }
      catch(Exception e) {
        logger.debug("Impossible de vérifier la conformité de cet email "+email, e);
      }
    }

    return false;
  }

}
