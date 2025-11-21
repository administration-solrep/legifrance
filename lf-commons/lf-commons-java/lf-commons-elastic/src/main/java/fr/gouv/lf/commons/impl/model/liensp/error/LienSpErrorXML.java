package fr.gouv.lf.commons.impl.model.liensp.error;

public class LienSpErrorXML {
    private String id;
    private String cid;
    private String message;
    private String errorCode;

    public LienSpErrorXML() {
        // NOP
    }

    public LienSpErrorXML(String id, String message, String errorCode) {
        this.id = id;
        this.message = message;
        this.errorCode = errorCode;
    }
    public LienSpErrorXML(String id, String cid, String message, String errorCode) {
        this.id = id;
        this.cid = cid;
        this.message = message;
        this.errorCode = errorCode;
    }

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
        switch (this.getErrorCode()){
            case "XML":
                return "Impossible de trouver ce XML "+this.getMessage()+" rattaché au texte "+this.getCid()+", cette fiche "+this.getId()+" ne sera pas traitée ainsi que tous référentiels qui s'y trouvent";
            case "CHAMPS":
                return "le champs "+this.getMessage()+" de la fiche "+this.getId()+" est nul, il ne sera pas traité";
            default:
                return this.getMessage();
        }
    }
}
