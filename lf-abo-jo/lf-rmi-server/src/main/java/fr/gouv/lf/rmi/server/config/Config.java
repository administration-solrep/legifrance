package fr.gouv.lf.rmi.server.config;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    // l'instance statique du singleton
    private static Config instance = null;

    private static boolean errConfig = false;

    // Configuration de l'accés à la base de donnée
    private static String dbPort = "";
    private static String dbHost = "";
    private static String dbName = "";
    private static String dbUser = "";
    private static String dbPassword = "";

    // Configuration RMI
    private static int rmiPort = 0;
    private static int rmiServicePort = 0;
    private static String rmiServerAddress;
    private static String rmiClientMail = "";
    private static String rmiClientLegifrance = "";

    private static int maxSqlSize = 0;

    protected Config(String propFile) {
        try {

            Properties prop = new Properties();
            InputStream input = new FileInputStream(propFile);
            prop.load(input);

            // Configuration de l'accés à la base de donnée
            dbPort = prop.getProperty(ConfigConstantes.DB_PORT);
            dbHost = prop.getProperty(ConfigConstantes.DB_HOST);
            dbName = prop.getProperty(ConfigConstantes.DB_NAME);
            dbUser = prop.getProperty(ConfigConstantes.DB_USER);
            dbPassword = prop.getProperty(ConfigConstantes.DB_PASSWORD);

            // Configuration RMI
            rmiPort = Integer.valueOf(prop.getProperty(ConfigConstantes.RMI_PORT));
            rmiServicePort = Integer.valueOf(prop.getProperty(ConfigConstantes.RMI_SERVICE_PORT));
            rmiServerAddress = prop.getProperty(ConfigConstantes.RMI_SERVER_ADDRESS);
            rmiClientMail = prop.getProperty(ConfigConstantes.RMI_CLIENT_MAIL);
            rmiClientLegifrance = prop.getProperty(ConfigConstantes.RMI_CLIENT_LEGIRANCE);

            maxSqlSize = Integer.valueOf(prop.getProperty(ConfigConstantes.MAX_SQL_SIZE));

        } catch ( Exception e ) {
            errConfig = true;
        }
    }

    /**
    * Cette méthode initialise l'instance unique
    *
    * @param String
    *            propFile = nom du fichier de paramètres de l'instance
    */
    public static Config init(String propFile) {
        // lors du premier appel, on initialise l'instance
        if (null == instance) {
            instance = new Config(propFile);
        }

        return instance;
    }

    /**
    * Cette méthode permet de récuperer l'instance unique de la classe (il faut appeler la méthode init en premier pour initialiser l'instance)
    *
    * @return Config = l'instance de la classe
    * @throws NullPointerException
    *             levée si l'instance n'a pas été intialisée préalablement
    */
    public static Config getInstance() {
        if (null == instance) {
            // si l'instance est nulle (donc non initialisée, on lève une exception
            throw new NullPointerException("Instance non initialisée");
        }
        if (!instance.isOk()) {
            throw new NullPointerException("Instance non correctement configurée");
        }
        return instance;
    }

    /**
    * Cette méthode retourne vrai si tous les paramètres ont été chargés correctements (on teste s'ils sont non vides et non nuls)
    *
    * @return boolean = True si tous les paramètres sont chargés correctements, False sinon
    */
    public final boolean isOk() {
        if (errConfig) {
            // s'il y a eu des erreurs lors du chargement, on retourne faux
            return !errConfig;
        } else {
            return true;
        }
    }


    public String getDbPort() {
        return dbPort;
    }


    public String getDbHost() {
        return dbHost;
    }


    public String getDbName() {
        return dbName;
    }


    public String getDbUser() {
        return dbUser;
    }


    public String getDbPassword() {
        return dbPassword;
    }

    public int getRmiPort() {
        return rmiPort;
    }

    public int getRmiServicePort() {
        return rmiServicePort;
    }

    public void setRmiServicePort(int rmiServicePort) {
        Config.rmiServicePort = rmiServicePort;
    }

    public String getRmiServerAddress() {
        return rmiServerAddress;
    }

    public String getRmiClientMail() {
        return rmiClientMail;
    }

    public String getRmiClientLegifrance() {
        return rmiClientLegifrance;
    }

    public int getMaxSqlSize() {
        return maxSqlSize;
    }
}
