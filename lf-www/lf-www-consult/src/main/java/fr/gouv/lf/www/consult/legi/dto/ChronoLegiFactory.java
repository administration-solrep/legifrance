package fr.gouv.lf.www.consult.legi.dto;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.consult.RelatedLinksArticleResponse;

@Service
public class ChronoLegiFactory {

  private RegroupementDTO regroupementPrecedent = null;
  private Boolean okToCompleteRegroupement = false;

  public ChronolegiDTO buildChronoDTO(ChronolegiResponse chronoResponse) {
    ChronolegiDTO chronoDTO = new ChronolegiDTO();
    Date dateDuJour = new Date();
    List<RegroupementDTO> listRegroupements = new ArrayList<>();

    // Réinitialisation des variables
    regroupementPrecedent = null;
    okToCompleteRegroupement = false;

    if (chronoResponse.getRegroupements() != null) {
      // Construction du regroupement pour les versions futures
      RegroupementDTO prochainRegroupement = new RegroupementDTO();
      prochainRegroupement.setTitle("&Agrave; venir");
      DateFormat dateFormatAnnee = new SimpleDateFormat("yyyy");

      // On ajoute le regroupement en premier, Il sera retiré à la fin si nécessaire
      listRegroupements.add(prochainRegroupement);
      for (RegroupementDTO regroupement : chronoResponse.getRegroupements()) {
        // Pour chaque regroupement on en créé un nouveau
        RegroupementDTO newRegroupement = new RegroupementDTO();
        newRegroupement.setTitle(regroupement.getTitle());
        newRegroupement.setDetailLoaded(regroupement.isDetailLoaded());

        // Appel de la méthode qui va ajouter les versions au regroupement "Prochain" si
        // besoin
        gestionProchainRegroupement(dateDuJour, regroupement, prochainRegroupement, newRegroupement, dateFormatAnnee);

        // Appel de la méthode qui va gérer le regroupement de plusieurs années
        concatRegroupement(newRegroupement, listRegroupements);

      }

      // On retire le regroupement "prochainement" si aucune version ne lui a été
      // ajoutée
      if (prochainRegroupement.getVersions().isEmpty()) {
        listRegroupements.remove(0);
      }
    }

    // Ajout de la liste de regroupement finale au DTO
    chronoDTO.setRegroupement(listRegroupements);
    return chronoDTO;
  }

  public ChronolegiDTO buildChronoDTOWithoutRegroupement(ChronolegiResponse chronoResponse) {
    ChronolegiDTO chronoDTO = new ChronolegiDTO();

    // On parcourt les regroupements pour remettre les versions dans l'ordre
    // chronologique
    for (RegroupementDTO regroupement : chronoResponse.getRegroupements()) {
      RegroupementDTO newRegroupement = new RegroupementDTO();
      newRegroupement.setTitle(regroupement.getTitle());
      for (Entry<String, VersionDTO> version : regroupement.getVersions().entrySet()) {
        VersionDTO versionDTO = version.getValue();
        Date dateTrue = null;
        Date dateFalse = null;
        ArticleModificateurDTO firstArticleModif = firstValueOfSortedMap(versionDTO.getArticlesModificateurs());
        ActionChronoDTO firstAction = firstValueOfSortedMap(firstArticleModif.getActions());
//				Mantis 12445
        for (Entry<String, ArticleModificateurDTO> article : versionDTO.getArticlesModificateurs().entrySet()) {
          ArticleModificateurDTO articleDTO = article.getValue();
          Date dateArticle = articleDTO.getDateDebutCible();
          for (Entry<String, ActionChronoDTO> action : articleDTO.getActions().entrySet()) {
            boolean isEndEvent = action.getValue().getAction().getIsEndEvent();
            if (!isEndEvent && (dateFalse == null || (dateArticle != null && dateArticle.after(dateFalse)))) {
              dateFalse = dateArticle;
            } else if (isEndEvent && (dateTrue == null || (dateArticle != null && dateArticle.after(dateTrue)))) {
              dateTrue = dateArticle;
            }
          }
        }
        if (dateFalse != null && dateTrue != null && ((dateFalse.after(dateTrue)
            && Boolean.TRUE.equals(firstAction.getAction().getIsEndEvent()))
            || (dateTrue.after(dateFalse) && Boolean.FALSE.equals(firstAction.getAction().getIsEndEvent())))) {
          VersionDTO newVersion = new VersionDTO();
          SortedMap<String, ArticleModificateurDTO> newArticleModificateur = new TreeMap<>(Collections.reverseOrder());
          newArticleModificateur.putAll(versionDTO.getArticlesModificateurs());
          newVersion.setArticlesModificateurs(newArticleModificateur);
          newVersion.setDateDebut(version.getValue().getDateDebut());
          newVersion.setIsEndVersion(version.getValue().getIsEndVersion());
          newRegroupement.getVersions().put(version.getKey(), newVersion);
        } else {
          versionDTO.setArticlesModificateurs(versionDTO.getArticlesModificateurs().reversed());
          newRegroupement.getVersions().put(version.getKey(), version.getValue());
        }
      }
      chronoDTO.getRegroupement().add(newRegroupement);
    }
    return chronoDTO;
  }

