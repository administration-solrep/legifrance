package fr.gouv.lf.rmi.server.db;

import java.sql.*;
import java.sql.Date;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.rmi.api.EmailUserStatistics;


public class EmailUserRepository {

  private static final Logger log = LoggerFactory.getLogger(EmailUserRepository.class);

    public final static String DEBUG = "DEBUG";
    public final static String ERROR = "ERROR";
    public final static String INFO = "INFO";


    public static void logMessage( String message, String level ) {
        switch ( level ) {
        case INFO :
            log.info(message);
            break;
        case DEBUG :
            log.debug(message);
            break;
        case ERROR :
            log.error(message);
            break;
        default:
            log.debug(message);
        }
    }


    public static int save(EmailUser p) {
        log.debug("Creation d'un nouvel abonné");
        int iRet = -1;
        try {
          Connection con = DBManager.getInstance().getConnection();
          String SQL = "INSERT INTO EmailUser(Hash, Email, Statut, Inscription, EmailEnvoye, Relance, DernierNumero) Values(?,?,?,?,?,?,?)";
          PreparedStatement pstmt = con.prepareStatement(SQL);
          pstmt.setString(1, p.getHash());
          pstmt.setString(2, p.getEmail());
          pstmt.setString(3, p.getStatut());
          pstmt.setDate(4, p.getInscription());
          pstmt.setBoolean(5, p.isEmailEnvoye());
          pstmt.setInt(6, p.getRelance());
          pstmt.setInt(7, p.getDernierNumero());

          iRet = pstmt.executeUpdate();

          log.debug("Nouvel abonné créé");

          pstmt.close();
        } catch (SQLException se) {
          log.error("Impossible d'effectuer cette opération : ", se.getMessage());
        }

        return iRet;
      }

      public static int update(EmailUser p) {
        log.debug("Modification d'un abonné");
        int iRet = -1;
        try {
          Connection con = DBManager.getInstance().getConnection();
          String SQL = "UPDATE EmailUser SET Statut=?, Inscription=?, EmailEnvoye=?, Relance=?, DernierNumero=?  WHERE Hash=?";
          PreparedStatement pstmt = con.prepareStatement(SQL);
          pstmt.setString(1, p.getStatut());
          pstmt.setDate(2, p.getInscription());
          pstmt.setBoolean(3, p.isEmailEnvoye());
          pstmt.setInt(4, p.getRelance());
          pstmt.setInt(5, p.getDernierNumero());
          pstmt.setString(6, p.getHash());
          iRet = pstmt.executeUpdate();
          log.debug("Abonné modifié");
          pstmt.close();
        } catch (SQLException se) {
          log.error("Impossible d'effectuer cette opération : ", se.getMessage());
        }

        return iRet;
      }

      /**
      * Met à jour le numéro de JO envoyé pour une liste d'abonnés
      * @param list Liste des hash
      * @param numero Numéro à mettre à jour
      * @return null si problème lors de la requête, une liste contenant les hash en erreur, une liste vide sinon
      */
      public static ArrayList<String> updateSommaireEnvoye(ArrayList<String> list, int numero) {
          log.debug("Modification d'une liste d'abonnés");

          int iRet = -1;
          ArrayList<String> hashEnErreurs = new ArrayList<String>();

          String SQL = "UPDATE EmailUser SET DernierNumero=?  WHERE Hash=?";
          try {
              Connection con = DBManager.getInstance().getConnection();
              PreparedStatement pstmt;
              for (String arg : list){
                  iRet = -1;
                  pstmt = con.prepareStatement(SQL);
                  pstmt.setInt(1, numero);
                  pstmt.setString(2, arg);
                  iRet = pstmt.executeUpdate();

                  /* L'abonne n'existe pas en bdd */
                  if (iRet == 0){
                      logMessage("4#;##;#" + arg, ERROR);
                      hashEnErreurs.add(arg);
                  }
              }
          } catch (SQLException e) {
              log.error("1 : probleme de connexion avec la base de donnees", e.getMessage());
              hashEnErreurs = null;
          }

          log.debug("Abonnés modifiés");
          return hashEnErreurs;
      }

      public static int delete(String hash) {
        log.debug("Suppression d'un abonné");
        int iRet = -1;
        try {
          Connection con = DBManager.getInstance().getConnection();
          String SQL = "DELETE FROM EmailUser WHERE Hash=?";
          PreparedStatement pstmt = con.prepareStatement(SQL);
          pstmt.setString(1, hash);

          iRet = pstmt.executeUpdate();

          log.debug("Abonné supprimé");

          pstmt.close();
        } catch (SQLException se) {
          log.error("Impossible d'effectuer cette opération : ", se.getMessage());
        }
        return iRet;
      }

