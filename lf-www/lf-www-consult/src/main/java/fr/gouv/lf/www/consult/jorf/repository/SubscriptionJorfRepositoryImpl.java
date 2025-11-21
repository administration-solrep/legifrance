package fr.gouv.lf.www.consult.jorf.repository;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.rmi.api.EmailUserStatistics;
import fr.gouv.lf.rmi.api.IRemoteEmailUser;

/**
 * @Repository
 * service de proxy des methodes RMI exposées par le serveur RMI concernant l'abonnement au JO
 * effectuant des opérations sur la base Postgres
 */
@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class SubscriptionJorfRepositoryImpl implements SubscriptionJorfRepository {

  protected IRemoteEmailUser remoteService;

  protected IRemoteEmailUser remoteServiceBackup;

  /**
   * Adresse du serveur RMI
   */
  @Value("${server.rmi.host}")
  private String rmiServer;

  /**
   * Adresse du serveur RMI de secours (passif en fonctionnement normal)
   */
  @Value("${server.rmi.host.backup:@null}")
  private String rmiServerBackup;

  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

  private static Logger logger = LoggerFactory.getLogger(SubscriptionJorfRepositoryImpl.class);

  final static String RMI_LOOKUP_NAME = "EmailUserClientLegifrance";

  @PostConstruct
  protected void createRemoteService() throws RemoteException, NotBoundException {
    logger.info("Début de l'initialisation du service RMI");

    // verification toutes les minutes que le service répond
    // si ce n'est pas le cas, on le réinitialise pour repasser par son initialisation
    scheduler.scheduleAtFixedRate( () -> {
      synchronized (this) {
        if(remoteService!=null) {
          try {
            remoteService.testConnection();
          } catch (RemoteException | RuntimeException e) {
            logger.error("Erreur lors de la vérification de connection sur le serveur RMI 'Actif'. Réinitialisation du service distant.",e);
            remoteService = null;
          }
        }else {
          initializeRMIservice();
        }
      }
    }, 1L, 35L, TimeUnit.SECONDS);
    scheduler.scheduleAtFixedRate( () -> {
      synchronized (this) {
        if(remoteServiceBackup!=null) {
          try {
            remoteServiceBackup.testConnection();
          } catch (RemoteException | RuntimeException e) {
            logger.error("Erreur lors de la vérification de connection sur le serveur RMI 'Passif'. Réinitialisation du service distant.",e);
            remoteServiceBackup = null;
          }
        }else {
          initializeRMIbackupService();
        }
      }
    }, 3L, 36L, TimeUnit.SECONDS);
  }

  @Override
  public int save(EmailUser e) throws RemoteException {
    return callOnServer(s -> s.save(e));
  }

  @Override
  public int update(EmailUser e) throws RemoteException {
    return callOnServer(s -> s.update(e));
  }

  @Override
  public ArrayList<String> updateSommaireEnvoye(ArrayList<String> e, int numero) throws RemoteException {
    return callOnServer(s -> s.updateSommaireEnvoye(e, numero));
  }

  @Override
  public int delete(String hash) throws RemoteException {
    return callOnServer(s -> s.delete(hash));
  }

  @Override
  public void deleteAll() throws RemoteException {
    runOnServer(IRemoteEmailUser::deleteAll);
  }

  @Override
  public String testConnection() throws RemoteException {
    return callOnServer(IRemoteEmailUser::testConnection);
  }

  @Override
  public ArrayList<EmailUser> findAll() throws RemoteException {
    return callOnServer(IRemoteEmailUser::findAll);
  }

  @Override
  public EmailUserResults findByHashOrEmail(String criteria) throws RemoteException {
    return callOnServer(s -> s.findByHashOrEmail(criteria));
  }

  @Override
  public ArrayList<EmailUser> findNotSentByStatut(String criteria, int debut, int fin) throws RemoteException {
    return callOnServer(s -> s.findNotSentByStatut(criteria, debut, fin));
  }

  @Override
  public ArrayList<EmailUser> findAbonneSommaire(int criteria, int debut, int fin) throws RemoteException {
    return callOnServer(s -> s.findAbonneSommaire(criteria, debut, fin));
  }

  @Override
  public ArrayList<EmailUser> listeAbonnementNonConfirme(Date criteria) throws RemoteException {
    return callOnServer(s -> s.listeAbonnementNonConfirme(criteria));
  }

  @Override
  public ArrayList<EmailUser> listeNouveauxReabonnement(Date criteria) throws RemoteException {
    return callOnServer(s -> s.listeNouveauxReabonnement(criteria));
  }

  @Override
  public ArrayList<EmailUser> updateReabonnement(Date criteria) throws RemoteException {
    return callOnServer(s -> s.updateReabonnement(criteria));
  }

  @Override
  public ArrayList<EmailUser> listeUtilisateurDesabonne() throws RemoteException {
    return callOnServer(IRemoteEmailUser::listeUtilisateurDesabonne);
  }

  @Override
  public EmailUserStatistics recupererStatistiquesUtilisateurs() throws RemoteException {
    return callOnServer(IRemoteEmailUser::recupererStatistiquesUtilisateurs);
  }

  private synchronized void initializeRMIservice() {
    try {
      // instantiation du service des appels RMI
      Registry registry = LocateRegistry.getRegistry(rmiServer);
      remoteService = (IRemoteEmailUser) registry.lookup(RMI_LOOKUP_NAME);
      // verification de fonctionnement d'un appel RMI
      remoteService.testConnection();
      logger.info("Fonctionnement du service RMI OK");
    }catch(RemoteException | NotBoundException e) {
      logger.error("Erreur lors de l'initialisation de la connection RMI. L'abonnement au JO peut ne pas fonctionner", e);
      remoteService = null;
    }
  }

  private synchronized void initializeRMIbackupService() {
    if(rmiServerBackup==null || StringUtils.isEmpty(rmiServerBackup) || rmiServerBackup.equals("nobackup")) {
      return;
    }
    try {
      // instantiation du service des appels RMI
      Registry registry = LocateRegistry.getRegistry(rmiServerBackup);
      remoteServiceBackup = (IRemoteEmailUser) registry.lookup(RMI_LOOKUP_NAME);
      // verification de fonctionnement d'un appel RMI
      remoteServiceBackup.testConnection();
      logger.info("Fonctionnement du service RMI backup OK");
    }catch(RemoteException | NotBoundException e) {
      logger.error("Erreur lors de l'initialisation de la connection RMI au serveur backup. L'abonnement au JO peut ne pas fonctionner", e);
      remoteServiceBackup = null;
    }
  }

  private IRemoteEmailUser getRemoteServiceIfInitialized(boolean backupServer) {
    // si l'initialisation a échoué précédemment, on rééssaie
    if(remoteService == null && !backupServer) {
      initializeRMIservice();
    }
    if(remoteServiceBackup == null && backupServer) {
      initializeRMIbackupService();
    }
    return backupServer ? remoteServiceBackup : remoteService;
  }

  private <T> T callOnServer(RemoteCallable<T> remoteCallable) throws RemoteException {
    // on créé la liste des serveur sur lequel essayer la commande par ordre de priorité
    List<Supplier<IRemoteEmailUser>> services = Arrays.asList(() -> getRemoteServiceIfInitialized(false), () -> getRemoteServiceIfInitialized(true));
    for(Supplier<IRemoteEmailUser> service : services) {
      try {
        return remoteCallable.call(service.get());
      }catch(RemoteException e) {
        logger.error("Echec de l'appel RMI",e);
      }catch(NullPointerException e) {
        logger.error("Serveur RMI non initialisé");
      }
    }
    throw new RemoteException("Echec de l'appel RMI sur tous les serveurs");
  }

  private void runOnServer(RemoteRunable remoteRunable) throws RemoteException {
    List<IRemoteEmailUser> services = Arrays.asList(getRemoteServiceIfInitialized(false), getRemoteServiceIfInitialized(true));
    for(IRemoteEmailUser service : services) {
      try {
        remoteRunable.run(service);
      }catch(RemoteException e) {
        logger.error("Echec de l'appel RMI",e);
      }
    }
    throw new RemoteException("Echec de l'appel RMI sur tous les serveurs");
  }

  private @FunctionalInterface interface RemoteCallable<T>{
    T call(IRemoteEmailUser service) throws RemoteException;
  }

  private @FunctionalInterface interface RemoteRunable{
    void run(IRemoteEmailUser service) throws RemoteException;
  }

}
