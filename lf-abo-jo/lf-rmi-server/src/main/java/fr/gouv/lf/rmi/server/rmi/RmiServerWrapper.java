package fr.gouv.lf.rmi.server.rmi;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMISocketFactory;
import java.rmi.server.UnicastRemoteObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.rmi.server.config.Config;


public class RmiServerWrapper {

  private static final Logger log = LoggerFactory.getLogger(RmiServerWrapper.class);

    private Config config;

    private Registry registry;
    private TRmiServer rmiServerMail;
    private TRmiServer rmiServerLegifrance;

    /**
    * Lance le serveur et les 2 services rmi.
    * @throws RemoteException si problème au démarrage.
    */
    public void start() throws RemoteException {
        config = Config.getInstance();
        // Create and get reference to rmi registry
        try {
            RMISocketFactory.setSocketFactory(new FixedPortRMISocketFactory());
        } catch (IOException e) {
            log.error("Impossible de surchager la RMISocketFactory", e.getMessage());
        }
        registry = LocateRegistry.createRegistry(config.getRmiPort());

        startServerMail();
        startServerLegifrance();
    }

    /**
    * Lance le service pour le client mail.
    * @throws RemoteException si problème au démarrage.
    */
    public void startServerMail() throws RemoteException {
        rmiServerMail = new TRmiServer(config.getRmiClientMail(), new EmailUserObjectClientMail());
        log.info("Démarrage du service pour le client mail");
        rmiServerMail.start();
    }

    /**
    * Lance le service pour le client Légifrance.
    * @throws RemoteException si problème au démarrage.
    */
    public void startServerLegifrance() throws RemoteException {
        rmiServerLegifrance = new TRmiServer(config.getRmiClientLegifrance(), new EmailUserObjectClientLegifrance());
        log.info("Démarrage du service pour le client Legifrance");
        rmiServerLegifrance.start();
    }

    /**
    * Vérifie que les 2 services rmi sont bien opérationnels.
    * Si ce n'est pas le cas, on redémarre le service qui est tombé.
    * @throws RemoteException
    */
    public void inspect() throws RemoteException {
        if (rmiServerMail == null || !rmiServerMail.isRunning()) {
            log.warn("Le service pour le client mail s'est arrêté, tentative de redémarrage");
            startServerMail();
        }
        if (rmiServerLegifrance == null || !rmiServerLegifrance.isRunning()) {
            log.warn("Le service pour le client Legifrance s'est arrêté, tentative de redémarrage");
            startServerLegifrance();
        }

    }

    /**
    * Arrête les 2 services rmi
    */
    public void terminate() {
        rmiServerMail.terminate();
        rmiServerLegifrance.terminate();
    }

    private class TRmiServer extends Thread {

        private String rmiName;
        private EmailUserAbstractObject emailUserObject;

        public TRmiServer(String rmiName, EmailUserAbstractObject emailUserObject) {
            this.rmiName = rmiName;
            this.emailUserObject = emailUserObject;
        }

        /**
        * Crée le service rmi associé au thread
        */
        @Override
        public void run() {
            try {
                log.debug("Création du serveur rmi " + rmiName);
                registry.rebind(rmiName, emailUserObject);
            } catch (RemoteException e) {
                log.error(e.getMessage());
            }
        }

        /**
        * Vérifie si le service rmi est toujours fonctionnel.
        * On regarde simplement si on arrive à s'y connecter.
        *
        * @return {@code true} si on arrive à se connecter au service rmi, {@code false} sinon.
        */
        public boolean isRunning() {
            try {
                Registry registry = LocateRegistry.getRegistry(config.getRmiServerAddress());
                registry.lookup(rmiName);
            } catch (RemoteException | NotBoundException e) {
                log.debug(rmiName + " is not running");
                return false;
            }
            return true;
        }

        /**
        * Arrêt du thread, donc du service rmi.
        */
        public void terminate() {
            try {
                log.debug("Arrêt du service rmi " + rmiName);
                UnicastRemoteObject.unexportObject(this.emailUserObject, true);
                registry.unbind(rmiName);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }
}
