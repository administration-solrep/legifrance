package fr.gouv.lf.rmi.server.rmi;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.util.logging.Level;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.bridge.SLF4JBridgeHandler;

import fr.gouv.lf.rmi.server.config.Config;


public class EmailUserServer {

    private static final Logger log = LoggerFactory.getLogger(EmailUserServer.class);

    private static final long THREAD_SLEEP = 5000;
    private static final String STOP_FILE_PATH = "stop.stop";

    public static void main(String[] args) {

      // initialisation du bridge JUL -> SLF4J
      SLF4JBridgeHandler.removeHandlersForRootLogger();
      SLF4JBridgeHandler.install();
      java.util.logging.Logger.getLogger("").setLevel(Level.INFO);

      // recupération des properties
      String configFilePath = System.getProperty("config.file.path");
      if(configFilePath==null && args.length > 0) {
        configFilePath = args[0];
      }
      if(configFilePath == null) {
        try {
        Path path = Paths.get(EmailUserServer.class.getProtectionDomain().getCodeSource().getLocation().toURI())
            .getParent().resolve("config.properties");
        if(path.toFile().exists()) {
          configFilePath = path.toString();
        }else {
          log.error("Pas de fichier "+path.toString());
        }
      } catch (URISyntaxException | RuntimeException e) {
        log.error("Impossible de trouver l'emplacement de l'executable.",e.getMessage());
      }
      }
      if(configFilePath == null) {
            log.error("Impossible de trouver le chemin du fichier de configuration");
            log.error("Usage : java -Dconfig.file.path=<fichier config> -Dlogback.configurationFile=<fichier config log> -jar <fichier jar>");
            System.exit(1);
      }
      log.info("Utilisation du fichier de configuration " + configFilePath);

        // Chargement du paramètrage
        Config.init(configFilePath);

        RmiServerWrapper rmiServerWrapper = new RmiServerWrapper();
        try {
            rmiServerWrapper.start();
        } catch(RemoteException re) {
            log.error(re.getMessage());
            log.error("Impossible de démarrer le serveur RMI. Arrêt du programme.");
            System.exit(1);
        }

        Path currentRelativePath = Paths.get("");
        String currentPath = currentRelativePath.toAbsolutePath().toString();
        log.info("Le serveur RMI est démarré.");
        log.info("Pour l'arrêter, vous pouvez créer le fichier " + currentPath + File.separator + STOP_FILE_PATH);

        // Mise en place du Hook pour attraper les SIGTERM proprement
        AddShutdownHook hook = new AddShutdownHook();
        hook.attachShutDownHook(rmiServerWrapper);
        log.info("Le serveur est pret à recevoir les SIGTERM");

        while (!new File(STOP_FILE_PATH).exists()) {
            try {
                rmiServerWrapper.inspect();
                Thread.sleep(THREAD_SLEEP);
            } catch (InterruptedException | RemoteException e) {
                log.error(e.getMessage());
                log.error("Impossible de vérifier le bon fonctionnement du serveur RMI.");
            }
        }

        log.info("Le fichier " + STOP_FILE_PATH + " est présent. Arrêt du serveur RMI.");
        try {
            Files.delete(Paths.get(STOP_FILE_PATH));
        } catch (IOException e) {
            log.error("Impossible de supprimer le fichier " + STOP_FILE_PATH);
            log.error("Il est nécessaire de le supprimer manuellement.");
        }
        rmiServerWrapper.terminate();
    }

}
