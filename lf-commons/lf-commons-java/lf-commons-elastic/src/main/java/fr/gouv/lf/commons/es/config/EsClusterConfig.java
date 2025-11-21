package fr.gouv.lf.commons.es.config;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpHost;

public class EsClusterConfig {

  private IClusterKey key;

  private String scheme;

  private int port;

  private String user;

  private String password;
  
  private String[] hosts;
  
  private String caPath;

  private String caPassword;

  private CertificateAuthoritiesTypeEnum caType;

  private boolean validateCertHostname = true;
  
  private boolean trustAllCerts = false;
  
  private boolean sniff = false;

  public EsClusterConfig(IClusterKey key, String scheme, int port, String... hosts) {
      this.key = key;
      this.scheme = scheme;
      this.port = port;
      this.hosts = hosts;
  }

  public IClusterKey getKey() {
      return key;
  }

  public String getScheme() {
      return scheme;
  }

  public int getPort() {
      return port;
  }
  
  public String getUser() {
      return user;
  }

  public void setUser(String user) {
      this.user = user;
  }

  public String getPassword() {
      return password;
  }

  public void setPassword(String password) {
      this.password = password;
  }

  public String[] getHosts() {
      return hosts;
  }

  public HttpHost[] getHttpHosts() {
      List<HttpHost> httpHosts = new ArrayList<>();
      for (String host : hosts) {
        httpHosts.add(new HttpHost(host, port, scheme));
      }
      return httpHosts.toArray(new HttpHost[httpHosts.size()]);
  }

  public String getCaPath() {
      return caPath;
  }

  public void setCaPath(String caPath) {
      this.caPath = caPath;
  }

  public CertificateAuthoritiesTypeEnum getCaType() {
      return caType;
  }

  public void setCaType(CertificateAuthoritiesTypeEnum caType) {
      this.caType = caType;
  }

  public String getCaPassword() {
      return caPassword;
  }

  public void setCaPassword(String caPassword) {
      this.caPassword = caPassword;
  }
  
  public boolean isValidateCertHostname() {
      return validateCertHostname;
  }

  public void setValidateCertHostname(boolean validateCertHostname) {
      this.validateCertHostname = validateCertHostname;
  }
  
  public boolean isTrustAllCerts() {
      return trustAllCerts;
  }

  public void setTrustAllCerts(boolean trustAllCerts) {
      this.trustAllCerts = trustAllCerts;
  }

  public boolean isSniff() {
      return sniff;
  }

  public void setSniff(boolean sniff) {
      this.sniff = sniff;
  }

}
