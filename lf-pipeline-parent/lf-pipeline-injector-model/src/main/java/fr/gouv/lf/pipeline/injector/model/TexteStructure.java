package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;

public class TexteStructure {

  private String id;
  private String cid;
  private String url;
  private String origine;
  private String nature;
  private List<StructureLien> liensTextes = new ArrayList<>();
  private List<StructureVersion> versions = new ArrayList<>();
  private String ancienId;
  private String libelle;

  public String getAncienId() {
    return ancienId;
  }

  public void setAncienId(String ancienId) {
    this.ancienId = ancienId;
  }

public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getUrl() {
      return url;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public List<StructureLien> getLiensTextes() {
      return liensTextes;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public List<StructureVersion> getVersions() {
      return versions;
  }

  public List<StructureLienArticle> getLiensArticles() {
      Predicate<? super StructureLien> isLienArticle = lien -> lien instanceof StructureLienArticle;
      Stream<StructureLien> filteredLiensArticles = liensTextes.stream().filter(isLienArticle);
      Function<? super StructureLien, ? extends StructureLienArticle> casterLienArticle = lien -> (StructureLienArticle) lien;
      Stream<StructureLienArticle> lienArticles = filteredLiensArticles.map(casterLienArticle);
      return lienArticles.collect(Collectors.toList());
  }

  public List<StructureLienSection> getLiensSections() {
      Predicate<? super StructureLien> isLienSection = lien -> lien instanceof StructureLienSection;
      Stream<StructureLien> filteredLiensSections = liensTextes.stream().filter(isLienSection);
      Function<? super StructureLien, ? extends StructureLienSection> casterLienSection = lien -> (StructureLienSection) lien;
      Stream<StructureLienSection> lienSections = filteredLiensSections.map(casterLienSection);
      return lienSections.collect(Collectors.toList());
  }

public String getLibelle() {
  return libelle;
}

public void setLibelle(String libelle) {
  this.libelle = libelle;
}

}
