package fr.gouv.lf.rmi.api;

import java.io.Serializable;

/**
 * Représente les statistiques sur les utilisateurs
 * @author bflores
 *
 */
public class EmailUserStatistics implements Serializable {

    /**
    *
    */
    private static final long serialVersionUID = -7811376240689133101L;

    private int nbActifs;
    private int nbReabonnements;
    private int nbAbonnements;
    private int nbDesabonnements;
    private static String SEPARATOR = "#;#";

    public EmailUserStatistics(){
    }

    public EmailUserStatistics(int nbActifs, int nbReabonnements, int nbAbonnements, int nbDesabonnements){
        this.nbActifs = nbActifs;
        this.nbReabonnements = nbReabonnements;
        this.nbAbonnements = nbAbonnements;
        this.nbDesabonnements = nbDesabonnements;
    }

    @Override
    public String toString(){
        return "Actifs : " + nbActifs + " Reabonnements : " + nbReabonnements + " Abonnemments : " + nbAbonnements + " Desabonnements : " + nbDesabonnements;
    }

    public String toStringForList(){
        StringBuilder sg = new StringBuilder();
        sg.append(EmailUser.ACTIF + SEPARATOR + nbActifs + "\n");
        sg.append(EmailUser.REABONNEMENT + SEPARATOR + nbReabonnements + "\n");
        sg.append(EmailUser.ABONNEMENT + SEPARATOR + nbAbonnements + "\n");
        sg.append(EmailUser.DESABONNEMENT + SEPARATOR + nbDesabonnements + "\n");

        return sg.toString();
    }

    // GETTERS / SETTERS
    public int getNbActifs() {
        return nbActifs;
    }

    public void setNbActifs(int nbActifs) {
        this.nbActifs = nbActifs;
    }

    public int getNbReabonnements() {
        return nbReabonnements;
    }

    public void setNbReabonnements(int nbReabonnements) {
        this.nbReabonnements = nbReabonnements;
    }

    public int getNbAbonnements() {
        return nbAbonnements;
    }

    public void setNbAbonnements(int nbAbonnements) {
        this.nbAbonnements = nbAbonnements;
    }

    public int getNbDesabonnements() {
        return nbDesabonnements;
    }

    public void setNbDesabonnements(int nbDesabonnements) {
        this.nbDesabonnements = nbDesabonnements;
    }
}
