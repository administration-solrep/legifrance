package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

@Schema(description = "Objet représentant un modificateur")
public class ModificateurDTO {

  @Schema(example="Code de la santé publique - art. L2211-1 (V)",description="Titre du modificateur")
  private String name;

  @Schema(example="LEGIARTI000006687518",description="Identifiant")
  private String id;

  @Schema(description="Identifiant de l'élément parent du modificateur (texte/section ...)")
  private String idParent;

  @Schema(example="LEGITEXT000006072665",description="Identifiant du texte du modificateur")
  private String idText;

  @Schema(example="CODE",description="Nature")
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

  public String getIdParent() {
      return idParent;
  }

  public void setIdParent(String idParent) {
      this.idParent = idParent;
  }

  public String getIdText() {
      return idText;
  }

  public void setIdText(String idText) {
      this.idText = idText;
  }

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

  public String getLink(Date date) {
      SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      StringBuilder str = new StringBuilder();
      if (TextNature.CODE.equals(this.nature)) {
        if (id != null) {
          str.append(TextNature.CODE.getUrlConsultById());
          str.append(id + "/" + formatter.format(date)+ "/");
        }else {
          str.append(TextNature.CODE.getUrl());
            str.append(idText + "/");
            str.append(formatter.format(date) + "/");
        }
      } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
        if (id != null) {
          str.append(TextNature.LODA.getUrlConsultById());
            str.append(id + "/" + formatter.format(date) + "/");
            str.append("#" + id);
        }else {
          str.append(TextNature.LODA.getUrl());
            str.append(idText + "/" + formatter.format(date) + "/");
        }
      } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
        str.append(TextNature.KALI.getUrl());
        str.append(id);

      }
      return str.toString();
  }

}
