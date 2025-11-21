package fr.gouv.lf.www.list.dto;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ListResultDTO {

  private String id;
  private String cid;
  private EtatJuridique etat;
  private String titre;
  private Date dateDebut;
  private Date dateFin;
  private Date lastUpdate;
  private String urlInitVersion;
  private String urlCurVersion;
  private String numIDCC;
  private String fileName;
  private String fileSize;
  private String filePath;
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();
  private String descriptionFusionHtml;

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

  public EtatJuridique getEtat() {
      return etat;
  }

  public void setEtat(EtatJuridique etat) {
      this.etat = etat;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public Date getLastUpdate() {
      return lastUpdate;
  }

  public void setLastUpdate(Date lastUpdate) {
      this.lastUpdate = lastUpdate;
  }

  public String getEtatStr() {
      return capitalizeFirstLetter(etat.getValue());
  }

  public String getVigorPeriod() {
      StringBuilder builder = new StringBuilder();
      SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();

      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");
      if (dateFin == null || LegifranceDateUtils.getNullValue().equals(dateFin)) {
        builder.append(EtatJuridique.VIGUEUR.getPreposition());
        if (!LegifranceDateUtils.getNullValue().equals(dateDebut)) {
            if (dateDebut.compareTo(new Date()) > 0) {
              builder.append(resourceBundle.getMessage("result.jurisstate.futur", null, null));
            } else {
              builder.append(resourceBundle.getMessage("result.jurisstate.date", null, null));
            }
            builder.append(" ");
            builder.append(sdf.format(dateDebut));
        }
      } else {
        builder.append(EtatJuridique.VIGUEUR.getPreposition());
        builder.append(
              resourceBundle.getMessage("result.jurisstate.datebetween.start", null, null));
        builder.append(" ");
        builder.append(sdf.format(dateDebut));
        builder.append(" ");
        builder.append(resourceBundle.getMessage("result.jurisstate.datebetween.end", null, null));
        builder.append(" ");
        builder.append(sdf.format(dateFin));
      }

      return capitalizeFirstLetter(builder.toString());
  }

  private String capitalizeFirstLetter(String str) {
      if (StringUtils.isBlank(str)) {
        return "";
      }
      return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
  }

  public String getUrlInitVersion() {
      return urlInitVersion;
  }

  public void setUrlInitVersion(String urlInitVersion) {
      this.urlInitVersion = urlInitVersion;
  }

  public String getUrlCurVersion() {
      return urlCurVersion;
  }

  public void setUrlCurVersion(String urlCurVersion) {
      this.urlCurVersion = urlCurVersion;
  }

  public String getNumIDCC() {
      return numIDCC;
  }

  public void setNumIDCC(String numIDCC) {
      this.numIDCC = numIDCC;
  }

  public String getFileName() {
      return fileName;
  }

  public void setFileName(String fileName) {
      this.fileName = fileName;
  }

  public String getFileSize() {
      return fileSize;
  }

  public void setFileSize(String fileSize) {
      this.fileSize = fileSize;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
  }

public String getFilePath() {
  return filePath;
}

public void setFilePath(String filePath) {
  this.filePath = filePath;
}

  public String getDescriptionFusionHtml() {
      return descriptionFusionHtml;
  }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) {
      this.descriptionFusionHtml = descriptionFusionHtml;
  }
}