  private void gestionRegroupement(List<RegroupementDTO> listRegroupements, RegroupementDTO newRegroupement) {
    // Si mon regroupement à au moins une version je l'ajoute à la liste finale
    if (!newRegroupement.getVersions().isEmpty()) {
      listRegroupements.add(newRegroupement);
    }

    // Si le regroupement a une seule et unique version alors on le rend éligible à
    // la
    // concaténation avec un autre regroupement
    if (newRegroupement.getVersions().size() == 1) {
      regroupementPrecedent = newRegroupement;
      okToCompleteRegroupement = true;
    } else {
      regroupementPrecedent = null;
      okToCompleteRegroupement = false;
    }
  }

  private void gestionProchainRegroupement(Date dateDuJour, RegroupementDTO regroupement,
                      RegroupementDTO prochainRegroupement, RegroupementDTO newRegroupement, DateFormat dateFormatAnnee) {
    // On récupère l'année courante et l'année du regroupement
    int anneeEnCours = Integer.parseInt(dateFormatAnnee.format(dateDuJour));
    int anneeRegroupement = Integer.parseInt(regroupement.getTitle());

    // Si le regroupement est dans le futur ou en cours
    // on vérifie si les versions doivent aller dans le regroupement "prochainement"
    if (anneeRegroupement >= anneeEnCours) {
      for (Entry<String, VersionDTO> version : regroupement.getVersions().entrySet()) {
        // Si la version est dans le futur par rapport à aujourd'hui on l'ajoute au
        // regroupement
        // "prochainement"
        if (version.getValue().getDateDebut().compareTo(dateDuJour) > 0) {

          prochainRegroupement.getVersions().put(version.getKey(), version.getValue());
          if (!version.getValue().getArticlesModificateurs().isEmpty()) {
            prochainRegroupement.setDetailLoaded(true);
          }
        } else {

          newRegroupement.getVersions().put(version.getKey(), version.getValue());
        }
      }
    } else {
      // Si les regroupements sont dans le passé on ajoute simplement les versions à
      // notre
      // nouveau regroupement créé
      for (Entry<String, VersionDTO> version : regroupement.getVersions().entrySet()) {
        newRegroupement.getVersions().put(version.getKey(), version.getValue());
      }
    }
  }

  private void concatRegroupement(RegroupementDTO newRegroupement, List<RegroupementDTO> listRegroupements) {

    // On vérifie qu'il existe un regroupement précédent et qu'il contient pas plus
    // de 5 versions
    // = 5 années
    if (regroupementPrecedent != null && regroupementPrecedent.getVersions().size() < 5) {
      // Si le nouveau regroupement a une seule version et que le regroupement est
      // possible
      // On fait le regroupement des années
      int anneeNew = Integer.parseInt(newRegroupement.getTitle());
      int anneeRegroupement = regroupementPrecedent.getTitle().length() > 4
          ? Integer.parseInt(regroupementPrecedent.getTitle().substring(0, 4))
          : Integer.parseInt(regroupementPrecedent.getTitle());

      if (newRegroupement.getVersions().size() == 1 && okToCompleteRegroupement
          && anneeNew == anneeRegroupement - 1
          && newRegroupement.isDetailLoaded() == regroupementPrecedent.isDetailLoaded()) {

        // On ajoute la version au regroupement
        regroupementPrecedent.getVersions().putAll(newRegroupement.getVersions());

        String title;
        // On modifie le titre du regroupement en ajoutant la nouvelle année au début
        if (regroupementPrecedent.getTitle().length() > 4) {
          title = regroupementPrecedent.getTitle().substring(7, 11);
        } else {
          title = regroupementPrecedent.getTitle();
        }
        title = newRegroupement.getTitle() + "..." + title;
        regroupementPrecedent.setTitle(title);
      } else {
        // Si on ajoute pas à l'ancien regroupement on appel la méthode d'ajout à la
        // liste
        // principale
        gestionRegroupement(listRegroupements, newRegroupement);
      }
    } else {
      // Si on ajoute pas à l'ancien regroupement on appel la méthode d'ajout à la
      // liste
      // principale
      gestionRegroupement(listRegroupements, newRegroupement);
    }
  }

