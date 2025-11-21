package fr.gouv.lf.rmi.server.rmi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AddShutdownHook {

  private static final Logger log = LoggerFactory.getLogger(AddShutdownHook.class);

    public void attachShutDownHook( RmiServerWrapper rmiServerWrapper ){
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                log.info("SIGTERM reçu");
                rmiServerWrapper.terminate();
                log.info("Serveur RMI Stoppé");
            }
        });
        log.debug("Shut Down Hook Attached.");
    }
}
