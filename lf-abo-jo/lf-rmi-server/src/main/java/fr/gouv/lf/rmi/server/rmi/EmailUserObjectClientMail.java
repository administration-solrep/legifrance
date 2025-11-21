package fr.gouv.lf.rmi.server.rmi;

import java.rmi.RemoteException;
import java.rmi.server.ServerNotActiveException;
import java.sql.Date;
import java.util.ArrayList;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.rmi.api.EmailUserStatistics;
import fr.gouv.lf.rmi.api.IRemoteEmailUser;
import fr.gouv.lf.rmi.server.db.EmailUserRepository;

public class EmailUserObjectClientMail extends EmailUserAbstractObject implements IRemoteEmailUser {

    /**
    *
    */
    private static final long serialVersionUID = -7604686303016861944L;

    protected EmailUserObjectClientMail() throws RemoteException {
        super();
    }

    public EmailUserResults findByHashOrEmail(String criteria) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke findByHashOrEmail from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        EmailUserResults results = EmailUserRepository.findByHashOrEmail(criteria);
        return results;
    }

    public ArrayList<EmailUser> findNotSentByStatut(String criteria, int debut, int fin) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke findNotSentByStatut from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.findNotSentByStatut(criteria, debut, fin);
    }

    public ArrayList<EmailUser> findAbonneSommaire(int criteria, int debut, int fin) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke findAbonneSommaire from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.findAbonneSommaire(criteria, debut, fin);
    }

    public ArrayList<String> updateSommaireEnvoye(ArrayList<String> e, int numero) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke update from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.updateSommaireEnvoye(e, numero);
    }

    public ArrayList<EmailUser> listeAbonnementNonConfirme(Date criteria) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke listeAbonnementNonConfirme from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.listeAbonnementNonConfirme(criteria);
    }

    public ArrayList<EmailUser> listeNouveauxReabonnement(Date criteria) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke listeNouveauxReabonnement from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.listeNouveauxReabonnement(criteria);
    }

    public ArrayList<EmailUser> updateReabonnement(Date criteria) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke updateReabonnement from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.updateReabonnement(criteria);
    }

    public ArrayList<EmailUser> listeUtilisateurDesabonne() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke listeUtilisateurDesabonne from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.listeUtilisateurDesabonne();
    }

    @Override
    public EmailUserStatistics recupererStatistiquesUtilisateurs() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke getStatistiquesUtilisateurs from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.recupererStatistiquesUtilisateurs();
    }
}
