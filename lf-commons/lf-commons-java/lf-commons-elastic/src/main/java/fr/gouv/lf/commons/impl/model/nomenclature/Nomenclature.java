package fr.gouv.lf.commons.impl.model.nomenclature;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet représentant le détail d'un jurinome")
public class Nomenclature implements IIdentifiable, IMarqueES {

  @Schema(description="id du jurinome")
  private String id;

  @Schema(description="le libelle du jurinome")
  private String libelleNiveau;

  @Schema(description="nuveau du jurinome")
  private int niveau;

  @Schema(description="id du parent du jurinome")
  private String parent;

  @Schema(description="arborescent")
  private String arbo;

  @Schema(description="le libelle de l'arborescence")
  private String libelleArbo;

  @Schema(description="feuille")
  private boolean feuille;

  @Schema(description="id du juritext")
  private String idJuritext;

  @Schema(description="titre du juritext")
  private String titreJuritext;

  @Schema(description="Référence technique permettant d'identifier la date d'injection")
  private String refInjection;

  @Schema(description="Identifiant technique de l'élément injecté")
  private String idTechInjection;

  public String getId() {
      return id;
  }

  public void setId(String idEli) {
      this.id = idEli;
  }

  public String getLibelleNiveau() {
      return libelleNiveau;
  }

  public void setLibelleNiveau(String libelleNiveau) {
      this.libelleNiveau = libelleNiveau;
  }

  public int getNiveau() {
      return niveau;
  }

  public void setNiveau(int niveau) {
      this.niveau = niveau;
  }

  public String getParent() {
      return parent;
  }

  public void setParent(String parent) {
      this.parent = parent;
  }

  public String getArbo() {
      return arbo;
  }

  public void setArbo(String arbo) {
      this.arbo = arbo;
  }

  public String getLibelleArbo() {
      return libelleArbo;
  }

  public void setLibelleArbo(String libelleArbo) {
      this.libelleArbo = libelleArbo;
  }

  public boolean isFeuille() {
      return feuille;
  }

  public void setFeuille(boolean feuille) {
      this.feuille = feuille;
  }

  public String getIdJuritext() {
      return idJuritext;
  }

  public void setIdJuritext(String idJuritext) {
      this.idJuritext = idJuritext;
  }

  public String getTitreJuritext() {
      return titreJuritext;
  }

  public void setTitreJuritext(String titreJuritext) {
      this.titreJuritext = titreJuritext;
  }

  public String getRefInjection() {
      return refInjection;
  }

  public void setRefInjection(String refInjection) {
      this.refInjection = refInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
      this.idTechInjection = idTechInjection;
  }

  public String getIdTechInjection() {
      return idTechInjection;
  }

  public List<String> libelleArboByList(){
      ArrayList<String> array = new ArrayList<>();
      String[] paramArbo = this.getLibelleArbo().split("-");
      for(String param:paramArbo){
        array.add(param.trim());
      }
      return array;
  }

  public String getChaineOfArbo(int index){
      if(index==0) return null;
      StringBuilder arbo = new StringBuilder();
      String[] paramArbo = this.getArbo().split("-");
      if(paramArbo!=null && paramArbo.length>0 && paramArbo.length-1>=index) {
        for (int i = 0; i <= index; i++) {
            arbo.append(paramArbo[i] + ((i == index) ? "" : "-"));
        }
      }else{
        for (int i = 0; i <= paramArbo.length-1; i++) {
            arbo.append(paramArbo[i] + ((i == index) ? "" : "-"));
        }
      }
      return arbo.toString();
  }

}