      public static void deleteAll() {
        log.debug("Suppression de tous les abonnés");
        Connection con = DBManager.getInstance().getConnection();
        try {
          con.setAutoCommit(false);
          String SQL = "DELETE FROM EmailUser";
          PreparedStatement pstmt = con.prepareStatement(SQL);

          pstmt.executeUpdate();
          con.commit();

          log.debug("Tous les abonnés supprimés");
        } catch (SQLException se) {
          try {
            con.rollback();
          } catch (SQLException ise) {
          }
        } finally {
          try {
            con.setAutoCommit(true);
          } catch (SQLException fse) {
          }
        }
      }

      public static ArrayList<EmailUser> findAll() {
        log.debug("Sélection de tous les abonnés");
        ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

        try {
          String QRY = "SELECT * FROM EmailUser ORDER BY Hash";
          Connection con = DBManager.getInstance().getConnection();
          Statement stmt = con.createStatement();
          ResultSet rs = stmt.executeQuery(QRY);

          while (rs.next()) {
            EmailUser p = new EmailUser();
            p.setHash(rs.getString("Hash"));
            p.setEmail(rs.getString("Email"));
            p.setStatut(rs.getString("Statut"));
            p.setInscription(rs.getDate("Inscription"));
            p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
            p.setRelance(rs.getInt("Relance"));
            p.setDernierNumero(rs.getInt("DernierNumero"));
            arr.add(p);
          }

          log.debug(arr.size() + " abonnés trouvés");

          stmt.close();
        } catch (SQLException se) {
          log.error("Impossible d'effectuer cette opération : ", se.getMessage());
        }
        return arr;
      }

      public static EmailUserResults findByHashOrEmail(String hash) {
        log.debug("Recherche d'abonnés par hash ou email");
        EmailUserResults results = new EmailUserResults();

        try {
          String QRY = "SELECT * FROM EmailUser WHERE Hash=? OR LOWER(Email)=? ORDER BY Hash";
          Connection con = DBManager.getInstance().getConnection();
          PreparedStatement pstmt = con.prepareStatement(QRY);
          pstmt.setString(1, hash);
          pstmt.setString(2, hash);
          ResultSet rs = pstmt.executeQuery();

          while (rs.next()) {
              EmailUser p = new EmailUser();
              p.setHash(rs.getString("Hash"));
              p.setEmail(rs.getString("Email"));
              p.setStatut(rs.getString("Statut"));
              p.setInscription(rs.getDate("Inscription"));
              p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
              p.setRelance(rs.getInt("Relance"));
              p.setDernierNumero(rs.getInt("DernierNumero"));
              results.addUser(p);
          }
          log.debug(results.getUsers().size() + " abonnés trouvés");

          pstmt.close();
        } catch (SQLException se) {
          log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          if (hash.contains("@")){ // Email
              logMessage("1#;#" + hash + "#;#", ERROR);
          } else { // Hash
              logMessage("1#;##;#" + hash, ERROR);
          }
          results.setCodeSortie("5");
          results.setLibelleSortie("5 : Erreur générique");
        }
        if (results.getUsers().isEmpty()) {
            System.err.println("Utilisateur " + hash + " inconnu");
            if (hash.contains("@")){ // Email
                logMessage("4#;#" + hash + "#;#", ERROR);
                results.addMailEnErreur(hash);
            } else { // Hash
                logMessage("4#;##;#" + hash, ERROR);
                results.addHashEnErreur(hash);
            }
            results.setCodeSortie("5");
            results.setLibelleSortie("5 : Erreur générique");
        }
        return results;
      }

      public static ArrayList<EmailUser> findByHashOrEmailLegifrance(String criteria) {
          log.debug("Recherche d'abonnés par hash ou email pour Legifrance");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
            String QRY = "SELECT * FROM EmailUser WHERE Hash=? OR LOWER(Email)=? ORDER BY Hash";
            Connection con = DBManager.getInstance().getConnection();
            PreparedStatement pstmt = con.prepareStatement(QRY);
            pstmt.setString(1, criteria);
            pstmt.setString(2, criteria);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmailUser p = new EmailUser();
                p.setHash(rs.getString("Hash"));
                p.setStatut(rs.getString("Statut"));
                p.setInscription(rs.getDate("Inscription"));
                p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                p.setRelance(rs.getInt("Relance"));
                p.setDernierNumero(rs.getInt("DernierNumero"));
                arr.add(p);
            }

            log.debug(arr.size() + " abonnés trouvés");

            pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
      }

      public static ArrayList<EmailUser> findNotSentByStatut( String statut, int debut, int fin ) {
          log.debug("Recherche d'abonnés par statut");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
            String QRY = "SELECT * FROM EmailUser WHERE Statut=? AND EmailEnvoye=? ORDER BY Hash ";

            if ( debut < fin ) {
                QRY = QRY + " LIMIT " + String.valueOf(fin - debut) + " OFFSET " + String.valueOf(debut);
            }

            Connection con = DBManager.getInstance().getConnection();
            PreparedStatement pstmt = con.prepareStatement(QRY);
            pstmt.setString(1, statut);
            pstmt.setBoolean(2, false);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmailUser p = new EmailUser();
                p.setHash(rs.getString("Hash"));
                p.setEmail(rs.getString("Email"));
                p.setStatut(rs.getString("Statut"));
                p.setInscription(rs.getDate("Inscription"));
                p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                p.setRelance(rs.getInt("Relance"));
                p.setDernierNumero(rs.getInt("DernierNumero"));
                arr.add(p);
            }

            log.debug(arr.size() + " abonnés trouvés");

            pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
        }

      public static ArrayList<EmailUser> findAbonneSommaire(int numeroSommaire, int debut, int fin) {
          log.debug("Recherche d'abonnés pour un sommaire");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
            String QRY;
            if (numeroSommaire == 0){
                QRY = "SELECT * FROM EmailUser WHERE Statut in (?,?,?) ORDER BY Hash ";
            } else {
                QRY = "SELECT * FROM EmailUser WHERE Statut in (?,?,?) AND DernierNumero<? ORDER BY Hash ";
            }
            if ( debut < fin ) {
                QRY = QRY + " LIMIT " + String.valueOf(fin - debut) + " OFFSET " + String.valueOf(debut);
            }

            Connection con = DBManager.getInstance().getConnection();
            PreparedStatement pstmt = con.prepareStatement(QRY);
            pstmt.setString(1, EmailUser.ACTIF);
            pstmt.setString(2, EmailUser.REABONNEMENT);
            pstmt.setString(3, EmailUser.DESABONNEMENT);
            if (numeroSommaire != 0){
                pstmt.setInt(4, numeroSommaire);
            }
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmailUser p = new EmailUser();
                p.setHash(rs.getString("Hash"));
                p.setEmail(rs.getString("Email"));
                p.setStatut(rs.getString("Statut"));
                p.setInscription(rs.getDate("Inscription"));
                p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                p.setRelance(rs.getInt("Relance"));
                p.setDernierNumero(rs.getInt("DernierNumero"));
                arr.add(p);
            }

            log.debug(arr.size() + " abonnés trouvés");

            pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
        }


      public static ArrayList<EmailUser> listeAbonnementNonConfirme( Date limite ) {
          log.debug("Sélection des abonnés non confirmé");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
            String QRY = "SELECT * FROM EmailUser WHERE Statut=? AND Inscription < ? AND EmailEnvoye=? ORDER BY Hash";
            Connection con = DBManager.getInstance().getConnection();
            PreparedStatement pstmt = con.prepareStatement(QRY);
            pstmt.setString(1, EmailUser.ABONNEMENT);
            pstmt.setDate(2, limite);
            pstmt.setBoolean(3, true);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmailUser p = new EmailUser();
                p.setHash(rs.getString("Hash"));
                p.setEmail(rs.getString("Email"));
                p.setStatut(rs.getString("Statut"));
                p.setInscription(rs.getDate("Inscription"));
                p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                p.setRelance(rs.getInt("Relance"));
                p.setDernierNumero(rs.getInt("DernierNumero"));
                arr.add(p);
            }

            log.debug(arr.size() + " abonnés trouvés");

            pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
        }

      public static ArrayList<EmailUser>  listeNouveauxReabonnement( Date limite ) {
          log.debug("Sélection des nouveaux réabonnements");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
              String QRY = "SELECT * FROM EmailUser WHERE Statut=? AND Inscription <= ? ORDER BY Hash";
              Connection con = DBManager.getInstance().getConnection();
              PreparedStatement pstmt = con.prepareStatement(QRY);
              pstmt.setString(1, EmailUser.ACTIF);
              pstmt.setDate(2, limite);
              ResultSet rs = pstmt.executeQuery();

              while (rs.next()) {
                  EmailUser p = new EmailUser();
                  p.setHash(rs.getString("Hash"));
                  p.setEmail(rs.getString("Email"));
                  p.setStatut(rs.getString("Statut"));
                  p.setInscription(rs.getDate("Inscription"));
                  p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                  p.setRelance(rs.getInt("Relance"));
                  p.setDernierNumero(rs.getInt("DernierNumero"));
                  arr.add(p);
              }

              log.debug(arr.size() + " abonnés trouvés");

              pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
      }

      public static ArrayList<EmailUser>  updateReabonnement( Date limite ) {
          log.debug("Mise à jour après réabonnement");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
              String QRY = "SELECT * FROM EmailUser WHERE Statut=? AND Inscription <= ? ORDER BY Hash";
              Connection con = DBManager.getInstance().getConnection();
              PreparedStatement pstmt = con.prepareStatement(QRY);
              pstmt.setString(1, EmailUser.REABONNEMENT);
              pstmt.setDate(2, limite);
              ResultSet rs = pstmt.executeQuery();

              while (rs.next()) {
                  EmailUser p = new EmailUser();
                  p.setHash(rs.getString("Hash"));
                  p.setEmail(rs.getString("Email"));
                  p.setStatut(rs.getString("Statut"));
                  p.setInscription(rs.getDate("Inscription"));
                  p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                  p.setRelance(rs.getInt("Relance"));
                  p.setDernierNumero(rs.getInt("DernierNumero"));
                  arr.add(p);
              }

              log.debug(arr.size() + " réabonnement à modifié");

              pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
      }

      public static ArrayList<EmailUser>  listeUtilisateurDesabonne( ) {
          log.debug("Sélection des utilisateurs désabonnés");
          ArrayList<EmailUser> arr = new ArrayList<EmailUser>();

          try {
              String QRY = "SELECT * FROM EmailUser WHERE Statut=? AND EmailEnvoye = ? ORDER BY Hash";
              Connection con = DBManager.getInstance().getConnection();
              PreparedStatement pstmt = con.prepareStatement(QRY);
              pstmt.setString(1, EmailUser.DESABONNEMENT);
              pstmt.setBoolean(2, true);
              ResultSet rs = pstmt.executeQuery();

              while (rs.next()) {
                  EmailUser p = new EmailUser();
                  p.setHash(rs.getString("Hash"));
                  p.setEmail(rs.getString("Email"));
                  p.setStatut(rs.getString("Statut"));
                  p.setInscription(rs.getDate("Inscription"));
                  p.setEmailEnvoye(rs.getBoolean("EmailEnvoye"));
                  p.setRelance(rs.getInt("Relance"));
                  p.setDernierNumero(rs.getInt("DernierNumero"));
                  arr.add(p);
              }

              log.debug(arr.size() + " abonnés trouvés");

              pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          return arr;
      }

      public static String  testConnection( ) {
          log.debug("Test de la connexion à la base");
          String retour = "KO";

          try {
              String QRY = "SELECT 'OK' as retour";
              Connection con = DBManager.getInstance().getConnection();
              PreparedStatement pstmt = con.prepareStatement(QRY);
              ResultSet rs = pstmt.executeQuery();

              while (rs.next()) {
                  retour = rs.getString("retour");
              }

              pstmt.close();
          } catch (SQLException se) {
            log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          }
          if ( null != retour && "OK".equals(retour) ) {
              log.debug("Connexion à la base OK ");
          } else {
              log.error("Impossible de se connecter à la base");
              retour ="KO";
          }
          return retour;

      }

      public static EmailUserStatistics recupererStatistiquesUtilisateurs(){
          EmailUserStatistics emailUserStatistics = new EmailUserStatistics();
          String query = "SELECT count(*) FROM EmailUser WHERE Statut=?";
          Connection connection = null;
          PreparedStatement preparedStatement = null;
          ResultSet resultSet = null;

          try {
              connection = DBManager.getInstance().getConnection();
              preparedStatement = connection.prepareStatement(query);

              log.debug("Sélection du nombre de statuts 'ACTIF'");
              preparedStatement.setString(1, EmailUser.ACTIF);
              resultSet= preparedStatement.executeQuery();
              if(resultSet.next()){
                  emailUserStatistics.setNbActifs(resultSet.getInt(1));
              }

              log.debug("Sélection du nombre de statuts 'REABONNEMENT'");
              preparedStatement.setString(1, EmailUser.REABONNEMENT);
              resultSet= preparedStatement.executeQuery();
              if(resultSet.next()){
                  emailUserStatistics.setNbReabonnements(resultSet.getInt(1));
              }

              log.debug("Sélection du nombre de statuts 'ABONNEMENT'");
              preparedStatement.setString(1, EmailUser.ABONNEMENT);
              resultSet= preparedStatement.executeQuery();
              if(resultSet.next()){
                  emailUserStatistics.setNbAbonnements(resultSet.getInt(1));
              }

              log.debug("Sélection du nombre de statuts 'DESABONNEMENT'");
              preparedStatement.setString(1, EmailUser.DESABONNEMENT);
              resultSet= preparedStatement.executeQuery();
              if(resultSet.next()){
                  emailUserStatistics.setNbDesabonnements(resultSet.getInt(1));
              }
          } catch (SQLException se) {
              log.error("Impossible d'effectuer cette opération : ", se.getMessage());
          } finally{
              if(resultSet != null){
                  try {
                    resultSet.close();
                } catch (SQLException e) {
                  log.error(e.getMessage());
                }
              }
              if(preparedStatement != null){
                  try {
                    preparedStatement.close();
                } catch (SQLException e) {
                  log.error(e.getMessage());
                }
              }
          }

          return emailUserStatistics;
      }
}
