package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.conteneur.LienTxt;
import fr.gouv.lf.commons.impl.model.conteneur.Tms;
import fr.gouv.lf.commons.impl.model.kali.KaliCont;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Réponse à une requête de consultation d'une convention collective")
public class ConsultKaliContResponse extends Response implements IFieldManager {
  private static final String SECTION_EXCLUE = ConteneurTypeTexte.TEXTE_EXTENSION.getValue();
  private static final String SECTION_DETAILLEE = ConteneurTypeTexte.TEXTE_BASE.getValue();

  @Schema(description="Identifiant", example="KALICONT000005635384")
  private String id;

  @Schema(description="Titre", example="Convention collective nationale des acteurs du lien social et familial : centres sociaux et socioculturels, associations d'accueil de jeunes enfants, associations de développement social local  du 4 juin 1983.  Etendue par arrêté du 22 janvier 1987 JORF 12 février 1987. (1)")
  private String titre;

  @Schema(description="numéro du texte", example="IDCC 1261")
  private String numeroTexte;

  @Schema(description="Numéro", example="1261")
  private String num;

  @Schema(description="Nature", example="IDCC")
  private String nature;

  @Schema(description="Liste des catégories")
  private List<String> categorisation = new ArrayList<>();

  @Schema(description="Liste des activités professionelles")
  private List<String> activitePro = new ArrayList<>();

  @Schema(description="Liste des conventions collectives")
  private List<ConsultSection> sections = new ArrayList<>();

  @Schema(description="Texte HTML de la description de fusion")
  private String descriptionFusionHtml;

  public ConsultKaliContResponse() {

  }

  public ConsultKaliContResponse(KaliCont conteneur) {
    id = conteneur.getId();
    nature = conteneur.getNature();
    num = conteneur.getNum();
    numeroTexte = conteneur.getNature() + " " + conteneur.getNum();
    titre = conteneur.getTitre();
    categorisation.addAll(conteneur.getActivitePro());
    activitePro.addAll(conteneur.getActivitePro());
    descriptionFusionHtml = conteneur.getDescriptionFusionHtml();
    int ordre = 1;

    if (conteneur.getStructure() != null) {
      for (Tms titreSection : conteneur.getStructure().getTms()) {

        if (!SECTION_EXCLUE.equals(titreSection.getTitre())
          && titreSection.getLiensTxt() != null && !titreSection.getLiensTxt().isEmpty()) {
          ConsultSection section = new ConsultSection();

          if (titreSection.getTitre() != null
            && StringUtils.isNotEmpty(titreSection.getTitre())) {
            section.setTitle(titreSection.getTitre());
          } else {
            section.setTitle("Section sans titre");
          }
          section.setIntOrdre(ordre);
          section.setEtat(EtatJuridique.VIGUEUR.toString());

          ordre++;

          for (LienTxt texte : titreSection.getLiensTxt()) {
            ConsultSection texteSection = new ConsultSection();
            texteSection.setCid(texte.getId());
            texteSection.setId(texte.getId());
            if (texte.getDateModif() != null) {
              texteSection.setDateModif(texte.getDateModif());
            }
            texteSection.setIntOrdre(texte.getOrdre());

            if (texte.getTitre() != null && StringUtils.isNotEmpty(texte.getTitre())) {
              texteSection.setTitle(texte.getTitre());
            } else {
              texteSection.setTitle("Texte sans titre");
            }
            texteSection.setEtat(texte.getEtat());

            section.getSections().add(texteSection);

          }
          sections.add(section);
        }

      }
    }

  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }

  public String getNumeroTexte() {
    return numeroTexte;
  }

  public void setNumeroTexte(String numeroTexte) {
    this.numeroTexte = numeroTexte;
  }

  public List<String> getCategorisation() {
    return categorisation;
  }

  public List<ConsultSection> getSections() {
    return sections;
  }

  @Schema(description="Liste des identifiants des textes de base", example="[\"KALITEXT000005677408\"]")
  public List<String> getTexteBaseId() {
    List<String> lstIds = new ArrayList<>();

    for (ConsultSection section : sections) {
      if (section.getTitle() != null) {
        if (SECTION_DETAILLEE.equals(section.getTitle())) {
          for (ConsultSection texteBase : section.getSections()) {
            lstIds.add(texteBase.getId());
          }
        } else if (section.getTitle().startsWith(SECTION_DETAILLEE)) {
          lstIds.add(section.getId());
        }
      }
    }

    return lstIds;
  }

  public void addTextBaseData(ConsultKaliTextResponse text) {

    sections.removeIf(sect -> SECTION_DETAILLEE.equals(sect.getTitle()));
    ConsultSection texteBaseAsSection = new ConsultSection();
    texteBaseAsSection.setCid(text.getCid());
    texteBaseAsSection.setId(text.getId());
    texteBaseAsSection.setTitle(SECTION_DETAILLEE + " : " + text.getTitle());
    texteBaseAsSection.setEtat(text.getJurisState());
    texteBaseAsSection.getSections().addAll(text.getSections());
    texteBaseAsSection.getArticles().addAll(text.getArticles());
    texteBaseAsSection.setIntOrdre(0);
    sections.addFirst(texteBaseAsSection);

  }

  public String getNum() {
    return num;
  }

  public void setNum(String num) {
    this.num = num;
  }

  public String getNature() {
    return nature;
  }

  public void setNature(String nature) {
    this.nature = nature;
  }

  public List<String> getActivitePro() {
    return activitePro;
  }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }


  @Override
  public void fieldSetter(String field, String value) {
    if (field.equals("titre.searchwithstopwords")) {
      this.setTitre(value);
    }
  }

}
