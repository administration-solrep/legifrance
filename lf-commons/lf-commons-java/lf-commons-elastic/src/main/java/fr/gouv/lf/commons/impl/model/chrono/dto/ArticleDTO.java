package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;

import java.beans.Transient;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant un lien vers un article")
public class ArticleDTO {

  @Schema(example="Code de la santé publique - art. L2211-1 (V)",description="Nom de l'article (concaténation titre texte + num article)")
  private String name;

  @Schema(example="LEGIARTI000006687518",description="Identifiant de l'article")
  private String id;

  @Schema(description="Chronical ID de l'article (Non utilisé)")
  private String cid;

  @Schema(example="LEGITEXT000006072665",description="Identifiant du texte de l'article")
  private String idText;

  @Schema(example="CODE",description="Nature du texte de l'article")
  private TextNature nature;

  @Schema(example="961632000000",description="Date de début de la version de l'article")
  private Date dateDebut;

  @Schema(example="32472144000000",description="Date de fin de la version de l'article")
  private Date dateFin;

  @Schema(description="Liste des modifications sur le texte (Utilisée pour les anciens textes)")
  List<ModificationDTO> modifications = new ArrayList<>();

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

  public List<ModificationDTO> getModifications() {
      return modifications;
  }

  public void setModifications(List<ModificationDTO> modifications) {
      this.modifications = modifications;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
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

  @Transient
  public String constructLink() {
      SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      StringBuilder str = new StringBuilder();
      if (!this.modifications.isEmpty() && !"TRANSFERT".equals(this.modifications.get(0).getType().getType())) {
        if (TextNature.CODE.equals(this.nature)) {
            str.append(TextNature.CODE.getUrlConsultById());
        } else {
            str.append(TextNature.LODA.getUrlConsultById());
        }
        str.append(id);
        if (dateDebut != null) {
            str.append("/").append(formatter.format(dateDebut));
        }
        str.append("#").append(id);
        return str.toString();
      } else {
        if (TextNature.CODE.equals(this.nature)) {
            str.append(TextNature.CODE.getUrlConsultById());
        } else {
            str.append(TextNature.LODA.getUrlConsultById());
        }
        str.append(id);
        if (dateFin != null) {
            Date dateTransfert = new Date(dateFin.getTime()-(1000*60*60*24));
            str.append("/").append(formatter.format(dateTransfert));
        }
        str.append("#").append(id);
        return str.toString();
      }
  }

}
