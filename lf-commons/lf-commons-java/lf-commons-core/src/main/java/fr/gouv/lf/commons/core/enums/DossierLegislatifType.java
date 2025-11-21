package fr.gouv.lf.commons.core.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;

public enum DossierLegislatifType {

  LOI_PUBLIEE(DossierLegislatifCategorie.TEXTES_PUBLIES, "Lois", "Lois publiées"),
  ORDONNANCE_PUBLIEE(DossierLegislatifCategorie.TEXTES_PUBLIES, "Ordonnances", "Ordonnances"),
  PROJET_LOI(DossierLegislatifCategorie.TEXTES_EN_PREPARATION, "Projets de lois", "Projets de lois"),
  PROPOSITION_LOI(DossierLegislatifCategorie.TEXTES_EN_PREPARATION, "Propositions de lois", "Propositions de lois");

  private final DossierLegislatifCategorie categorie;

  private final String listeLibelle;

  private final String listeLibelleCategorie;

  private DossierLegislatifType(DossierLegislatifCategorie categorie, String listeLibelle, String listeLibelleCategorie) {
      this.categorie = categorie;
      this.listeLibelle = listeLibelle;
      this.listeLibelleCategorie = listeLibelleCategorie;
  }

  public DossierLegislatifCategorie getCategorie() {
      return categorie;
  }

  public String getListeLibelle() {
      return listeLibelle;
  }

  public String getListeLibelleCategorie() {
      return listeLibelleCategorie;
  }

  public static Map<DossierLegislatifCategorie, List<DossierLegislatifType>> getCategoriesTypes() {
      return Arrays.stream(values())
            .collect(
                  Collectors.collectingAndThen(
                    Collectors.groupingBy(
                          DossierLegislatifType::getCategorie,
                          ImmutableList.<DossierLegislatifType>toImmutableList()
                    ),
                    (m -> ImmutableSortedMap.<DossierLegislatifCategorie, List<DossierLegislatifType>>naturalOrder().putAll(m).build())
                )
            );
  }

  public static List<DossierLegislatifType> list(DossierLegislatifCategorie categorie) {
      if (categorie == null) {
        return ImmutableList.of();
      }
      return Arrays.stream(values())
            .filter(type -> categorie.equals(type.getCategorie()))
            .collect(ImmutableList.toImmutableList());
  }

}
