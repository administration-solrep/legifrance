package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Réponse à une requête de consultation d'un texte JORF")
public class ConsultJorfResponse extends ConsultTextResponse {

  @Schema(description="Liste des métadonnées des fichiers attachés au document")
  private List<FileMetadata> jorfFileMetadata = new ArrayList<>();

  @Schema(description="Indique si le texte a une version consolidée")
  private Boolean hasLoda;

  @Schema(description="Indique si la requête a remonté un seul pdf")
  private Boolean hasSinglePdf;

  public ConsultJorfResponse() {
    // Pour la sérialisation
  }

  public ConsultJorfResponse(long responseTime, FlatTexteVersion esText) {
    super(responseTime, esText);

    // On construit le nom du fichier à partir des données du texte
    if (getDateParution() != null
      && (getDateParution().after(LegifranceDateUtils.asDate("02/06/2004", "dd/MM/yyyy")) ||
        LegifranceDateUtils.isSameDay(getDateParution(),LegifranceDateUtils.asDate("02/06/2004", "dd/MM/yyyy")))
      && StringUtils.isNotBlank(getNumParution())
      && StringUtils.isNotBlank(getTextNumber())
    ) {
      String numAddition;
      if (getInap()) {
        numAddition = "_c000";
      } else {
        numAddition = "_" + StringUtils.leftPad(getTextNumber(), 4, '0');
      }

      FileMetadata metadata = new FileMetadata();

      metadata.setFileName("joe_" + LegifranceDateUtils.formatDate(getDateParution(), "yyyyMMdd")
        + "_" + getNumParution() + numAddition + ".pdf.sig");

      jorfFileMetadata.add(metadata);
    }

  }

  public List<FileMetadata> getJorfFileMetadata() {
    return jorfFileMetadata;
  }

  public Boolean getHasLoda() {
    return hasLoda;
  }

  public void setHasLoda(Boolean hasLoda) {
    this.hasLoda = hasLoda;
  }

  public Boolean getHasSinglePdf() { return hasSinglePdf; }

  public void setHasSinglePdf(Boolean hasSinglePdf) { this.hasSinglePdf = hasSinglePdf; }

  @Override
  public String toString() {

    String parent = super.toString();

    return "ConsultJorfResponse [jorfFileMetadata=" + jorfFileMetadata + ","+parent+"]";
  }


  @Override
  public void fieldSetter(String field, String value) {

    switch(field) {
      case "titreLong.searchwithstopwords" : this.setTitle(value);
        break;
      case "idEli.search" : this.setEli(value);
        break;
      case "idEliAlias.search" : this.setAlias(value);
        break;
      case "visasHtml" : this.setVisa(value);
        break;
      case "nor.search" : this.setNor(value);
        break;
      case "signatairesHtml" : this.setSigners(value);
        break;
      case "noticeHtml" : this.setNotice(value);
        break;
      case "appellations.suggest" :
        for(String a:this.getAppellations()){
          if(value.contains(a)){
            this.getAppellations().set(this.getAppellations().indexOf(a), value);
          }
        }
        break;
      case "dateTexte" : this.setDateTexte(LegifranceDateUtils.asDate(value));
        break;
      default : break;
    }
  }

}
