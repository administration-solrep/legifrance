package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

@Schema(description = "Objet représentant un lien vers un autre élément")
public class LiensRelatifsDTO {

  @Schema(example = "Code du travail - art. L5143-1 (V)", description = "Nom de l'élément lié")
  private String name;

  @Schema(example = "LEGIARTI000033012294", description = "Identifiant de l'élément lié")
  private String id;

  @Schema(description = "Chronical ID du parent de l'élément lié. (Renseigné si besoin pour créer le lien vers l'élément)")
  private String cidParent;

  @Schema(example = "JORFTEXT000000869867", description = "Chronical ID du texte de l'élément lié")
  private String cidText;

  @Schema(example = "1470787200000", description = "Date pour création du lien")
  private Date dateVigeur;

  @Schema(example = "CODE", description = "Nature de texte de l'élément lié")
  private TextNature nature;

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

  public String getCidParent() {
    return cidParent;
  }

  public void setCidParent(String cidParent) {
    this.cidParent = cidParent;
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

  public String constructLink() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();

    if (TextNature.CODE.equals(this.nature)) {
      str.append(TextNature.CODE.getUrlConsultById());
    } else if (TextNature.JORFCONT.equals(this.nature)) {
      str.append(TextNature.JORFCONT.getUrlConsultById());
    } else if (TextNature.KALI.equals(this.nature)) {
      str.append(TextNature.KALI.getUrlArticle());
      str.append(id);
      return str.toString();
    } else {
      str.append(TextNature.LODA.getUrlConsultById());
    }

    str.append(id);

    if (TextNature.CODE.equals(this.nature)) {
      if (dateVigeur != null) {
        str.append("/").append(formatter.format(new Date()));
      }
      str.append("#").append(id);
    }
    else if (!TextNature.JORFCONT.equals(this.nature)) {
      String dateVig = null;
      if (dateVigeur != null) {
        dateVig = formatter.format(dateVigeur);
        if (StringUtils.isNotEmpty(dateVig) && !dateVig.startsWith("2999")) {
          str.append("/").append(dateVig);
        }
      }
      str.append("#").append(id);
    }
    return str.toString();
  }

  public Date getDateVigeur() {
    return dateVigeur;
  }

  public void setDateVigeur(Date dateVigeur) {
    this.dateVigeur = dateVigeur;
  }

}
