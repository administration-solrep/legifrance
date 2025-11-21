package fr.gouv.lf.rmi.api;

import java.io.*;
import java.sql.Date;
import java.util.Calendar;

public class EmailUser implements Serializable {

    /**
    *
    */
    private static final long serialVersionUID = 5554364789240304163L;

    private String hash;
    private String email;
    private String statut;
    private Date inscription;
    private boolean emailEnvoye;
    private int relance;
    private int dernierNumero;

    public static String ACTIF = "ACTIF";
    public static String ABONNEMENT = "ABONNEMENT";
    public static String REABONNEMENT = "REABONNEMENT";
    public static String DESABONNEMENT = "DESABONNEMENT";
    private static String SEPARATOR = "#;#";

    public EmailUser() {
    }

    public EmailUser( String hash, String email ) {
        this.hash = hash;
        this.email = email;
        this.statut = ABONNEMENT;
        Date today = new Date(Calendar.getInstance().getTime().getTime());
        this.inscription = today;
        this.emailEnvoye = false;
        this.relance = 0;
        this.dernierNumero = 00000000;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Date getInscription() {
        return inscription;
    }

    public void setInscription(Date inscription) {
        this.inscription = inscription;
    }

    public boolean isEmailEnvoye() {
        return emailEnvoye;
    }

    public void setEmailEnvoye(boolean emailEnvoye) {
        this.emailEnvoye = emailEnvoye;
    }

    public int getRelance() {
        return relance;
    }

    public void setRelance(int relance) {
        this.relance = relance;
    }

    public int getDernierNumero() {
        return dernierNumero;
    }

    public void setDernierNumero(int dernierNumero) {
        this.dernierNumero = dernierNumero;
    }

    @Override
    public String toString() {
        return email + " Statut : " + statut + " dernierNumero : " + dernierNumero + " Inscription : " + inscription + " emailEnvoye : " + emailEnvoye + " relance : " + relance ;
    }

    public String toStringForList() {
        return email + SEPARATOR + hash;
    }

    public String toStringCsv() {
        return hash + "," + email + "," + statut + "," + inscription + "," + dernierNumero + "," + emailEnvoye + "," + relance;
    }



}
