package fr.gouv.lf.www.consult.dl.dto;

import java.beans.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.www.consult.dl.util.DossierLegislatifDetailType;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;

public class DossierLegislatifDTO implements Serializable {

  private static final long serialVersionUID = 798159674605173432L;

  private String id;

  private LegislatureDTO legislature;

  private DossierLegislatifType type;

  private String titre;

  private Date dateCreation;

  private Date dateModification;

  private List<DossierLegislatifDossierDTO> dossiers;

  private List<DossierLegislatifDossierDTO> textes;

  private DossierLegislatifEcheancierDTO echeancier;

  private List<DossierLegislatifDetailDTO> details;

  private String exposeMotifs;

  private List<DossierLegislatifNiveauDTO> arborescence = Lists.newArrayList();

  public DossierLegislatifDTO() {
      // nothing to do
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public LegislatureDTO getLegislature() {
      return legislature;
  }

  public void setLegislature(LegislatureDTO legislature) {
      this.legislature = legislature;
  }

  public DossierLegislatifType getType() {
      return type;
  }

  public void setType(DossierLegislatifType type) {
      this.type = type;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Date getDateCreation() {
      return dateCreation;
  }

  public void setDateCreation(Date dateCreation) {
      this.dateCreation = dateCreation;
  }

  public Date getDateModification() {
      return dateModification;
  }

  public void setDateModification(Date dateModification) {
      this.dateModification = dateModification;
  }

  public List<DossierLegislatifDossierDTO> getDossiers() {
      return dossiers;
  }

  public void setDossiers(List<DossierLegislatifDossierDTO> dossiers) {
      this.dossiers = dossiers;
  }

  public List<DossierLegislatifDossierDTO> getTextes() {
      return textes;
  }

  public void setTextes(List<DossierLegislatifDossierDTO> textes) {
      this.textes = textes;
  }

  public DossierLegislatifEcheancierDTO getEcheancier() {
      return echeancier;
  }

  public void setEcheancier(DossierLegislatifEcheancierDTO echeancier) {
      this.echeancier = echeancier;
  }

  public List<DossierLegislatifDetailDTO> getDetails() {
      return details;
  }

  public void setDetails(List<DossierLegislatifDetailDTO> details) {
      this.details = details;
  }

  @Transient
  public DossierLegislatifDetailDTO getDetail(DossierLegislatifDetailType type, String id) {
      if (type == null) {
        return null;
      }

      return getDetails().stream()
            .filter(detail -> (type.equals(detail.getType()) && ((StringUtils.isBlank(id) && StringUtils.isBlank(detail.getId())) || Objects.equals(detail.getId(), id))))
            .findFirst()
            .orElse(null);
  }

  public String getExposeMotifs() {
      return exposeMotifs;
  }

  public void setExposeMotifs(String exposeMotifs) {
      this.exposeMotifs = exposeMotifs;
  }

  public List<DossierLegislatifNiveauDTO> getArborescence() {
      return arborescence;
  }

  public void setArborescence(List<DossierLegislatifNiveauDTO> arborescence) {
      this.arborescence = arborescence;
  }

}
