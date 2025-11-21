package fr.gouv.lf.rmi.server.rmi;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.server.RMISocketFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.rmi.server.config.Config;

public class FixedPortRMISocketFactory extends RMISocketFactory {

  private static final Logger log = LoggerFactory.getLogger(FixedPortRMISocketFactory.class);
    private Config config;

    @Override
    public Socket createSocket(String host, int port) throws IOException {
                log.debug("creating socket to host : " + host + " on port " + port);
                return new Socket(host, port);

    }

    @Override
    public ServerSocket createServerSocket(int port) throws IOException {
        if ( port == 0 ) {
            config = Config.getInstance();
            port = config.getRmiServicePort();
            log.debug("creating communication ServerSocket on port : " + String.valueOf(port) );
        }
        log.debug("creating ServerSocket on port " + port);
        return new ServerSocket(port);
    }

}
