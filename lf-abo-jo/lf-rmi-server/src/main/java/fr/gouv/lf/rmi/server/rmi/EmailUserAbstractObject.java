package fr.gouv.lf.rmi.server.rmi;

import java.rmi.RemoteException;
import java.rmi.server.ServerNotActiveException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Date;
import java.util.ArrayList;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.EmailUserResults;
import fr.gouv.lf.rmi.api.IRemoteEmailUser;
import fr.gouv.lf.rmi.server.db.EmailUserRepository;


public abstract class EmailUserAbstractObject extends UnicastRemoteObject implements IRemoteEmailUser{

    private static final long serialVersionUID = -4631037928697694788L;

    protected EmailUserAbstractObject() throws RemoteException {
        super();
    }

    public int save(EmailUser e) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke save from " + getClientHost(), EmailUserRepository.DEBUG );
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.save(e);
    }

    public int update(EmailUser e) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke update from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.update(e);
    }

    public int delete(String hash) throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke delete from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.delete(hash);
    }

    public void deleteAll() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke delete All from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        EmailUserRepository.deleteAll();
    }

    public ArrayList<EmailUser> findAll() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke find All from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.findAll();
    }

    public String testConnection() throws RemoteException {
        try {
            EmailUserRepository.logMessage("Invoke testConnection from " + getClientHost(), EmailUserRepository.DEBUG);
        } catch (ServerNotActiveException snae) {
            EmailUserRepository.logMessage("ServerNotActiveException :" + snae.getMessage() , EmailUserRepository.ERROR );
        }
        return EmailUserRepository.testConnection();
    }

    public abstract EmailUserResults findByHashOrEmail(String criteria) throws RemoteException;

    public abstract ArrayList<EmailUser> findNotSentByStatut(String criteria, int debut, int fin) throws RemoteException;

    public abstract ArrayList<EmailUser> findAbonneSommaire(int criteria, int debut, int fin) throws RemoteException;

    public abstract ArrayList<EmailUser> listeAbonnementNonConfirme(Date criteria) throws RemoteException;

    public abstract ArrayList<EmailUser> listeNouveauxReabonnement(Date criteria) throws RemoteException;

    public abstract ArrayList<EmailUser> updateReabonnement(Date criteria) throws RemoteException;

    public abstract ArrayList<EmailUser> listeUtilisateurDesabonne() throws RemoteException;
}
