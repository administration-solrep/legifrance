package fr.gouv.lf.commons.impl.model.liensp;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant le détail d'un lien Service Public")
public class LienSp implements IIdentifiable, IMarqueES {

    @Schema(description="id du doc Légifrance sur lequel est rattaché le lien Service Public")
    private String id;

    @Schema(description="le Chanonical ID du doc Légifrance")
    private String cid;

    @Schema(description="Nom de la fiche Service Public")
    private String nomFiche;

    @Schema(description="type de fiche du Service Public")
    private String typeFiche;

    @Schema(description="libellé du lien Service Public")
    private String spTitre;

    @Schema(description="url du lien Service Public")
    private String spUrl;

    @Schema(description="la date de dernière mise à jour de la fiche")
    private String dcDate;

    @Schema(description="référence technique permettant d'identifier la date d'injection")
    private String refInjection;

    @Schema(description="identifiant technique d'injection")
    private String idTechInjection;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCid() {
        return cid;
    }

    public void setCid(String cid) {
        this.cid = cid;
    }

    public String getNomFiche() {
        return nomFiche;
    }

    public void setNomFiche(String nomFiche) {
        this.nomFiche = nomFiche;
    }

    public String getTypeFiche() {
        return typeFiche;
    }

    public void setTypeFiche(String typeFiche) {
        this.typeFiche = typeFiche;
    }

    public String getSpTitre() {
        return spTitre;
    }

    public void setSpTitre(String spTitre) {
        this.spTitre = spTitre;
    }

    public String getSpUrl() {
        return spUrl;
    }

    public void setSpUrl(String spUrl) {
        this.spUrl = spUrl;
    }

    public String getDcDate() {
        return dcDate;
    }

    public void setDcDate(String dcDate) {
        this.dcDate = dcDate;
    }

    public String getRefInjection() {return refInjection;}

    public void setRefInjection(String refInjection) {this.refInjection = refInjection;}

    public String getIdTechInjection() {return idTechInjection;}

    public void setIdTechInjection(String idTechInjection) {this.idTechInjection = idTechInjection;}
}
