package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Objet de transport pour les articles consultés
 */
@Schema(description = "Réponse d'une requête de récupération des liens service public associés à un article")
public class ServicePublicLinksArticleResponse extends Response {

    @Schema(description="Liste des liens service public associés à notre article")
    Map<String, String> liensSP = new LinkedHashMap<String, String>();

    /**
     * DO NOT USE ! Serialization purpose only.
     */
    public ServicePublicLinksArticleResponse() {
        // jackson
    }

    public Map<String, String> getLiensSP() {
        return liensSP;
    }

    public void setLiensSP(Map<String, String> liensSP) {
        this.liensSP = liensSP;
    }
}
