package fr.gouv.lf.www.consult.dl.dto;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Enums;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Streams;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.commons.impl.model.dl.Arborescence;
import fr.gouv.lf.commons.impl.model.dl.Dossier;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.dl.Lien;
import fr.gouv.lf.commons.impl.model.dl.Niveau;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDossierLegislatifResponse;
import fr.gouv.lf.www.consult.dl.util.DossierLegislatifDetailType;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureFactory;

public class DossierLegislatifFactory {

  private DossierLegislatifFactory() {
      // nothing to do
  }

  public static final DossierLegislatifDTO toDossierLegislatif(ConsultDossierLegislatifResponse response) {
      if (response == null || response.getDossierLegislatif() == null) {
        return null;
      }

      DossierLegislatif dl = response.getDossierLegislatif();

      DossierLegislatifDTO dossierLegislatifDTO = new DossierLegislatifDTO();

      dossierLegislatifDTO.setId(dl.getId());
      dossierLegislatifDTO.setLegislature(LegislatureFactory.from(dl.getLegislature()));
      dossierLegislatifDTO.setType(Enums.getIfPresent(DossierLegislatifType.class, dl.getType()).orNull());
      dossierLegislatifDTO.setTitre(dl.getTitre());
      dossierLegislatifDTO.setDateCreation(dl.getDateCreation());
      dossierLegislatifDTO.setDateModification(dl.getDateDerniereModification());

      dossierLegislatifDTO.setDossiers(
            dl.getDossiers()
                  .stream()
                  .map(DossierLegislatifFactory::toDossierLegislatifDossier)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );

      dossierLegislatifDTO.setTextes(
            dl.getDossiers()
                  .stream()
                  .filter(d -> !StringUtils.isEmpty(d.getIdTexte()) && !StringUtils.isEmpty(d.getLibelleTexte()))
                  .map(DossierLegislatifFactory::toDossierLegislatifDossier)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );

      dossierLegislatifDTO.setDetails(
            Stream.concat(
                  Streams.<Dossier, DossierLegislatifDetailDTO>mapWithIndex(
                        dl.getDossiers()
                              .stream()
                              .filter(d -> StringUtils.isEmpty(d.getIdTexte()) && !StringUtils.isEmpty(d.getLibelleTexte()) && !StringUtils.isEmpty(d.getContenuDossier())),
                        ((d, index) -> DossierLegislatifFactory.toDossierLegislatifDetail(d, index + 1))
                  ),
                  Stream.of(
                        DossierLegislatifFactory.toDossierLegislatifDetailFromExposeMotif(dl.getExposeMotif())
                  )
            )
              .filter(Objects::nonNull)
              .collect(ImmutableList.toImmutableList())
      );

      dossierLegislatifDTO.setExposeMotifs(dl.getExposeMotif());

      dossierLegislatifDTO.setArborescence(toDossierLegislatifArborescence(dl.getArborescence()));

      dossierLegislatifDTO.setEcheancier(toDossierLegislatifDetailFromEcheancier(dl.getEcheancier(), dl.getDateMajEcheancier()));

      return dossierLegislatifDTO;
  }

  public static final List<DossierLegislatifNiveauDTO> toDossierLegislatifArborescence(Arborescence arborescence) {
      List<DossierLegislatifNiveauDTO> arborescenceDTO = Lists.newArrayList();

      DossierLegislatifNiveauDTO niveauDTO = new DossierLegislatifNiveauDTO();
      arborescenceDTO.add(niveauDTO);

      niveauDTO.setLiens(
            arborescence.getLiens()
                  .stream()
                  .map(DossierLegislatifFactory::toDossierLegislatifLien)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );
      niveauDTO.setNiveaux(
            arborescence.getNiveaux()
                  .stream()
                  .map(DossierLegislatifFactory::toDossierLegislatifNiveau)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );

      return arborescenceDTO;
  }

  public static final DossierLegislatifNiveauDTO toDossierLegislatifNiveau(Niveau niveau) {
      DossierLegislatifNiveauDTO niveauDTO = new DossierLegislatifNiveauDTO();

      niveauDTO.setId(niveau.getId());
      niveauDTO.setLibelle(niveau.getLibelle());
      niveauDTO.setLiens(
            niveau.getLiens()
                  .stream()
                  .map(DossierLegislatifFactory::toDossierLegislatifLien)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );
      niveauDTO.setNiveaux(
            niveau.getNiveaux()
                  .stream()
                  .map(DossierLegislatifFactory::toDossierLegislatifNiveau)
                  .filter(Objects::nonNull)
                  .collect(ImmutableList.toImmutableList())
      );

      if (niveauDTO.getLiens().isEmpty() && niveauDTO.getNiveaux().isEmpty()) {
        return null;
      }

      return niveauDTO;
  }

  public static final DossierLegislatifLienDTO toDossierLegislatifLien(Lien lien) {
      DossierLegislatifLienDTO lienDTO = new DossierLegislatifLienDTO();

      lienDTO.setId(lien.getId());
      lienDTO.setLibelle(lien.getLibelle());
      lienDTO.setUrl(lien.getLien());
      lienDTO.setContenu(lien.getData());

      return lienDTO;
  }

  public static final DossierLegislatifDossierDTO toDossierLegislatifDossier(Dossier dossier) {
      if (dossier == null) {
        return null;
      }

      DossierLegislatifDossierDTO dossierDTO = new DossierLegislatifDossierDTO();
      dossierDTO.setId(dossier.getIdTexte());
      dossierDTO.setLibelle(dossier.getLibelleTexte());
      dossierDTO.setContenu(dossier.getContenuDossier());

      return dossierDTO;
  }

  public static final DossierLegislatifDetailDTO toDossierLegislatifDetail(Dossier dossier, Long numDossier) {
      if (dossier == null) {
        return null;
      }

      DossierLegislatifDetailDTO detailDTO = new DossierLegislatifDetailDTO();
      detailDTO.setType(DossierLegislatifDetailType.CONTENU);
      detailDTO.setId(String.valueOf(numDossier));
      detailDTO.setLibelle(dossier.getLibelleTexte());
      detailDTO.setContenu(dossier.getContenuDossier());

      return detailDTO;
  }

  public static final DossierLegislatifDetailDTO toDossierLegislatifDetailFromExposeMotif(String exposeMotif) {
      if (StringUtils.isEmpty(exposeMotif)) {
        return null;
      }

      DossierLegislatifDetailDTO detailDTO = new DossierLegislatifDetailDTO();
      detailDTO.setType(DossierLegislatifDetailType.EXPOSE_MOTIFS);
      detailDTO.setId(null);
      detailDTO.setLibelle("Exposé des motifs");
      detailDTO.setContenu(exposeMotif);

      return detailDTO;
  }

  public static final DossierLegislatifEcheancierDTO toDossierLegislatifDetailFromEcheancier(String echeancier, Date dateMajEcheancier) {
      if (StringUtils.isEmpty(echeancier)) {
        return null;
      }
      DossierLegislatifEcheancierDTO echeancierDTO = new DossierLegislatifEcheancierDTO();
      DossierLegislatifDetailDTO detailDTO = new DossierLegislatifDetailDTO();
      detailDTO.setType(DossierLegislatifDetailType.ECHEANCIER);
      detailDTO.setId(null);
      detailDTO.setLibelle("écheancier");
      detailDTO.setContenu(echeancier);

      echeancierDTO.setDetail(detailDTO);
      echeancierDTO.setDateMajEcheancier(dateMajEcheancier);

      return echeancierDTO;
  }

}
