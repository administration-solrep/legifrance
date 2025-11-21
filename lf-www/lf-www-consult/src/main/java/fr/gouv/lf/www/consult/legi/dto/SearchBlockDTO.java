package fr.gouv.lf.www.consult.legi.dto;

public enum SearchBlockDTO {

    CODE_SEARCH("code.noeud.recherche", "small-search-noeud", "recherche-noeud", true, "codeTitleInput", "reset-link-noeud"),

    LODA_SEARCH("loda.sommaire.recherche", "small-search", "recherche-sommaire", false, "lodaTitleInput", "reset-link-sommaire");

    private String labelKeySearchInput;

    private String idInputElement;

    private String idButtonElement;

    private boolean withRadioChoice;

    private String idTitleHashinput;

    private String idResetlink;

    SearchBlockDTO(String labelKeySearchInput, String idInputElement, String idbuttonElement, boolean withRadioChoice, String idTitleHashinput, String idResetlink) {
        this.labelKeySearchInput = labelKeySearchInput;
        this.idInputElement = idInputElement;
        this.idButtonElement = idbuttonElement;
        this.withRadioChoice = withRadioChoice;
        this.idTitleHashinput = idTitleHashinput;
        this.idResetlink = idResetlink;
    }

    public String getLabelKeySearchInput() {
        return labelKeySearchInput;
    }

    public void setLabelKeySearchInput(String labelKeySearchInput) {
        this.labelKeySearchInput = labelKeySearchInput;
    }

    public String getIdInputElement() {
        return idInputElement;
    }

    public void setIdInputElement(String idInputElement) {
        this.idInputElement = idInputElement;
    }

    public String getIdButtonElement() {
        return idButtonElement;
    }

    public void setIdButtonElement(String idbuttonElement) {
        this.idButtonElement = idbuttonElement;
    }

    public boolean isWithRadioChoice() {
        return withRadioChoice;
    }

    public void setWithRadioChoice(boolean withRadioChoice) {
        this.withRadioChoice = withRadioChoice;
    }

    public String getIdTitleHashinput() {
        return idTitleHashinput;
    }

    public void setIdTitleHashinput(String idTitleHashinput) {
        this.idTitleHashinput = idTitleHashinput;
    }

    public String getIdResetlink() {
        return idResetlink;
    }

    public void setIdResetlink(String idResetlink) {
        this.idResetlink = idResetlink;
    }
}
