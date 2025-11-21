package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.beans.Transient;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Schema(description = "Objet définissant la cible d'une modification")
public class CibleChronoDTO {

  @Schema(description = "Nom/titre/numéro de l'élément", example = "1145")
  private String name;

  @Schema(description = "Identifiant unique de l'élément", example = "LEGIARTI000036829833")
  private String id;

  @Schema(description = "Chronical ID de l'élément", example = "LEGIARTI000036829833")
  private String cid;

  @Schema(description = "Identifiant unique du parent de l'élément", example = "LEGISCTA000032008380")
  private String idParent;

  @Schema(description = "Chronical ID du parent de l'élément", example = "LEGISCTA000032008380")
  private String cidParent;

  @Schema(description = "Chronical ID du texte", example = "LEGITEXT000006070721")
  private String cidText;

  @Schema(description = "Sens du Lien", example = "cible")
  private String sens;

  @Schema(description = "Nature/type du texte", example = "CODE")
  private TextNature nature;

  @Schema(description = "Chemin représentant l'arborescence de l'élément dans le texte",
    example = "LEGITEXT000006070721/LEGISCTA000006090271/LEGISCTA000006118032/LEGISCTA000032006712/LEGISCTA000006136341/LEGISCTA000006150237/LEGISCTA000032008378/LEGISCTA000032008380/LEGIARTI000006436355")
  private String path;

  @Schema(description = "Date de début de l'élément", example = "1538352000000")
  private Date dateDebut;

  @Schema(description = "Date de fin de l'élément", example = "1538352000000")
  private Date dateFin;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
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

  public String getIdParent() {
    return idParent;
  }

  public void setIdParent(String idParent) {
    this.idParent = idParent;
  }

  public String getCidText() {
    return cidText;
  }

  public void setCidText(String cidText) {
    this.cidText = cidText;
  }

  public TextNature getNature() {
    return nature;
  }

  public void setNature(TextNature nature) {
    this.nature = nature;
  }

  public String getSens() {
    return sens;
  }

  public void setSens(String sens) {
    this.sens = sens;
  }

  public void setNature(String natureTexte) {
    if ("CODE".equalsIgnoreCase(natureTexte)) {
      this.nature = TextNature.CODE;
    } else {
      if (StringUtils.isNotBlank(getId()) && getId().startsWith("KALI")) {
        this.nature = TextNature.KALI;
      } else {
        this.nature = TextNature.LODA;
      }
    }
  }

  public String constructLink() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    if (TextNature.CODE.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.CODE.getUrlConsultById());
        str.append(id).append("/").append(formatter.format(dateDebut));
      } else {
        if (cidParent != null) {
          str.append(TextNature.CODE.getUrlSection());
          str.append(cidText).append("/").append(cidParent);
        } else {
          str.append(TextNature.CODE.getUrl());
          str.append(cidText);
        }
        str.append("/").append(formatter.format(dateDebut));
      }
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.LODA.getUrlConsultById());
        str.append(id).append("/").append(formatter.format(dateDebut));
        str.append("#").append(id);
      } else {
        str.append(TextNature.LODA.getUrl());
        str.append(cidText).append("/").append(formatter.format(dateDebut));
      }
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);
    }
    return str.toString();
  }

  public String constructLinkTransfert() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    if (TextNature.CODE.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.CODE.getUrlConsultById());
        str.append(id);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      } else {
        if (cidParent != null) {
          str.append(TextNature.CODE.getUrlSection());
          str.append(cidText).append("/").append(cidParent);
        } else {
          str.append(TextNature.CODE.getUrl());
          str.append(cidText);
        }
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      }
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.LODA.getUrlConsultById());
        str.append(id);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
        str.append("#").append(id);
      } else {
        str.append(TextNature.LODA.getUrl());
        str.append(cidText);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      }
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);
    }
    return str.toString();
  }

  public String constructLinkArticle() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    if (TextNature.CODE.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.CODE.getUrlArticle());
        str.append(id).append("/").append(formatter.format(dateDebut));
      } else {
        if (cidParent != null) {
          str.append(TextNature.CODE.getUrlSection());
          str.append(cidText).append("/").append(cidParent);
        } else {
          str.append(TextNature.CODE.getUrl());
          str.append(cidText);
        }
        str.append("/").append(formatter.format(dateDebut));
      }
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.LODA.getUrlArticle());
        str.append(id).append("/").append(formatter.format(dateDebut));
        str.append("#").append(id);
      } else {
        str.append(TextNature.LODA.getUrl());
        str.append(cidText).append("/").append(formatter.format(dateDebut));
      }
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);
    }
    return str.toString();
  }

  public String constructLinkArticleTransfert() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    if (TextNature.CODE.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.CODE.getUrlArticle());
        str.append(id);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      } else {
        if (cidParent != null) {
          str.append(TextNature.CODE.getUrlSection());
          str.append(cidText).append("/").append(cidParent);
        } else {
          str.append(TextNature.CODE.getUrl());
          str.append(cidText);
        }
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      }
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      if (id != null) {
        str.append(TextNature.LODA.getUrlArticle());
        str.append(id);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
        str.append("#").append(id);
      } else {
        str.append(TextNature.LODA.getUrl());
        str.append(cidText);
        Date dateTransfert = new Date(dateFin.getTime() - (1000 * 60 * 60 * 24));
        str.append("/").append(formatter.format(dateTransfert));
      }
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);
    }
    return str.toString();
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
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

  public String getCidParent() {
    return cidParent;
  }

  public void setCidParent(String cidParent) {
    this.cidParent = cidParent;
  }

  @Transient
  public Boolean isEndDateInfinite() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    try {
      return dateFin == null || dateFin.compareTo(formatter.parse("2200-01-01")) > 0;
    } catch (ParseException e) {
      return true;
    }
  }

  @Transient
  public Boolean isStarted() {
    return dateDebut == null || dateDebut.compareTo(new Date()) <= 0;
  }

}
