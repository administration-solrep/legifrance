package fr.gouv.lf.commons.es.config;

public enum CertificateAuthoritiesTypeEnum {
    PKCS12("pkcs12"),
    PEM("X.509");

    protected String type;

    private CertificateAuthoritiesTypeEnum(String type) {
        this.type = type;
    }

    public String getType() {
        return this.type;
    }
}
