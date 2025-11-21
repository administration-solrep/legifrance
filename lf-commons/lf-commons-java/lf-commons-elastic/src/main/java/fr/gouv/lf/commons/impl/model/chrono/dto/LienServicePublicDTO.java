package fr.gouv.lf.commons.impl.model.chrono.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un lien vers service public")
public class LienServicePublicDTO {

    @Schema(example="Code général des impôts : article 199 quater C",description="Titre associé à l'URL")
    private String spTitre;

    @Schema(example="LEGIARTI000033012294",description="URL de redirection vers service public")
    private String spUrl;

    @Schema(example="Fiche d'information conditionnée",description="Type de fiche du Service Public")
    private String typeFiche;

    public LienServicePublicDTO() {
        //NOP
    }

    public LienServicePublicDTO(String spUrl, String spTitre) {
        this.spUrl = spUrl;
        this.spTitre = spTitre;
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

    public String getTypeFiche() { return typeFiche; }

    public void setTypeFiche(String typeFiche) { this.typeFiche = typeFiche; }

    // url construit par le métier, si changement : construire ici
    public String constructLink() {
        return null;
    }
}
