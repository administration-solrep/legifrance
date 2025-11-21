package fr.gouv.lf.rmi.clientlf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.rmi.api.EmailUserStatistics;
import fr.gouv.lf.rmi.api.IRemoteEmailUser;

public class EmailUserClientMail {

  private static final Logger logg = LoggerFactory.getLogger(EmailUserClientMail.class);

    public static void logMessage (String message) {
            logg.error(message);
    }

//    private static String LISTE_ENVOI_SOMMAIRE = "LISTE_ENVOI_SOMMAIRE";
//    private static String SOMMAIRE_ENVOYE = "SOMMAIRE_ENVOYE";
//    private static String LISTE_ENVOI_ABONNEMENT = "LISTE_ENVOI_ABONNEMENT";
//    private static String CONFIRMATION_ABONNEMENT_ENVOYE = "CONFIRMATION_ABONNEMENT_ENVOYE";
//    private static String LISTE_ENVOI_DESABONNEMENT = "LISTE_ENVOI_DESABONNEMENT";
//    private static String CONFIRMATION_DESABONNEMENT_ENVOYE = "CONFIRMATION_DESABONNEMENT_ENVOYE";
//    private static String LISTE_ENVOI_REABONNEMENT = "LISTE_ENVOI_REABONNEMENT";
//    private static String REABONNEMENT_ENVOYE = "REABONNEMENT_ENVOYE";
//    private static String STATUT = "STATUT";

//  Codes retour:
//    0 = OK
//    1 = Problème de connexion avec le serveur
//    2 = Problème avec la configuration
//    3 = Problème avec l'utilisation des arguments des commandes
//    5 = Erreur générique (dû à une/des erreur(s) 1 ou 4)

    private static String RMI_HOST = "127.0.0.1";
    private static String RMI_HOST_SECOURS;
    private static String RMI_REGISTRY = "EmailUserClientMail";
    private static int maxArguments = 0;

    public static void printHelp() {
        System.err.println("Usage: java  -jar <fichier jar> <mode> [option]");
        System.err.println("Liste des modes:");
        System.err.println("  LISTE_ENVOI_SOMMAIRE NUMERO_SOMMAIRE [DEBUT FIN]");
        System.err.println("  SOMMAIRE_ENVOYE NUMERO_SOMMAIRE LISTE_HASH");
        System.err.println("  SOMMAIRE_ENVOYE_DOSSIER NUMERO_SOMMAIRE REPERTOIRE_A_ENVOYER");
        System.err.println("  LISTE_ENVOI_ABONNEMENT [DEBUT FIN]");
        System.err.println("  CONFIRMATION_ABONNEMENT_ENVOYE  HASH");
        System.err.println("  LISTE_ENVOI_DESABONNEMENT [DEBUT FIN]");
        System.err.println("  CONFIRMATION_DESABONNEMENT_ENVOYE  HASH");
        System.err.println("  LISTE_ENVOI_REABONNEMENT [DEBUT FIN]");
        System.err.println("  REABONNEMENT_ENVOYE  HASH");
        System.err.println("  REABONNEMENT_MAJ  DUREE_ABONNEMENT INTERVALE_RELANCE NB_RELANCE");
        System.err.println("  ANCIENS_ABONNEMENT JOURS_ATTENTE");
        System.err.println("  NETTOYAGE_DESABONNEMENT");
        System.err.println("  STATUT  EMAIL|HASH");
        System.err.println("  STATISTIQUES_UTILISATEURS");
        System.err.println("  LISTE_ABONNES [EMAIL]");
        System.err.println("Exemple: java -jar clientMail.jar LISTE_ENVOI_SOMMAIRE 20170001 0 1000");
    }

    public static IRemoteEmailUser getRegistry() {
        IRemoteEmailUser mainRegistry = getRegistry(RMI_HOST);
        if (mainRegistry != null) {
            return mainRegistry;
        }
        if (RMI_HOST_SECOURS == null) {
            return null;
        }
        // celui de secours
        System.err.println("Impossible de contacter le registre principal, tentative avec celui de secours");
        return getRegistry(RMI_HOST_SECOURS);
    }