  public List<SectionRevisionDTO> buildSections(List<ArticleDTO> list) {
    List<SectionRevisionDTO> listSections = new ArrayList<>();
    if (list != null) {
      for (ArticleDTO article : list) {
        SectionRevisionDTO section = new SectionRevisionDTO();
        section.setArticle(article);
        listSections.add(section);
      }
    }
    return listSections;
  }

  public LiensRelatifsArticleDTO buildRelatedLinks(RelatedLinksArticleResponse response) {
    LiensRelatifsArticleDTO dto = new LiensRelatifsArticleDTO();

    dto.setCite(response.getLiensCite());
    dto.setCitePar(response.getLiensCitePar());

    return dto;
  }

  /**
   * Elague les branches contenant les version 1.0 et initiales du chronoLEGI d'un
   * texte
   *
   * @param chronoResponse
   * @return
   */
  public ChronolegiDTO buildChronoElaguePrTexteDTO(ChronolegiResponse chronoResponse) {
    ChronolegiDTO chronoLEGIAElaguer = buildChronoDTO(chronoResponse);

    Date datePublication = chronoResponse.getDatePublication();
    for (RegroupementDTO regroupement : chronoLEGIAElaguer.getRegroupement()) {
      for (Map.Entry<String, VersionDTO> versionEntry : regroupement.getVersions().entrySet()) {
        VersionDTO version = versionEntry.getValue();
        // On fait la liste des modificateurs à supprimer dans un premier temps
        List<String> listeModificateursASupprimer = new ArrayList<>();
        for (Map.Entry<String, ArticleModificateurDTO> modificateurEntry : version.getArticlesModificateurs()
            .entrySet()) {
          ArticleModificateurDTO modificateurDTO = modificateurEntry.getValue();
          if (isBrancheV1ASupprimer(modificateurDTO, datePublication)) {
            listeModificateursASupprimer.add(modificateurEntry.getKey());
          }
        }

        // On supprime les branches des modificateurs dans un second
        for (String modificateurASupprimer : listeModificateursASupprimer) {
          version.getArticlesModificateurs().remove(modificateurASupprimer);
        }
      }
    }

    return chronoLEGIAElaguer;
  }

  /**
   * Indique si c'est une branche à élaguer dans le cadre des versions initiales
   * de chronoLEGI
   *
   * @param modificateurDTO
   * @return
   */
  private boolean isBrancheV1ASupprimer(ArticleModificateurDTO modificateurDTO, Date datePublication) {
    String id = modificateurDTO.getId();
    ActionChronoDTO action = modificateurDTO.getActions().get(ModificationType.VERSEMENT.getType());

    if (datePublication != null) {
      Calendar dateDebuText = Calendar.getInstance();
      dateDebuText.setTime(datePublication);

      // Ajoute un jour à la date de publication pour avoir la date de début réelle
      dateDebuText.add(Calendar.DATE, 1);

      return ((action != null) && (id != null) && (id.startsWith("JORF")) && (!id.startsWith("JORFTEXT"))
          && modificateurDTO.getDateDebutCible().getTime() <= dateDebuText.getTimeInMillis());
    } else {
      return ((action != null) && (id != null) && (id.startsWith("JORF")) && (!id.startsWith("JORFTEXT")));
    }

  }

  private <K, V> V firstValueOfSortedMap(SortedMap<K, V> map) {
    return map.get(map.firstKey());
  }

}
