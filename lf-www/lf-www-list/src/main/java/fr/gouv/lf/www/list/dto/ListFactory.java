package fr.gouv.lf.www.list.dto;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import fr.gouv.lf.commons.core.enums.*;
import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.bodmr.Bodmr;
import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.list.*;
import fr.gouv.lf.www.form.*;
import fr.gouv.lf.www.list.dto.bodmr.ListBodmrDTO;
import fr.gouv.lf.www.list.dto.da.ListDocumentAdministratifDTO;
import fr.gouv.lf.www.list.dto.dl.ListDossierDTO;
import fr.gouv.lf.www.list.dto.dl.ListDossierLegislatifDTO;
import fr.gouv.lf.www.list.dto.dl.ListLegislatureDossiersLegislatifsDTO;
import fr.gouv.lf.www.list.dto.dp.ListDebatParlementaireDTO;
import fr.gouv.lf.www.list.dto.qe.ListQuestionsEcritesParlementairesDTO;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.URLBuilder;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureFactory;
import fr.gouv.lf.www.utils.CryptUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class ListFactory {

  private static final Logger LOGGER = LoggerFactory.getLogger(ListFactory.class);

  private ListFactory() {

  }

  public static ResultContainerDTO constructCodeResult(CodeListResponse response,
        SearchCodeForm form) {
      ResultContainerDTO dto = new ResultContainerDTO();
      for (CodeListResult result : response.getResults()) {
        ListResultDTO resultDto = new ListResultDTO();
        resultDto.setId(result.getId());
        resultDto.setCid(result.getCid());
        resultDto.setDateDebut(result.getDateDebut());
        resultDto.setDateFin(result.getDateFin());
        resultDto.setEtat(EtatJuridique.getEnumFromString(result.getEtat()));
        resultDto.setLastUpdate(result.getLastUpdate());
        resultDto.setTitre(result.getTitre());
        resultDto.setFileName(result.getPdfFileName());
        resultDto.setFileSize(result.getPdfFileSize());
        resultDto.setFilePath(result.getPdfFilePath());
        dto.getResults().add(resultDto);
      }
      dto.setTotalResultNumber(response.getTotalResultNumber());

      for (Entry<String, Integer> entry : response.getStates().getValues().entrySet()) {
        DetailFacetteDTO facette = form.getFacettesEtatTextes().getValues()
              .get(EtatJuridique.valueOf(entry.getKey()));
        if (facette != null) {
            facette.setNombre(entry.getValue());
        } else {
            facette = new DetailFacetteDTO();
            facette.setNombre(entry.getValue());
            facette.setLabel(EtatJuridique.valueOf(entry.getKey()).getValue());
            form.getFacettesEtatTextes().getValues().put(entry.getKey(), facette);
        }
      }
      List<Object> entryToRemove = new ArrayList<>();
      for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
            .entrySet()) {
        if (response.getStates().getValues().get(entry.getKey().toString()) == null) {
            entry.getValue().setNombre(0);
            entryToRemove.add(entry.getKey());
        }
      }
      for (Object key : entryToRemove) {
        form.getFacettesEtatTextes().getValues().remove(key);
      }

      int i = 0;
      Map<Object, DetailFacetteDTO> nomsCode = new HashMap<>();
      for (Entry<String, Integer> entry : response.getCodeNames().getValues().entrySet()) {
        DetailFacetteDTO facette = new DetailFacetteDTO();
        facette.setLabel(entry.getKey());
        nomsCode.put(i, facette);
        i++;
      }
      form.getFacettesCodes().setValues(nomsCode);

      return dto;
  }

  public static ResultContainerDTO constructLodaResult(LODAListResponse response,
        SearchLawForm form) {
      ResultContainerDTO dto = new ResultContainerDTO();
      for (LODAListResult result : response.getResults()) {
        ListResultDTO resultDto = new ListResultDTO();
        resultDto.setId(result.getId());
        resultDto.setCid(result.getCid());
        resultDto.setDateDebut(result.getDateDebut());
        resultDto.setDateFin(result.getDateFin());
        resultDto.setEtat(EtatJuridique.getEnumFromString(result.getEtat()));
        resultDto.setLastUpdate(result.getLastUpdate());
        resultDto.setTitre(result.getTitre());
        resultDto.setUrlInitVersion(
              URLBuilder.defineTextUrlForVersion(result.getCid(), Base.JORF, null, new Date(), ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT))));
        resultDto.setUrlCurVersion(
              URLBuilder.defineTextUrlForVersion(result.getCid(), Base.LEGI, "LODA", new Date(), ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT))));
        resultDto.getDossiersLegislatifs().addAll(result.getDossiersLegislatifs());
        dto.getResults().add(resultDto);
      }
      dto.setTotalResultNumber(response.getTotalResultNumber());

      // MAJ de la facette des Etats des textes
      for (Entry<String, Integer> entry : response.getLegalStatus().getValues().entrySet()) {
        DetailFacetteDTO facette = form.getFacettesEtatTextes().getValues()
              .get(EtatJuridique.valueOf(entry.getKey()));
        if (facette != null) {
            facette.setNombre(entry.getValue());
        } else {
            facette = new DetailFacetteDTO();
            facette.setNombre(entry.getValue());
            facette.setLabel(EtatJuridique.valueOf(entry.getKey()).getValue());
            form.getFacettesEtatTextes().getValues().put(entry.getKey(), facette);
        }
      }
      for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
            .entrySet()) {
        if (response.getLegalStatus().getValues().get(entry.getKey().toString()) == null) {
            entry.getValue().setNombre(0);
        }
      }

      // MAJ de la facette des Natures de texte
      for (Entry<String, Integer> entry : response.getNatures().getValues().entrySet()) {
        DetailFacetteDTO facette = form.getFacettesNatures().getValues()
              .get(LODANature.valueOfIgnoreCase(entry.getKey()));
        if (facette != null) {
            facette.setNombre(entry.getValue());
        } else {
            facette = new DetailFacetteDTO();
            facette.setNombre(entry.getValue());
            facette.setLabel(LODANature.valueOfIgnoreCase(entry.getKey()).getValue());
            form.getFacettesNatures().getValues().put(entry.getKey(), facette);
        }
      }
      for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesNatures().getValues()
            .entrySet()) {
        if (response.getNatures().getValues().get(entry.getKey().toString()) == null) {
            entry.getValue().setNombre(0);
        }
      }

      return dto;
  }

  public static ResultContainerDTO constructIDCCResult(ConventionsListResponse response,
        SearchIDCCForm form) {
      ResultContainerDTO dto = new ResultContainerDTO();
      for (ConventionsListResult result : response.getResults()) {
        ListResultDTO resultDto = new ListResultDTO();
        resultDto.setId(result.getId());
        resultDto.setCid(result.getCid());
        resultDto.setEtat(EtatJuridique.getEnumFromString(result.getEtat()));
        resultDto.setTitre(result.getTitre());
        resultDto.setNumIDCC(result.getIdcc());
        resultDto.setFileName(result.getPdfFileName());
        resultDto.setFileSize(result.getPdfFileSize());
        resultDto.setFilePath(result.getPdfFilePath());
    resultDto.setDescriptionFusionHtml(result.getDescriptionFusionHtml());

        if (result.getTitre().startsWith("Convention collective") || result.getTitre().startsWith("Nouvelle convention collective")) {
          resultDto.setUrlCurVersion(URLBuilder.buildURLKaliElemByID(result.getCidConteneur()));
        } else {
          resultDto.setUrlCurVersion(URLBuilder.buildURLKaliElemByID(result.getId()));
        }

        dto.getResults().add(resultDto);
      }

      for (Entry<String, Integer> entry : response.getLegalStatus().getValues().entrySet()) {
        DetailFacetteDTO facette = form.getFacettesEtatTextes().getValues()
              .get(EtatJuridique.valueOf(entry.getKey()));
        if (facette != null) {
            facette.setNombre(entry.getValue());
        } else {
            facette = new DetailFacetteDTO();
            facette.setNombre(entry.getValue());
            facette.setLabel(EtatJuridique.valueOf(entry.getKey()).getValue());
            form.getFacettesEtatTextes().getValues().put(entry.getKey(), facette);
        }
      }

      for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
            .entrySet()) {
        if (response.getLegalStatus().getValues().get(entry.getKey().toString()) == null) {
            entry.getValue().setNombre(0);
        }
      }

      Map<Object, DetailFacetteDTO> motsClefs = Maps.newLinkedHashMap();
      Map<Object, DetailFacetteDTO> motsClefsInitiaux = form.getFacettesMotsCles().getValues();
      for (Entry<String, Integer> entry : response.getMoteCles().getValues().entrySet()) {
        DetailFacetteDTO facette = new DetailFacetteDTO();
        facette.setLabel(entry.getKey());
        facette.setNombre(entry.getValue());
        facette.setCochee(motsClefsInitiaux.get(entry.getKey()) != null);
        motsClefs.put(entry.getKey(), facette);
      }
      form.getFacettesMotsCles().setValues(motsClefs);


      for (Entry<String, Integer> entry : response.getTypeTexte().getValues().entrySet()) {
          DetailFacetteDTO facette = form.getFacetteTexteBase().getValues()
                .get(entry.getKey());
          if (facette != null) {
            facette.setNombre(entry.getValue());
          } else {
            facette = new DetailFacetteDTO();
            facette.setNombre(entry.getValue());
            facette.setLabel(TextesBase.valueOfIgnoreCase(entry.getKey()).getValue());
            form.getFacetteTexteBase().getValues().put(entry.getKey(), facette);
          }
      }


      dto.setTotalResultNumber(response.getTotalResultNumber());

      return dto;
  }

  public static ListLegislatureDossiersLegislatifsDTO constructDossiersLegislatifsResult(
        DossiersLegislatifsListResponse response, DossierLegislatifType type) {

      if (response == null || response.getDossiersLegislatifs() == null) {
        return null;
      }

      ListLegislatureDossiersLegislatifsDTO legislatureDossiersLegislatifs = new ListLegislatureDossiersLegislatifsDTO();

      legislatureDossiersLegislatifs
            .setLegislature(LegislatureFactory.from(response.getLegislature()));

      legislatureDossiersLegislatifs.setType(type);

      legislatureDossiersLegislatifs.setDossiersLegislatifs(response.getDossiersLegislatifs()
            .stream()
            .collect(Collectors.groupingBy(l -> l.getDateCreation().toInstant()
                  .atZone(ZoneId.systemDefault()).toLocalDate().getYear()))
            .entrySet().stream()
            .collect(ImmutableSortedMap
                  .<Entry<Integer, List<DossierLegislatifResult>>, Integer, List<ListDossierLegislatifDTO>>toImmutableSortedMap(
                        Ordering.natural().reverse(), Entry::getKey,
                        e -> e.getValue().stream().map(dl -> {
                          ListDossierLegislatifDTO dossierLegislatif = new ListDossierLegislatifDTO();
                          dossierLegislatif.setId(dl.getId());
                          dossierLegislatif.setTitre(dl.getTitre());
                          dossierLegislatif.setDossiers(dl.getDossiers().stream().map(d -> {
                              ListDossierDTO dossier = new ListDossierDTO();
                              dossier.setIdTexte(d.getIdTexte());
                              dossier.setLibelleTexte(d.getLibelleTexte());
                              return dossier;
                          }).collect(ImmutableList.toImmutableList()));
                          return dossierLegislatif;
                        }).collect(ImmutableList.toImmutableList()))));

      return legislatureDossiersLegislatifs;
  }

  public static ResultContainerDTO constructDocAdminResult(DocsAdminsListResponse listDocAdmin) {
      ResultContainerDTO dto = new ResultContainerDTO();

      for (DocumentAdministratif meta : listDocAdmin.getResults()) {
        ListDocumentAdministratifDTO resultDTO = new ListDocumentAdministratifDTO();
        resultDTO.setTitre("DA n° " + meta.getNumero() + " du "
              + LegifranceDateUtils.formatDate(meta.getDateJO(), "dd MMMM yyyy") + " :");
        resultDTO.setFileName(CryptUtils.encryptSimple(meta.getAttachmentName()));
        resultDTO.setFileSize(meta.getDisplaySize());
        resultDTO.setSousTitre(meta.getTitre().toUpperCase() + " : " + meta.getSousTitre());

        dto.getResults().add(resultDTO);
      }
      dto.setTotalResultNumber(listDocAdmin.getTotalResultNumber());

      return dto;
  }

  /**
   * Methode permettant de calculer et transformer la reponse contenant la liste des debats parlementaires ainsi que des facettes associees (type de publication).
   *
   * @param response Reponse ELasticSearch transformee.
   * @param form Formulaire de recherche (pour MAJ).
   * @return Reponse contenant les debats parlementaires et les facettes.
   */
  public static ResultContainerDTO constructDebatsParlementairesResult(DebatsParlementairesListResponse response, SearchDebatsParlementairesForm form) {
    ResultContainerDTO dto = new ResultContainerDTO();
    Map<Object, DetailFacetteDTO> typesPublications = Maps.newLinkedHashMap();
    List<Debat> debats = response.getResults();
    // Ajout des resultats.
    debats.forEach(debat -> dto.getResults().add(buildSubDebatDto(debat)));

    // Recuperation des donnees de l'aggregation.
    if(response.getTypePublicationFacet() != null && !response.getTypePublicationFacet().getValues().isEmpty()) {
      for (Entry<String, Integer> entry : response.getTypePublicationFacet().getValues().entrySet()) {
        DetailFacetteDTO detailsFacet = form.getFacettesTypePublication().getValues().get(DebatTypePublication.valueOf(entry.getKey()));
        if(detailsFacet != null) {
          detailsFacet.setNombre(entry.getValue());
        } else {
          detailsFacet = new DetailFacetteDTO();
          detailsFacet.setNombre(entry.getValue());
          detailsFacet.setLabel(DebatTypePublication.valueOf(entry.getKey()).getTypePublication());
          typesPublications.put(entry.getKey(), detailsFacet);
        }
      }
      form.getFacettesTypePublication().getValues().putAll(typesPublications);
    }

    // Si aucune correspondance trouvee, valorisation des nombres à 0.
    if (form.getFacettesTypePublication() != null && !form.getFacettesTypePublication().getValues().isEmpty()
        && response.getTypePublicationFacet() != null) {
      for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesTypePublication().getValues().entrySet()) {
        if (response.getTypePublicationFacet().getValues().get(entry.getKey().toString()) == null) {
          entry.getValue().setNombre(0);
        }
      }
    }
    dto.setTotalResultNumber(response.getTotalResultNumber());
    return dto;
  }

  public static ResultContainerBodmrDTO constructBodmrResult(BodmrListResponse response) {
    ResultContainerBodmrDTO dto = new ResultContainerBodmrDTO();

    for (Bodmr meta : response.getResults()) {
      if (meta.getTexts() != null) {
        ListBodmrDTO resultDTO = new ListBodmrDTO();
        resultDTO.setTitre("BODMR n° " + StringUtils.leftPad(meta.getTexts().getNumber(), 2, "0") + " du "
            + LegifranceDateUtils.formatDate(meta.getTexts().getDateBodmr(), "dd MMMM yyyy"));
        resultDTO.setDateBodmr(meta.getTexts().getDateBodmr());
        resultDTO.setAttachmentPdfFile(meta.getTexts().getPdfName());
        resultDTO.setFileSize(meta.getTexts().getDisplaySize());
        resultDTO.setAttachmentPdfFilePath(meta.getTexts().getPathToFile());
        resultDTO.setPdfDownloadId(meta.getTexts().getPdfName().replace(".",""));

        dto.getResults().add(resultDTO);
      }
    }
    dto.setTotalResultNumber(response.getTotalResultNumber());

    return dto;
  }


  /**
   * Methode permettant de construire un DTO ajoute au DTO de resultat.
   *
   * @param debat Debat parlementaire cible.
   * @return Objet {@code ListDebatParlementaireDTO} qui sera ajoute au container DTO.
   */
  private static ListDebatParlementaireDTO buildSubDebatDto(Debat debat) {
    ListDebatParlementaireDTO ldpDto = new ListDebatParlementaireDTO();
    if(debat != null) {
      ldpDto.setTitre(buidTitleDebatParlementaire(debat.getOrigine(), debat.getTypeAssemblee(), debat.getDateSeance()));
      ldpDto.setFileSize(debat.getDisplaySize());
      ldpDto.setFileName(debat.getAttachmentUrl());
      ldpDto.setTypePublication(debat.getTypeAssemblee());
      ldpDto.setPathToFile(debat.getPathToFile());
    }
    return ldpDto;
  }

  /**
   * Methode permettant de contruire le titre des debats parlementaires en fonction de leur origine et de la date de seance.
   *
   * @param origine Origine du debat, pouvant etre :
   * <li>Assemblee Nationale</li>
   * <li>Senat</li>
   * <li>Congres</li>
   * @param dateSeance Date de la seance a calculer au format dd/MM/yyyy.
   * @return Le titre du debat parlementaire.
   */
  private static String buidTitleDebatParlementaire(String origine, String typeAssemblee, Date dateSeance) {
    String title = StringUtils.EMPTY;
    String formatedDate = convertDate(dateSeance);
    if(StringUtils.isNotEmpty(typeAssemblee) && StringUtils.isNotEmpty(formatedDate)) {
      title = typeAssemblee + " du " + formatedDate;
    }
    return title;
  }

  /**
   * Mthode permettant la conversion des dates.
   *
   * @param inputDate Date a convertir.
   * @return Date convertie au format String.
   */
  private static String convertDate(Date inputDate) {
    String computedDate = StringUtils.EMPTY;
    if(inputDate != null) {
      SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
          Date date;
      try {
        date = sdf.parse(inputDate.toString());
        computedDate = new SimpleDateFormat("dd/MM/yyyy").format(date);
      } catch (ParseException e) {
        LOGGER.error("Erreur survenue lors de la conversion de la date {} : ", inputDate);
      }
    }
    return computedDate;
  }

  /** Methode permettant de construire le {@link ResultContainerDTO} utilise par la vue Thymeleaf.
   *
   * @param response Reponse faite suite a la recherche des questions ecrites parlementaires.
   * @param form Formulaire de recherche des questions ecrites parlementaires.
   * @return Le {@link ResultContainerDTO} utilise par la vue Thymeleaf.
   */
  public static ResultContainerDTO constructQuestionsParlementairesResult(
      QuestionsEcritesParlementairesListResponse response, SearchQuestionsEcritesParlementairesForm form, Map<String, String[]> facets) {
    ResultContainerDTO resultContainerDTO = new ResultContainerDTO();

    // Calcul des resultats fournis par la vue Thymeleaf.
    response.getResults().forEach(qe ->  resultContainerDTO.getResults().add(buildSubQeDto(qe)));

    // Recuperation des donnees de l'aggregation.
    if (response.getTypesParlement() != null && !response.getTypesParlement().getValues().isEmpty()) {
      computeFacetteParlementType(response, form, facets);
    }
    // Si aucune correspondance trouvee, valorisation des nombres à 0.
    if (form.getFacetteParlementTypes() != null && !form.getFacetteParlementTypes().getValues().isEmpty()
        && response.getTypesParlement() != null) {
      for (Entry<Object, DetailFacetteDTO> entry : form.getFacetteParlementTypes().getValues().entrySet()) {
        if (response.getTypesParlement().getValues().get(entry.getKey().toString()) == null) {
          entry.getValue().setNombre(0);
        }
      }
    }
    resultContainerDTO.setTotalResultNumber(response.getTotalResultNumber());
    return resultContainerDTO;
  }

  /**
   * Methode permettant de calculer la facette des types de parlements.
   * Le(s) type(s) selectionne(s) par l'utilisateur sera(ont) gardes a selectionne dans la facette.
   *
   * @param response Reponse transformee contenant les questions ecrites parlementaires et les metadonnees associees.
   * @param form Formulaire de recherche des questions ecrites parlementaires.
   */
  private static void computeFacetteParlementType(QuestionsEcritesParlementairesListResponse response, SearchQuestionsEcritesParlementairesForm form, Map<String, String[]> facets) {
    for (Entry<String, Integer> entry : response.getTypesParlement().getValues().entrySet()) {
      String [] d = facets.get(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getField());

      DetailFacetteDTO detailsFacet = form.getFacetteParlementTypes().getValues()
          .get(TypeAssemblee.valueOf(entry.getKey()));
      if (detailsFacet != null && d != null) {
        detailsFacet.setNombre(entry.getValue());
      } else {
        detailsFacet = new DetailFacetteDTO();
        detailsFacet.setNombre(entry.getValue());
        detailsFacet.setLabel(TypeAssemblee.valueOf(entry.getKey()).getValue());
        detailsFacet.setCocheeEnFonctionListeFacettes(entry.getKey(), d, entry.getValue());
      }
      form.getFacetteParlementTypes().getValues().put(entry.getKey(), detailsFacet);
    }
  }

  /**
   * Methode permettant de construire le DTO a partir d'une question ecrite parlementaire
   * issue de la reponse faite par ElasticSearch.
   *
   * @param esQep Question ecrite parlementaire issue de la reponse ElasticSearch.
   * @return Le DTO {@link ListQuestionsEcritesParlementairesDTO} genere.
   * @throws ParseException
   */
  private static ListQuestionsEcritesParlementairesDTO buildSubQeDto(EsQuestionsEcritesParlementaires esQep) {
    ListQuestionsEcritesParlementairesDTO qeDTO = new ListQuestionsEcritesParlementairesDTO();
    Date dateJO = esQep.getDateParution();
    String numJO = esQep.getNumeroParution();
    if (dateJO != null && StringUtils.isNotEmpty(numJO)) {
      String year = numJO.substring(0, 4);
      String truncatedNumJO = numJO.substring(6, numJO.length());
      String formatedDateJO = formatDateJO(dateJO);
      if (StringUtils.isNotEmpty(year) && StringUtils.isNotEmpty(truncatedNumJO)
          && StringUtils.isNotEmpty(formatedDateJO)) {
        qeDTO.setTitre(StringUtils.capitalize("Année " + year + " - N° " + truncatedNumJO + " - " ) + formatedDateJO);
      }
    }
    String source = esQep.getEmetteur();
    if(StringUtils.isNotEmpty(source)) {
      qeDTO.setTypeParlement(computedTypeParlement(source));
    }
    qeDTO.setAttachmentPdfFile(esQep.getPdfName());
    qeDTO.setFileSize(esQep.getDisplaySize());
    qeDTO.setAttachmentPdfFilePath(esQep.getPathToFile());
    return qeDTO;
  }

  /**
   * Methode permettant de retourner le {@link TypeAssemblee} en fonction de la source d'une question ecrite
   * parlementaire cible.
   *
   * @param source Source de la question ecrite parlementaire cible.
   * @return Le {@link TypeAssemblee} correspondant.
   */
  private static String computedTypeParlement(String source) {
    for(TypeAssemblee ta : TypeAssemblee.values()) {
      if(source.equals(ta.name())) {
        return ta.getValue();
      }
    }
    return StringUtils.EMPTY;
  }

  /**
   * Methode permettant de formatter la date de publication d'une question ecrite.
   *
   * @param dateJO Date cible.
   * @return Date formatee au format {@code String}.
   * @throws ParseException
   */
  private static String formatDateJO(Date dateJO) {
    final String ES_DATE_JO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    final String DISPLAY_FORMAT = "EEEEEEEE dd MMMM yyyy";
    SimpleDateFormat sdf = new SimpleDateFormat(ES_DATE_JO_FORMAT, new Locale("fr"));
    sdf.applyPattern(DISPLAY_FORMAT);

    String[] date = sdf.format(dateJO).split(" ", 4);
    StringBuilder dateFormaJO = new StringBuilder();
    for (int str = 0; str < date.length; str++) {
      if(str == 0) {
        dateFormaJO.append(StringUtils.capitalize(date[str]));
      }
      else {
        dateFormaJO.append(" ").append(date[str]);
      }
    }

    return dateFormaJO.toString();
  }

}
