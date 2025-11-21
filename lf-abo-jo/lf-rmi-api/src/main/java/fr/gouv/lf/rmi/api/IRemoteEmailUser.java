package fr.gouv.lf.rmi.api;

import java.rmi.*;
import java.sql.Date;
import java.util.ArrayList;

public interface IRemoteEmailUser extends Remote{

    public int save( EmailUser e ) throws RemoteException;
    public int update( EmailUser e ) throws RemoteException;
    public ArrayList<String> updateSommaireEnvoye( ArrayList<String> e, int numero ) throws RemoteException;
    public int delete(String hash) throws RemoteException;
    public void deleteAll( ) throws RemoteException;
    public String testConnection( ) throws RemoteException;

    public ArrayList<EmailUser> findAll() throws RemoteException;
    public EmailUserResults findByHashOrEmail(String criteria) throws RemoteException;
    public ArrayList<EmailUser> findNotSentByStatut( String criteria, int debut, int fin ) throws RemoteException;
    public ArrayList<EmailUser> findAbonneSommaire( int criteria, int debut, int fin ) throws RemoteException;
    public ArrayList<EmailUser> listeAbonnementNonConfirme( Date criteria ) throws RemoteException;
    public ArrayList<EmailUser> listeNouveauxReabonnement( Date criteria ) throws RemoteException;
    public ArrayList<EmailUser> updateReabonnement( Date criteria ) throws RemoteException;
    public ArrayList<EmailUser> listeUtilisateurDesabonne( ) throws RemoteException;

    public EmailUserStatistics recupererStatistiquesUtilisateurs() throws RemoteException;
}
