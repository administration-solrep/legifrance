package fr.gouv.lf.www.search.base;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BannerResponse {

  private Integer all;

  private Integer lawArticleDecree;

  private Integer code;

  private Integer jorf;

  private Integer cnil;

  private Integer kali;

  private Integer juri;
  private Integer cetat;
  private Integer jufi;
  private Integer constit;

  private Integer acco;

  public BannerResponse() {
      all = 0;
      lawArticleDecree = 0;
      code = 0;
      jorf = 0;
      cnil = 0;
      kali = 0;
      juri = 0;
      cetat = 0;
      jufi = 0;
      constit = 0;
      acco=0;
  }

  public Integer getAll() {
      return all;
  }

  public void setAll(Integer all) {
      if (all != null) {
        this.all = all;
      } else {
        this.all = 0;
      }
  }

  public Integer getLawArticleDecree() {
      return lawArticleDecree;
  }

  public void setLawArticleDecree(Integer lawArticleDecree) {
      if (lawArticleDecree != null) {
        this.lawArticleDecree = lawArticleDecree;
      } else {
        this.lawArticleDecree = 0;
      }
  }

  public Integer getCode() {
      return code;
  }

  public void setCode(Integer code) {
      if (code != null) {
        this.code = code;
      } else {
        this.code = 0;
      }
  }

  public Integer getJorf() {
      return jorf;
  }

  public void setJorf(Integer jorf) {
      if (jorf != null) {
        this.jorf = jorf;
      } else {
        this.jorf = 0;
      }
  }

  public Integer getCnil() {
      return cnil;
  }

  public void setCnil(Integer cnil) {
      if (cnil != null) {
        this.cnil = cnil;
      } else {
        this.cnil = 0;
      }
  }

  public Integer getKali() {
      return kali;
  }

  public void setKali(Integer kali) {
      if (kali != null) {
        this.kali = kali;
      } else {
        this.kali = 0;
      }
  }

  public Integer getJuri() {
      return juri;
  }

  public void setJuri(Integer juri) {
      if (juri != null) {
        this.juri = juri;
      } else {
        this.juri = 0;
      }
  }

  public Integer getCetat() {
      return cetat;
  }

  public void setCetat(Integer cetat) {
      if (cetat != null) {
        this.cetat = cetat;
      } else {
        this.cetat = 0;
      }
  }

  public Integer getJufi() {
      return jufi;
  }

  public void setJufi(Integer jufi) {
      if (jufi != null) {
        this.jufi = jufi;
      } else {
        this.jufi = 0;
      }
  }

  public Integer getConstit() {
      return constit;
  }

  public void setConstit(Integer constit) {
      if (constit != null) {
        this.constit = constit;
      } else {
        this.constit = 0;
      }
  }

  public Integer getAcco() {
      return acco;
  }

  public void setAcco(Integer acco) {
      if (acco != null) {
        this.acco = acco;
      } else {
        this.acco = 0;
      }
  }



}
