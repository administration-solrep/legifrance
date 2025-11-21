package fr.gouv.lf.pipeline.injector.model.liensp;

import java.util.ArrayList;
import java.util.List;

public class FicheSpXml {


    private String spTitre;
    private String spUrl;
    private String dcDate;
    private String typeFiche;
    private String nomFiche;
    private List<LienSpXml> liensSpList = new ArrayList<>();

    public String getSpTitre() {
        return spTitre;
    }

    public void setSpTitre(String spTitre) {
        this.spTitre = spTitre;
    }

    public String getSpUrl() { return spUrl; }

    public void setSpUrl(String spUrl) { this.spUrl = spUrl; }

    public String getDcDate() { return dcDate; }

    public void setDcDate(String dcDate) { this.dcDate = dcDate; }

    public String getTypeFiche() { return typeFiche; }

    public void setTypeFiche(String typeFiche) { this.typeFiche = typeFiche; }

    public String getNomFiche() { return nomFiche; }

    public void setNomFiche(String nomFiche) { this.nomFiche = nomFiche; }

    public List<LienSpXml> getLiensSpList() { return liensSpList; }

    public void setLiensSpList(List<LienSpXml> liensSpList) { this.liensSpList = liensSpList; }
}
