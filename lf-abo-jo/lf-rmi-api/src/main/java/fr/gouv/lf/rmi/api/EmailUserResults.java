package fr.gouv.lf.rmi.api;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Classe permettant d'englober les variables nécessaires au renvoi du résultat
 * @author bflores
 *
 */
public class EmailUserResults implements Serializable {

    private static final long serialVersionUID = -8578111276518830814L;

    private ArrayList<EmailUser> users;
    private ArrayList<String> hashsEnErreur;
    private ArrayList<String> mailsEnErreur;
    private String codeSortie;
    private String libelleSortie;

    public EmailUserResults(){
        users = new ArrayList<EmailUser>();
        hashsEnErreur = new ArrayList<String>();
        mailsEnErreur = new ArrayList<String>();
        codeSortie = "";
    }

    public ArrayList<EmailUser> getUsers() {
        return users;
    }

    public void addUser(EmailUser user){
        this.users.add(user);
    }

    public void setUsers(ArrayList<EmailUser> users){
        this.users = users;
    }

    public ArrayList<String> getHashsEnErreur() {
        return hashsEnErreur;
    }

    public void addHashEnErreur(String hash){
        this.hashsEnErreur.add(hash);
    }

    public void setHashsEnErreur(ArrayList<String> hashsEnErreur){
        if(hashsEnErreur != null){
            this.hashsEnErreur = hashsEnErreur;
        }
    }

    public ArrayList<String> getMailsEnErreur() {
        return mailsEnErreur;
    }

    public void addMailEnErreur(String mailEnErreur){
        this.mailsEnErreur.add(mailEnErreur);
    }

    public void setMailsEnErreur(ArrayList<String> mailsEnErreur){
        if(mailsEnErreur != null){
            this.mailsEnErreur = mailsEnErreur;
        }
    }

    public String getCodeSortie(){
        return codeSortie;
    }

    public void setCodeSortie(String codeSortie){
        this.codeSortie = codeSortie;
    }

    public String getLibelleSortie(){
        return libelleSortie;
    }

    public void setLibelleSortie(String libelleSortie){
        this.libelleSortie = libelleSortie;
    }
}
