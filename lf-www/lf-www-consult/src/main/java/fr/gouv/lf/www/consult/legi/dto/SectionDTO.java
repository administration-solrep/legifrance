package fr.gouv.lf.www.consult.legi.dto;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SectionDTO extends SubPartDTO {

  private String title;
  private String commentaire;
  private String renvoi;
  private String renvoiNum;
  private List<SubPartDTO> lstSubParts = new ArrayList<>();
  private String notaHtml;
  private List<String> notaSectionsAafficher = new ArrayList<>();
  private List<String> cidsArboSection = new ArrayList<>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }


  public String getCommentaire() {
    return commentaire;
  }

  public void setCommentaire(String commentaire) {
    this.commentaire = commentaire;
  }

    public String getRenvoi() {
        return renvoi;
    }

    public void setRenvoi(String renvoi) {
        this.renvoi = renvoi;
    }

    public String getRenvoiNum() {
        return renvoiNum;
    }

    public void setRenvoiNum(String renvoiNum) {
        this.renvoiNum = renvoiNum;
    }

    public List<SubPartDTO> getLstSubParts() {
    return lstSubParts;
  }

    public String getNotaHtml() {
        return notaHtml;
    }

    public void setNotaHtml(String notaHtml) {
        this.notaHtml = notaHtml;
    }

    public List<String> getNotaSectionsAafficher() {
        return notaSectionsAafficher;
    }

    public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) {
        this.notaSectionsAafficher = notaSectionsAafficher;
    }

    public List<String> getCidsArboSection() {
        return cidsArboSection;
    }

    public void setCidsArboSection(List<String> cidsArboSection) {
        this.cidsArboSection = cidsArboSection;
    }

    @Override
  public boolean isArticle() {
      return false;
  }

  @Override
  public boolean isSection() {
      return true;
  }

  @Override
  public boolean containsArticle() {
      for (SubPartDTO subPartDTO : lstSubParts) {
        if (subPartDTO.isArticle()) {
            return true;
        }
      }
      return false;
  }

  @Override
  public boolean containsSection() {
      for (SubPartDTO subPartDTO : lstSubParts) {
        if (subPartDTO.isSection()) {
            return true;
        }
      }
      return false;
  }

  public String calculClassePourArbre() {
      String style;
      if (isCurrentlySelected()) {
        style = "item-current";
      } else {
        if (isNoeudCheminSommaire()) {
            style = "opened montrer-noeud";
        } else {
            style = "closed cacher-noeud";
        }

        if (EtatJuridique.ABROGE.toString().equals(getJurisState())) {
            style += " abrogated";
        }
      }
      return style;
  }

  @Override
  public boolean containsArticleWithRecursiveBrowse() {
      if(containsArticle()) {
        return true;
      }
      return lstSubParts.stream().anyMatch(SubPartDTO::containsArticleWithRecursiveBrowse);
  }

  @Override
  public Optional<SubPartDTO> getArticlePrunedTree(String idArticle){

    Optional<SubPartDTO> subTreePruned = lstSubParts.stream()
      .map(part -> part.getArticlePrunedTree(idArticle))
      .filter(part -> part.isPresent())
      .map(part -> part.get())
      .findAny();

    if(!subTreePruned.isPresent()) {
      return Optional.empty();
    }

    SectionDTO mockSubPart = new SectionDTO();
    BeanUtils.copyProperties(this, mockSubPart, "lstSubParts");
    mockSubPart.getLstSubParts().add(subTreePruned.get());

    return Optional.of(mockSubPart);

  }

  public boolean containsSubPart(String subPartId) {
    if(subPartId==null) {
      return false;
    }
    return lstSubParts.stream().anyMatch( subPart -> subPartId.equals(subPart.getId()));
  }

  @Override
  public void setNoeudCheminSommaireDownToArticle(List<SubPartDTO> parentChain, String articleId) {
    parentChain.add(this);
    getLstSubParts().forEach(s -> s.setNoeudCheminSommaireDownToArticle(parentChain, articleId));
    parentChain.remove(this);
  }

}
