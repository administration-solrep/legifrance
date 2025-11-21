package fr.gouv.lf.rmi.server.db;
import java.sql.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.rmi.server.config.Config;

/**
 * DBManager: Singleton pattern
 *
 */
public final class DBManager {

    private static DBManager _instance = null;
    private Connection _con = null;
    private static final Logger log = LoggerFactory.getLogger(DBManager.class);

    public DBManager() {
        //Connect to Ms Access
        _con = getPostGreSQLConnection();
    }

    //Thread safe instatiate method
    public static synchronized DBManager getInstance() {
        if (_instance == null) {
            _instance = new DBManager();
        }
        return _instance;
    }

    public Connection getConnection() {
        return _con;
    }

    /**
    * Connection to PostGreSQL
    */
    private static Connection getPostGreSQLConnection() {
        Connection con = null;
        Config config = Config.getInstance();
        try {
            Class.forName("org.postgresql.Driver");
            String URL = "jdbc:postgresql://" + config.getDbHost() + ":" + config.getDbPort() + "/" + config.getDbName();

            con = DriverManager.getConnection(URL, config.getDbUser(), config.getDbPassword());

        } catch (Exception se) {
          log.error("Erreur lors de la connexion à la base : ", se.getMessage());
        }

        return con;
    }
}
