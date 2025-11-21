package fr.gouv.lf.commons.impl.model.nomenclature.error;

import org.apache.commons.lang3.StringUtils;

public class NomenclatureErrorXML {
    private static final long serialVersionUID = 8684953189612220641L;
    private String id;
    private String cidTexte;
    private String message;
    private String errorCode;

    public NomenclatureErrorXML() {
    }

    public NomenclatureErrorXML(String id, String message, String errorCode) {
        this.id = id;
        this.message = message;
        this.errorCode = errorCode;
    }

    public NomenclatureErrorXML(String id, String message, String errorCode, String cidTexte) {
        this.id = id;
        this.cidTexte = cidTexte;
        this.message = message;
        this.errorCode = errorCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCidTexte() {
        return cidTexte;
    }

    public void setCidTexte(String cidTexte) {
        this.cidTexte = cidTexte;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessageToString(){
        String idType = (StringUtils.isNotBlank(this.getId()) && this.getId().startsWith("CETA"))?"cetanome":"jurinome";
        switch (this.getErrorCode()){
            case "XML":
                return "Impossible de trouver ce XML "+this.getMessage()+" rattaché au texte "+this.getCidTexte()+", ce "+idType+" "+this.getId()+" ne sera pas traité ainsi que tous les "+idType+"s qui le succedent";
            case "CHAMPS":
                return "le champs "+this.getMessage()+" de ce "+idType+" "+this.getId()+" est nul, il ne sera pas traité ainsi que tous les "+idType+"s qui le succedent";
            default:
                return this.getMessage();
        }
    }
}