    public static IRemoteEmailUser getRegistry(final String rmiHost) {

        IRemoteEmailUser rp = null;
        try {
        //Get reference to rmi registry server
        Registry registry = LocateRegistry.getRegistry(rmiHost);
        //Lookup server object
        rp = (IRemoteEmailUser) registry.lookup(RMI_REGISTRY);
        } catch (RemoteException e) {
            System.err.println("Impossible de contacter le registre : "+ e.getMessage());
            return null;
        }  catch (NotBoundException e) {
            System.err.println("Impossible de trouver EmailUserClientMail dans le registre : " + e.getMessage());
            return null;
        }
        return rp;
    }

    public static void printListeSommaire( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int numero = 0;
        int debut = 0;
        int fin = 0;
        if ( args.length >= 4 ) {
            try {
                String num_s = args[1];
                debut = Integer.parseInt(args[2]);
                fin = Integer.parseInt(args[3]);
                numero = Integer.parseInt(num_s);
                // Si numero est compose de 8 chiffres
                if (num_s.length() != 8){
                    System.err.println("Un entier sur 8 chiffres est attendu pour NUMERO_SOMMAIRE");
                    System.exit(3);
                }
            } catch ( NumberFormatException e ) {
                System.err.println("Des entiers sont attendus pour numéro, début et fin");
                System.exit(3);
            }
        }
        // Cas sans numero, alors pas de limite de numero
        if ( args.length == 3 ) {
            try {
                debut = Integer.parseInt(args[1]);
                fin = Integer.parseInt(args[2]);
            } catch ( NumberFormatException e ) {
                System.err.println("Des entiers sont attendus pour début et fin");
                System.exit(3);
            }
        }
        if ( args.length == 2 ) {
            try {
                numero = Integer.parseInt(args[1]);
            } catch ( NumberFormatException e ) {
                System.err.println("Un entier est attendu pour numéro");
                System.exit(3);
            }
        }
        try {
            ArrayList<EmailUser> result = remoteEmailUser.findAbonneSommaire(numero, debut, fin);
            for (EmailUser emailUser : result) {
                System.out.println(emailUser.toStringForList());
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur : ", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
            System.exit(1);
        }
    }

    public static void sommaireEnvoye( IRemoteEmailUser remoteEmailUser, String[] args) {
        if ( args.length < 3 ){
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("SOMMAIRE_ENVOYE NUMERO_SOMMAIRE LISTE_HASH");
            System.exit(3);
            return;
        }
        if ( (args.length-2) > maxArguments ){
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("Nombre d'arguments trop important");
            System.exit(3);
            return;
        }
        int numero = 0;
        try {
            String num_s = args[1];
            numero = Integer.parseInt(num_s);
            // Si numero est compose de 8 chiffres
            if (num_s.length() != 8){
                logg.error("3 : problème avec l'utilisation des arguments de commande");
                logg.error("Un entier sur 8 chiffres est attendu pour NUMERO_SOMMAIRE");
                System.exit(3);
            }
        } catch ( NumberFormatException e ) {
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("Un entier est attendu pour NUMERO_SOMMAIRE");
            System.exit(3);
        }
        boolean echec = false;
        boolean echecUpd = false;

        ArrayList<String> argList = new ArrayList<String>();
        for (String arg : args){
            argList.add(arg);
        }
        argList.remove(1);
        argList.remove(0);

        if (argList.isEmpty()) {
            echec = true;
        }
        else {
            try {
                ArrayList<String> hashEnErreurs = remoteEmailUser.updateSommaireEnvoye(argList, numero);

                if(hashEnErreurs == null){
                    logg.error("1 : problème de connexion avec le serveur");
                    echec = true;
                }else if(hashEnErreurs != null && hashEnErreurs.size() > 0){
                    for(String hash : hashEnErreurs){
                        logMessage("4#;##;#" + hash);
                    }
                    echec = true;
                    logg.error("5 : erreur générique");
                }
            } catch (RemoteException e) {
              echec = true;
                logg.error("1 : problème de connexion avec le serveur : "+ e.getMessage());
                System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
                System.exit(1);
            }
        }
        if (echec || echecUpd){
            System.err.println("5 : erreur générique");
            logg.error("5 : erreur générique");
            System.exit(5);
        }


    }

    public static void sommaireEnvoyeDossier( IRemoteEmailUser remoteEmailUser, String[] args) throws IOException {
        if ( args.length != 3 ){
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("SOMMAIRE_ENVOYE_DOSSIER NUMERO_SOMMAIRE REPERTOIRE_A_ENVOYER");
            System.exit(3);
            return;
        }

        int numero = 0;
        try {
            String num_s = args[1];
            numero = Integer.parseInt(num_s);
            // Si numero est compose de 8 chiffres
            if (num_s.length() != 8){
                logg.error("3 : problème avec l'utilisation des arguments de commande");
                logg.error("Un entier sur 8 chiffres est attendu pour NUMERO_SOMMAIRE");
                System.exit(3);
            }
        } catch ( NumberFormatException e ) {
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("Un entier est attendu pour NUMERO_SOMMAIRE");
            System.exit(3);
        }

        boolean echec = false;
        boolean echecUpd = false;

        String notificationFolder = args[2];
        Path notificationPath = Paths.get(notificationFolder);
        if(!(notificationPath.toFile().exists() && notificationPath.toFile().isDirectory())) {
          logg.error("3 : problème avec l'utilisation des arguments de commande");
            logg.error("Un repertoire existant est attendu comme deuxième argument");
            System.exit(3);
        }
        List<String> hashs = Files.walk(notificationPath)
        .filter( Files::isRegularFile )
        .map( Path::getFileName )
        .map( Object::toString )
        .filter( filename -> filename.contains("#;#") )
        .map( filename -> filename.split("#;#")[1] )
        .collect(Collectors.toList());

        logg.debug("{} abonnés à mettre à jour", hashs.size());

        if (hashs.isEmpty()) {
          logg.error("Aucun fichier à traiter. On s'arrete sans appel RMI.");
          return;
        }
        try {
            ArrayList<String> hashEnErreurs = remoteEmailUser.updateSommaireEnvoye(new ArrayList<String>(hashs), numero);

            if(hashEnErreurs == null){
                logg.error("1 : problème de connexion avec le serveur");
                echec = true;
            }else if(hashEnErreurs != null && hashEnErreurs.size() > 0){
                for(String hash : hashEnErreurs){
                    logMessage("4#;##;#" + hash);
                }
                echec = true;
                logg.error("5 : erreur générique");
            }
        } catch (RemoteException e) {
          echec = true;
            logg.error("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }

        if (echec || echecUpd){
            System.err.println("5 : erreur générique");
            logg.error("5 : erreur générique");
            System.exit(5);
        }
    }

    public static void printListeAbonnement( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int debut = 0;
        int fin = 0;
        if ( args.length >= 3 ) {
            try {
                debut = Integer.parseInt(args[1]);
                fin = Integer.parseInt(args[2]);
            } catch ( NumberFormatException e ) {
                System.err.println("Des entiers sont attendus pour début et fin");
                System.exit(3);
            }
        }
        try {
            ArrayList<EmailUser> result = remoteEmailUser.findNotSentByStatut(EmailUser.ABONNEMENT, debut, fin);
            for (EmailUser emailUser : result) {
                System.out.println(emailUser.toStringForList());
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }
    }

    public static void abonnementEnvoye( IRemoteEmailUser remoteEmailUser, String hash ) {
        try {
            EmailUserResults results = remoteEmailUser.findByHashOrEmail(hash);

            if(results.getUsers() != null){
                for (EmailUser emailUser : results.getUsers()) {
                    emailUser.setEmailEnvoye(true);
                    remoteEmailUser.update(emailUser);
                    System.out.println(emailUser.toString());
                    System.out.println("Mis a jour : CONFIRMATION ABONNEMENT ENVOYE");
                }
            }
            printEmailUserResultsTraces(results, true);
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }
    }

    public static void printListeDesabonnement( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int debut = 0;
        int fin = 0;
        if ( args.length >= 3 ) {
            try {
                debut = Integer.parseInt(args[1]);
                fin = Integer.parseInt(args[2]);
            } catch ( NumberFormatException e ) {
                System.err.println("Des entiers sont attendus pour début et fin");
                System.exit(3);
            }
        }
        try {
            ArrayList<EmailUser> result = remoteEmailUser.findNotSentByStatut(EmailUser.DESABONNEMENT, debut, fin);
            for (EmailUser emailUser : result) {
                System.out.println(emailUser.toStringForList());
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
            System.exit(1);
        }
    }

    public static void desabonnementEnvoye( IRemoteEmailUser remoteEmailUser, String hash ) {
        try {
            EmailUserResults results = remoteEmailUser.findByHashOrEmail(hash);
            for (EmailUser emailUser : results.getUsers()) {
                emailUser.setEmailEnvoye(true);
                remoteEmailUser.update(emailUser);
                System.out.println(emailUser);
                System.out.println("Mis a jour : CONFIRMATION DESABONNEMENT ENVOYE");
            }
            printEmailUserResultsTraces(results, true);
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }
    }

    public static void printListeReabonnement( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int debut = 0;
        int fin = 0;
        if ( args.length >= 3 ) {
            try {
                debut = Integer.parseInt(args[1]);
                fin = Integer.parseInt(args[2]);
            } catch ( NumberFormatException e ) {
                System.err.println("Des entiers sont attendus pour début et fin");
                System.exit(3);
            }
        }
        try {
            ArrayList<EmailUser> result = remoteEmailUser.findNotSentByStatut(EmailUser.REABONNEMENT, debut, fin);
            for (EmailUser emailUser : result) {
                System.out.println(emailUser.toStringForList());
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
            System.exit(1);
        }
    }

    public static void reabonnementEnvoye( IRemoteEmailUser remoteEmailUser, String hash ) {
        try {
            EmailUserResults results = remoteEmailUser.findByHashOrEmail(hash);
            for (EmailUser emailUser : results.getUsers()) {
                emailUser.setEmailEnvoye(true);
                emailUser.setRelance(emailUser.getRelance() + 1);
                remoteEmailUser.update(emailUser);
                System.out.println(emailUser.toString());
                System.out.println("Mis a jour : REABONNEMENT ENVOYE");
            }

            printEmailUserResultsTraces(results, true);
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
            System.exit(1);
        }
    }

    public static void misAJourReabonnement( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int dureeAbonnement = 0;
        int intervalleRelance = 0;
        int nbRelance = 5;

        try {
            dureeAbonnement = Integer.parseInt(args[1]);
            intervalleRelance = Integer.parseInt(args[2]);
            nbRelance = Integer.parseInt(args[3]);
        } catch ( NumberFormatException e ) {
            System.err.println("Des entiers sont attendus pour la durée de réabonnement, l'intervalle des relances et le nombre de relances");
            System.exit(3);
        }

        try {
            Calendar cal = Calendar.getInstance();
            Date today = new Date(cal.getTime().getTime());
            cal.add(Calendar.DATE, - dureeAbonnement);
            Date limiteReabonnement = new Date(cal.getTime().getTime());
            cal.add(Calendar.DATE, dureeAbonnement);
            cal.add(Calendar.DATE, - intervalleRelance);
            Date limiteRelance = new Date(cal.getTime().getTime());


            ArrayList<EmailUser> result = remoteEmailUser.updateReabonnement( limiteRelance );
            if ( result.size() > 0 ) {
                System.out.println("Mise a jour : UTILISATEUR EN REABONNEMENT");
                for (EmailUser emailUser : result) {
                    if ( emailUser.getRelance() < nbRelance ) {
                        emailUser.setStatut(EmailUser.REABONNEMENT);
                        emailUser.setInscription(today);
                        emailUser.setEmailEnvoye(false);
                        remoteEmailUser.update(emailUser);
                        System.out.println("Mis a jour : " + emailUser );
                    } else {
                        System.out.println("Suppression : " + emailUser );
                        remoteEmailUser.delete(emailUser.getHash());
                    }
                }
            }

            result = remoteEmailUser.listeNouveauxReabonnement( limiteReabonnement );
            if ( result.size() > 0 ) {
                System.out.println("Mise a jour : NOUVEAU REABONNEMENT");
                for (EmailUser emailUser : result) {
                    emailUser.setStatut(EmailUser.REABONNEMENT);
                    emailUser.setInscription(today);
                    emailUser.setEmailEnvoye(false);
                    remoteEmailUser.update(emailUser);
                    System.out.println("Mis a jour : " + emailUser );
                }
            }

        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : " +e.getMessage());
            System.exit(1);
        }
    }

    public static void suppressionAncienAbonnement( IRemoteEmailUser remoteEmailUser, String[] args ) {
        int joursAttente = 0;

        try {
            joursAttente = Integer.parseInt(args[1]);
        } catch ( NumberFormatException e ) {
            System.err.println("Un entier est attendu pour le nombre de jour d'attente");
            System.exit(3);
        }

        try {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DATE, - joursAttente);
            Date limiteAbonnement = new Date( cal.getTime().getTime());

            ArrayList<EmailUser> result = remoteEmailUser.listeAbonnementNonConfirme( limiteAbonnement );
            if ( result.size() > 0 ) {
                System.out.println("Suppression : ABONNEMENT TROP ANCIEN");
                for (EmailUser emailUser : result) {
                    System.out.println("Suppresion : " + emailUser );
                    remoteEmailUser.delete(emailUser.getHash());
                }
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : " + e.getMessage());
            System.exit(1);
        }
    }

    public static void suppressionDesabonnement( IRemoteEmailUser remoteEmailUser ) {

        try {

            ArrayList<EmailUser> result = remoteEmailUser.listeUtilisateurDesabonne( );
            if ( result.size() > 0 ) {
                System.out.println("Suppression : DESABONNEMENT");
                for (EmailUser emailUser : result) {
                    System.out.println("Suppression : " + emailUser );
                    remoteEmailUser.delete(emailUser.getHash());
                }
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : " + e.getMessage());
            System.exit(1);
        }
    }

    public static void printStatut( IRemoteEmailUser remoteEmailUser, String mail ) {
        try {
            EmailUserResults results = remoteEmailUser.findByHashOrEmail(mail);
            for (EmailUser emailUser : results.getUsers()) {
                System.out.println(emailUser.toString());
            }

            printEmailUserResultsTraces(results, true);
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }
    }

    public static void printStatistiquesUtilisateurs( IRemoteEmailUser remoteEmailUser) {
        EmailUserStatistics emailUserStatistics = null;
        try {
            emailUserStatistics= remoteEmailUser.recupererStatistiquesUtilisateurs();
            if(emailUserStatistics != null){
                System.out.println(emailUserStatistics.toStringForList());
            }
        } catch (RemoteException e) {
            logg.error("1 : problème de connexion avec le serveur", e.getMessage());
            System.err.println("1 : problème de connexion avec le serveur : "+ e.getMessage());
            System.exit(1);
        }
    }

    public static void printListeAbonnes(IRemoteEmailUser remoteEmailUser, final String email) {
        List<EmailUser> abonnes = null;
        if (email == null || email.isEmpty()) {
            System.out.println("Liste de tous les abonnés");
            try {
                abonnes = remoteEmailUser.findAll();
            } catch (RemoteException e) {
                logg.error("1 : problème de connexion avec le serveur", e.getMessage());
                System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
                System.exit(1);
            }
        } else {
            System.out.println("Recherche de l'abonné " + email);
            try {
                EmailUserResults results = remoteEmailUser.findByHashOrEmail(email);

                if(results.getCodeSortie() != null && !"".equals(results.getCodeSortie())){
                    System.err.println(results.getLibelleSortie());
                    System.exit(Integer.parseInt(results.getCodeSortie()));
                }
                abonnes = results.getUsers();
            } catch (RemoteException e) {
                logg.error("1 : problème de connexion avec le serveur", e.getMessage());
                System.err.println("1 : problème de connexion avec le serveur : "+e.getMessage());
                System.exit(1);
            }
        }
        System.out.println("hash,email,statut,inscription,dernierNumero,emailEnvoye,relance");
        abonnes.stream().map(EmailUser::toStringCsv).forEach(System.out::println);
    }

    public static void main(String[] args) throws IOException {

        // Chargement du fichier de configuration
        InputStream input;
        Properties prop = new Properties();
        try {
          String configFilePath = System.getProperty("config.file.path");
          if(configFilePath == null) {
        Path path = Paths.get(EmailUserClientMail.class.getProtectionDomain().getCodeSource().getLocation().toURI())
            .getParent().resolve("config.properties");
        if(path.toFile().exists()) {
          configFilePath = path.toString();
        }
            input = new FileInputStream(configFilePath);
            prop.load(input);
          }
        } catch (IOException | URISyntaxException | RuntimeException e) {
            logg.error("2 : problème avec la configuration", e.getMessage());
            System.exit(2);
            return;
        }

        RMI_HOST = prop.getProperty("RMI_HOST");
        RMI_HOST_SECOURS = prop.getProperty("RMI_HOST_SECOURS");
        RMI_REGISTRY = prop.getProperty("RMI_REGISTRY");
        // Au-delà de maxArguments, limité par ARG_MAX de la VM
        maxArguments = Integer.parseInt(prop.getProperty("MAX_ARGUMENTS"));

        IRemoteEmailUser remoteEmailUser = getRegistry();
        if ( null == remoteEmailUser ) {
            System.out.println("Impossible de contacter le serveur");
            logg.error("1 : problème de connexion avec le serveur");
            System.exit(5);
            return;
        }

        if (args == null || args.length < 1 ) {
            logg.error("3 : problème avec l'utilisation des arguments de commande");
            printHelp();
            System.exit(3);
        }

        String action = args[0];
        action = action.trim();
        action = action.toUpperCase();

        switch ( action ) {
        case "LISTE_ENVOI_SOMMAIRE":
            printListeSommaire( remoteEmailUser, args );
            break;

        case "SOMMAIRE_ENVOYE":
            sommaireEnvoye( remoteEmailUser, args );
            break;

        case "SOMMAIRE_ENVOYE_DOSSIER":
          sommaireEnvoyeDossier( remoteEmailUser, args );
            break;

        case "LISTE_ENVOI_ABONNEMENT":
            printListeAbonnement( remoteEmailUser, args);
            break;

        case "CONFIRMATION_ABONNEMENT_ENVOYE":
            if ( args.length < 2 ){
                System.err.println("CONFIRMATION_ABONNEMENT_ENVOYE  HASH");
                System.exit(3);
                return;
            }
            abonnementEnvoye( remoteEmailUser, args[1] );
            break;

        case "LISTE_ENVOI_DESABONNEMENT":
            printListeDesabonnement( remoteEmailUser, args);
            break;

        case "CONFIRMATION_DESABONNEMENT_ENVOYE":
            if ( args.length < 2 ){
                System.err.println("CONFIRMATION_DESABONNEMENT_ENVOYE  HASH");
                System.exit(3);
                return;
            }
            desabonnementEnvoye( remoteEmailUser, args[1] );
            break;

        case "LISTE_ENVOI_REABONNEMENT":
            printListeReabonnement( remoteEmailUser, args);
            break;

        case "REABONNEMENT_ENVOYE":
            if ( args.length < 2 ){
                System.err.println("REABONNEMENT_ENVOYE  HASH");
                System.exit(3);
                return;
            }
            reabonnementEnvoye( remoteEmailUser, args[1] );
            break;

        case "REABONNEMENT_MAJ":
            if ( args.length < 4 ){
                System.err.println("REABONNEMENT_MAJ  DUREE_ABONNEMENT INTERVALE_RELANCE NB_RELANCE");
                System.exit(3);
                return;
            }
            misAJourReabonnement( remoteEmailUser, args );
            break;

        case "ANCIENS_ABONNEMENT":
            if ( args.length < 2 ){
                System.err.println("ANCIENS_ABONNEMENT JOURS_ATTENTE");
                System.exit(3);
                return;
            }
            suppressionAncienAbonnement( remoteEmailUser, args );
            break;

        case "NETTOYAGE_DESABONNEMENT":
            suppressionDesabonnement( remoteEmailUser );
            break;

        case "STATUT":
            if ( args.length < 2 ){
                System.err.println("STATUT  EMAIL|HASH");
                System.exit(3);
                return;
            }
            printStatut( remoteEmailUser, args[1] );
            break;
        case "STATISTIQUES_UTILISATEURS":
            printStatistiquesUtilisateurs(remoteEmailUser);
            break;
        case "LISTE_ABONNES":
            printListeAbonnes(remoteEmailUser, args.length < 2 ? null : args[1]);
            break;
        default:
            printHelp();
            System.exit(3);
        }

    }

    private static void printEmailUserResultsTraces(EmailUserResults results, boolean withExit){
        if(results != null){
            ArrayList<String> hashsEnErreur = results.getHashsEnErreur();
            ArrayList<String> mailsEnErreur = results.getMailsEnErreur();
            if(hashsEnErreur != null && hashsEnErreur.size() > 0){
                for(String hashEnErreur : results.getHashsEnErreur()){
                    logMessage("4#;##;#" + hashEnErreur);
                }
            }
            if(mailsEnErreur != null && mailsEnErreur.size() > 0){
                for(String mailEnErreur : mailsEnErreur){
                    logMessage("4#;#" + mailEnErreur + "#;#");
                }
            }
            if(withExit && results.getCodeSortie() != null && !"".equalsIgnoreCase(results.getCodeSortie())){
                System.err.println(results.getLibelleSortie());
                logg.error(results.getLibelleSortie());
                System.exit(Integer.parseInt(results.getCodeSortie()));
            }
        }
    }
}
