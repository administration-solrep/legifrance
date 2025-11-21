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

public class EmailUserObjectClientLegifrance extends EmailUserAbstractObject implements IRemoteEmailUser {

    /**
    *
    */
    private static final long serialVersionUID = -709315985213647085L;

    protected EmailUserObjectClientLegifrance() throws RemoteException {
        super();
    }


    public EmailUserResults findByHashOrEmail(String criteria) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke find by hash from " + getClientHost(), EmailUserRepository.DEBUG );
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        // Pas d'email sur les retour pour legifrance
        EmailUserResults results = new EmailUserResults();
        results.setUsers(EmailUserRepository.findByHashOrEmailLegifrance(criteria));
        return results;
    }

    @Override
    public ArrayList<EmailUser> listeAbonnementNonConfirme(Date criteria) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public ArrayList<EmailUser> listeNouveauxReabonnement(Date criteria) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public ArrayList<EmailUser> updateReabonnement(Date criteria) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public ArrayList<EmailUser> listeUtilisateurDesabonne( ) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public ArrayList<EmailUser> findNotSentByStatut(String criteria, int debut, int fin) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public ArrayList<EmailUser> findAbonneSommaire(int criteria, int debut, int fin) throws RemoteException {
        return new ArrayList<EmailUser>();
    }

    @Override
    public EmailUserStatistics recupererStatistiquesUtilisateurs() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke recupererStatistiquesUtilisateurs " + getClientHost(), EmailUserRepository.DEBUG );
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.recupererStatistiquesUtilisateurs();
    }

    public ArrayList<String> updateSommaireEnvoye(ArrayList<String> criteria, int numero) throws RemoteException {
        return null;
    }
}
