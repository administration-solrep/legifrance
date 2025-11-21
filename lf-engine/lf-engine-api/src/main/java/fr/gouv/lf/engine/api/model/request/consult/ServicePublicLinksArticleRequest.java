package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation de liens service public
 */
@Schema(description = "requête de récupération des liens service public associés à un article")
public class ServicePublicLinksArticleRequest {

    @Schema(example="LEGIARTI000006580563",description="Identifiant chanonical de l'article", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String articleCid;

    @Schema(example="JORF",description="Fond de consultation", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String fond;

    /**
     * Do not use ! Jackson purpose only.
     */
    public ServicePublicLinksArticleRequest() {
        super();
    }

    public ServicePublicLinksArticleRequest(String articleCid, String fond) {
        this.articleCid = articleCid;
        this.fond = fond;
    }

    public String getArticleCid() {
        return articleCid;
    }

    public void setArticleCid(String articleCid) {
        this.articleCid = articleCid;
    }

    public String getFond() { return fond; }

    public void setFond(String fond) { this.fond = fond; }
}
