package fr.gouv.lf.engine.api.model.request.suggest;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête de suggestion d'une recherche textuelle dans un fond")
public class SuggestPdcRequest extends SuggestRequest {

    private static final long serialVersionUID = -2615535613862927252L;

    private String fond;
    private String origin;

    public String getFond() {
        return fond;
    }

    public void setFond(String fond) {
        this.fond = fond;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
