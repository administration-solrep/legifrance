/**
 *
 */
package fr.gouv.lf.www.consult.jorf.service;

import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.hash.Hashing;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.www.consult.jorf.repository.SubscriptionJorfRepository;

@Service
public class SubscriptionJorfServiceImpl implements SubscriptionJorfService {

  private static Logger logger = LoggerFactory.getLogger(SubscriptionJorfServiceImpl.class);

  @Autowired
  private SubscriptionJorfRepository subscriptionRepo;

  @Override
  public void subscribe(String email) throws RemoteException {
    EmailUserResults users = subscriptionRepo.findByHashOrEmail(email);
    if(users.getUsers().isEmpty()) {
      subscriptionRepo.save(new EmailUser(generateHash(email), email));
    }else{
      logger.warn("Tentative d'abonnement pour l'email " + email + " qui existe déjà");
      // si un mail a déjà été envoyé, on ignore et on renvoie un mail en repassant le flag à non envoyé
      EmailUser existingUser = users.getUsers().get(0);
      existingUser.setEmail(email); // l'API ne retourne pas les mails des users, il faut le remettre ici
      existingUser.setEmailEnvoye(false);
      subscriptionRepo.update(existingUser);
    }
  }

  @Override
  public void unsubscribe(String email) throws RemoteException {
    EmailUserResults users = subscriptionRepo.findByHashOrEmail(email);
    for(EmailUser user : users.getUsers()){
      user.setStatut(EmailUser.DESABONNEMENT);
      user.setEmailEnvoye(false);
      user.setEmail(email);
      subscriptionRepo.update(user);
    }
    if(users.getUsers().isEmpty()) {
      logger.warn("Tentative de desabonnement avec "+email+" mais cet email n'a pas été trouvé.");
      // appel RMI en plus pour temps de réponse neutre
      subscriptionRepo.testConnection();
    }
  }

  @Override
  public boolean confirmSubscribe(String hash) throws RemoteException {
    // recupération de l'entrée avec le hash donné
    List<EmailUser> users = subscriptionRepo.findByHashOrEmail(hash).getUsers();
    // itération sur les résultats mais il ne doit théoriquement en avoir qu'un seul
    for(EmailUser user : users) {
      if(!user.isEmailEnvoye()) {
        // rejet de la confirmation si le mail n'a pas été envoyé
        logger.error("Tentative de confirmation d'abonnement avec key="+hash+" alors que l'email n'a pas été envoyé");
      }else{
        // si tout est ok, passage au statut actif pour recevoir les mails quotidiens
        logger.debug("Passage de l'entrée "+hash+" au statut actif");
        user.setStatut(EmailUser.ACTIF);
        subscriptionRepo.update(user);
      }
    }
    if(users.isEmpty()) {
      logger.error("Tentative de confirmation d'abonnement avec key="+hash+" mais ce hash n'a pas été trouvé.");
      return false;
    }
    return true;
  }

  @Override
  public void confirmUnsubscribe(String hash) throws RemoteException {
    // recupération de l'entrée avec le hash donné
    List<EmailUser> users = subscriptionRepo.findByHashOrEmail(hash).getUsers();
    // itération sur les résultats mais il ne doit théoriquement en avoir qu'un seul
    for(EmailUser user : users) {
      if(!user.isEmailEnvoye()) {
        // rejet de la confirmation si le mail n'a pas été envoyé
        logger.error("Tentative de confirmation de desabonnement avec key="+hash+" alors que l'email n'a pas été envoyé");
      }else{
        // si tout est ok, suppression de l'entrée
        logger.debug("Suppression de l'entrée "+hash);
        subscriptionRepo.delete(hash);
      }
    }
    if(users.isEmpty()) {
      logger.error("Tentative de confirmation d'abonnement avec key="+hash+" mais ce hash n'a pas été trouvé.");
    }
  }

  /**
   * Créé la clé primaire en BDD de l'entrée
   * @param string, un paramètre à hasher
   * @return le hash
   */
  private String generateHash(String string) {
    return Hashing.sha256()
          .hashString(string, StandardCharsets.UTF_8)
          .toString();
  }
}
