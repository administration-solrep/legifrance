package fr.gouv.lf.www.consult.jorf.dto;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.conteneur.Conteneur;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.commons.impl.model.conteneur.LienTxt;
import fr.gouv.lf.commons.impl.model.conteneur.Tms;
import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import fr.gouv.lf.engine.api.model.request.consult.ConsultDateRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.TableRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponseItem;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.consult.jorf.utils.DisplayJorfUtils;
import fr.gouv.lf.www.consult.legi.dto.LODAFactory;
import fr.gouv.lf.www.utils.CryptUtils;

@Component
public class JorfFactory {

  private static final String JORF_TITLE_PATTERN_TO_REPLACE = "(JORF n°)([0-9]*)";
  private static final String JORF_TITLE_REPLACEMENT = "$1 $2";
  private static final String SENS_SOURCE = "source";
  private static final String SENS_CIBLE = "cible";

  public JorfContConsultRequest buildJorfContRequest(Optional<String> year, Optional<String> month,
        Optional<String> day, Optional<String> num, Integer page, Integer pageSize) {

      ConsultDateRequest dateRequest = new ConsultDateRequest();

      if (year.isPresent()) {
        dateRequest.setYear(Integer.parseInt(year.get()));
      }

      if (month.isPresent()) {
        dateRequest.setMonth(Integer.parseInt(month.get()));
      }

      if (day.isPresent()) {
        dateRequest.setDayOfMonth(Integer.parseInt(day.get()));
      }

      JorfContConsultRequest request = new JorfContConsultRequest();
      if (num.isPresent()) {
        request.setNum(num.get());
      }
      if (dateRequest.hasAtrtibuteNonNull()) {
        request.setStart(dateRequest);
      }

      request.setPageNumber(page);
      request.setPageSize(pageSize);

      return request;

  }

  public JorfContConsultRequest buildJorfContRequest(String id, Integer page, Integer pageSize) {

      JorfContConsultRequest request = new JorfContConsultRequest();

      request.setId(id);
      request.setPageNumber(page);
      request.setPageSize(pageSize);

      return request;

  }

  public ContainerListDTO mapJorfCont(GetJorfContResponse response, String externalUrl) {
      ContainerListDTO dto = new ContainerListDTO();
      List<ContainerDTO> jorf = new ArrayList<>();

      for (Conteneur cont : response.getContainers()) {
        jorf.add(mapContainer(cont, externalUrl));

      }

      dto.getLstContainers().addAll(jorf);
      dto.setTotalResult(response.getTotalNbResult());

      return dto;
  }

  public ContainerListDTO mapJosResponse(GetJosResponse response, String externalUrl) {
      ContainerListDTO dto = new ContainerListDTO();
      List<ContainerDTO> jorf = new ArrayList<>();

      for (GetJorfContResponseItem cont : response.getItems()) {
        jorf.add(mapJoContItems(cont, externalUrl));
      }

      dto.getLstContainers().addAll(jorf);
      dto.setTotalResult(response.getTotalNbResult());

      return dto;
  }

  private ContainerDTO mapContainer(Conteneur cont, String externalUrl) {
      ContainerDTO dto = new ContainerDTO();
      if (StringUtils.isNotBlank(cont.getIdEli())) {
        dto.setEli(externalUrl + cont.getIdEli());
      }
      dto.setId(cont.getId());
      dto.setTitle(
            cont.getTitre().replaceAll(JORF_TITLE_PATTERN_TO_REPLACE, JORF_TITLE_REPLACEMENT));
      dto.setPublicationDate(cont.getDatePubli());
      dto.setNum(cont.getNum());

      return dto;

  }

  public static FileDTO buildData(FileMetadata fileMeta, boolean securedByCaptcha) {

      if (StringUtils.isNotBlank(fileMeta.getId())) {
        FileDTO dto = new FileDTO();
        dto.setDisplaySize(fileMeta.getDisplaySize());
        dto.setFileName(fileMeta.getFileName());
        if (securedByCaptcha) {
            dto.setId(CryptUtils.encrypt(fileMeta.getId()));
        } else {
            dto.setId(CryptUtils.encryptSimple(fileMeta.getId()));
        }

        dto.setDatePubli(fileMeta.getDatePubli());
        dto.setOrigine(fileMeta.getOrigine());
        dto.setSecuredByCaptcha(securedByCaptcha);
        dto.setTitle(JorfFileTitleMapper.getLabel(fileMeta.getType(), fileMeta.getDatePubli(),
              fileMeta.getFileName()));
        dto.setType(fileMeta.getType());
        dto.setNum(fileMeta.getNum());
        dto.setSummaryTitle(JorfFileTitleMapper.getSummaryTitle(dto.getType(), dto.getNum(),
              dto.getDatePubli()));

        return dto;
      }
      return null;
  }

  private ContainerDTO mapJoContItems(GetJorfContResponseItem item, String externalUrl) {
      ContainerDTO dto = new ContainerDTO();

      if (item.getJoCont() != null) {
        Conteneur cont = item.getJoCont();
        if (StringUtils.isNotBlank(cont.getIdEli())) {
            dto.setEli(externalUrl + cont.getIdEli());
        }
        dto.setId(cont.getId());
        dto.setTitle(
              cont.getTitre().replaceAll(JORF_TITLE_PATTERN_TO_REPLACE, JORF_TITLE_REPLACEMENT));
        dto.setPublicationDate(cont.getDatePubli());

        dto.setNum(cont.getNum());

        if (cont instanceof FullConteneur && ((FullConteneur) cont).getStructure() != null) {
            FullConteneur fullCont = (FullConteneur) cont;
            dto.getSummary().addAll(mapSummaries(fullCont.getStructure().getTms()));

            // On gère à la main le cas où on a des textes à la racine
            if (fullCont.getStructure().getLiens() != null) {
              if (dto.getSummary().isEmpty()) {
                  dto.getSummary().add(new SummaryTitleDTO());
              }
              dto.getSummary().get(0).getLstTextes()
                    .addAll(mapTexts(fullCont.getStructure().getLiens()));
            }
        }
      }

      if (item.getJoEA() != null) {
        FileMetadata fileMeta = item.getJoEA();
        addCustomIdToDto(fileMeta.getId(), dto);
        dto.setAuthentPDFFile(buildData(fileMeta, false));

        if (dto.getPublicationDate() == null) {
            dto.setPublicationDate(fileMeta.getDatePubli());
        }

      }

      if (item.getJoInap() != null) {
        FileMetadata fileMeta = item.getJoInap();
        addCustomIdToDto(fileMeta.getId(), dto);
        dto.setInapPDFFile(buildData(fileMeta, true));

        if (dto.getPublicationDate() == null) {
            dto.setPublicationDate(item.getJoInap().getDatePubli());
        }
      }

      if (!item.getJosPat().isEmpty()) {

        for (FileMetadata fileMetadata : item.getJosPat()) {
          addCustomIdToDto(fileMetadata.getId(), dto);
            dto.getJosPatPDFFile().add(buildData(fileMetadata, true));
            if (dto.getPublicationDate() == null) {
              dto.setPublicationDate(fileMetadata.getDatePubli());
            }
        }
        dto.setJosPatPDFFileSummaryRepresentation(
              DisplayJorfUtils.getJosPatPDFFileOrderedByType(dto.getJosPatPDFFile()));
        List<FileDTO> filesDTO = dto.getJosPatPDFFileSummaryRepresentation().values().stream()
              .findFirst().orElse(null);
        if (filesDTO != null) {
            FileDTO fileDTO = filesDTO.stream().findFirst().orElse(null);
            if (fileDTO != null) {
              dto.setTitle(fileDTO.getSummaryTitle());
            }
        }
      }

      return dto;

  }

  public List<SummaryTitleDTO> mapSummaries(List<Tms> struct) {
      List<SummaryTitleDTO> lstTitles = new ArrayList<>();

      for (Tms tet : struct) {
        lstTitles.add(mapSummary(tet));
      }

      return lstTitles;

  }

  public SummaryTitleDTO mapSummary(Tms struct) {
      SummaryTitleDTO title = new SummaryTitleDTO();

      title.setLabel(struct.getTitre());
      title.setLevel(struct.getNiv());
      title.setOrder(struct.getOrdre());

      if (struct.getTms() != null) {
        title.getLstSubTitles().addAll(mapSummaries(struct.getTms()));
      }

      if (struct.getLiensTxt() != null) {
        title.getLstTextes().addAll(mapTexts(struct.getLiensTxt()));
      }

      return title;

  }

  public List<TextLightDTO> mapTexts(List<LienTxt> lstText) {
      List<TextLightDTO> lstDto = new ArrayList<>();

      for (LienTxt txt : lstText) {
        lstDto.add(mapText(txt));
      }

      return lstDto;

  }

  public TextLightDTO mapText(LienTxt text) {
      TextLightDTO dto = new TextLightDTO();

      dto.setCid(text.getId());
      dto.setNumber(Optional.ofNullable(text.getNumSequence()).orElse(0L).intValue());
      dto.setTitle(text.getTitre());
      dto.setNature(StringUtils.stripToEmpty(text.getNature()));
      dto.setMinistry(StringUtils.stripToEmpty(text.getEmetteur()));

      return dto;
  }

  public JorfContConsultRequest buildJorfContRequest(DatePeriod period, Integer page,
        Integer pageSize) {
      ConsultDateRequest startDateRequest = new ConsultDateRequest();
      ConsultDateRequest endDateRequest = new ConsultDateRequest();

      if (period != null) {
        Calendar startCal = LegifranceDateUtils.asCalendar(period.getStart());
        startDateRequest.setYear(startCal.get(Calendar.YEAR));
        startDateRequest.setMonth(startCal.get(Calendar.MONTH) + 1);
        startDateRequest.setDayOfMonth(startCal.get(Calendar.DAY_OF_MONTH));

        if (period.getEnd() != null) {
            Calendar endCal = LegifranceDateUtils.asCalendar(period.getEnd());
            endDateRequest.setYear(endCal.get(Calendar.YEAR));
            endDateRequest.setMonth(endCal.get(Calendar.MONTH) + 1);
            endDateRequest.setDayOfMonth(endCal.get(Calendar.DAY_OF_MONTH));
        }
      }

      JorfContConsultRequest request = new JorfContConsultRequest();
      if (startDateRequest.hasAtrtibuteNonNull()) {
        request.setStart(startDateRequest);
      }

      if (endDateRequest.hasAtrtibuteNonNull()) {
        request.setEnd(endDateRequest);
      }

      request.setPageNumber(page);
      request.setPageSize(pageSize);

      return request;

  }

  public TableRequest buildTableRequest(Integer startYear, Integer endYear) {
      TableRequest request = new TableRequest();

      request.setStartYear(startYear);
      request.setEndYear(endYear);

      return request;
  }

  public Map<String, List<TableDTO>> mapTableResponse(GetTableResponse response) {
      Map<String, List<TableDTO>> mapDTO = new TreeMap<>(Collections.reverseOrder());

      for (FileMetadata meta : response.getTables()) {
        String yearPubli = LegifranceDateUtils.formatDate(meta.getDatePubli(), "yyyy");

        if (StringUtils.isNotBlank(meta.getType())) {
            TableDTO table = new TableDTO();

            switch (meta.getType()) {
            case "CORRES":
              table.setLabel("table.corres.label");
              break;
            case "CHRONO":
              table.setLabel("table.chrono.label");
              break;
            case "ANA":
              table.setLabel("table.ana.label");
              break;
            default:
              table.setLabel("");
              break;

            }

            table.setFileId(CryptUtils.encryptSimple(meta.getId()));
            table.setFileSize(meta.getDisplaySize());

            if (StringUtils.isNotBlank(table.getLabel())) {
              if (mapDTO.containsKey(yearPubli)) {
                  mapDTO.get(yearPubli).add(table);
              } else {
                  mapDTO.put(yearPubli, Lists.newArrayList(table));
              }
            }
        }
      }

      return mapDTO;
  }

  public JorfTextDTO buildTextDTO(ConsultJorfResponse displayJorfText, String externalUrl) {

      JorfTextDTO dto = new JorfTextDTO(LODAFactory.buildTextDTO(displayJorfText, externalUrl));

      dto.setResume(displayJorfText.getResume());
      dto.setRectificatif(displayJorfText.getResume());
      dto.setMotsClefs(displayJorfText.getMotsCles());
      dto.setAppellations(displayJorfText.getAppellations());
      dto.setRectificatif(displayJorfText.getRectificatif());
      dto.setObservations(displayJorfText.getObservations());
      dto.setPagePdf(displayJorfText.getPagePdf());
      dto.setDateTexte(displayJorfText.getDateTexte());
      dto.setHasLoda(displayJorfText.getHasLoda());
      dto.setHasSinglePdf(displayJorfText.getHasSinglePdf());
      for (TexteLien lien : displayJorfText.getLiens()) {
        if (("APPLICATION".equals(lien.getTypeLien()) && SENS_SOURCE.equals(lien.getSens()))
              || ("APPLIQUE’".equals(lien.getTypeLien()) && SENS_CIBLE.equals(lien.getSens()))) {
            dto.getAppliques().add(lien);
        } else if (("APPLICATION".equals(lien.getTypeLien()) && SENS_CIBLE.equals(lien.getSens()))
              || ("APPLIQUE’".equals(lien.getTypeLien()) && SENS_SOURCE.equals(lien.getSens()))
              || "TRANSPOSITION".equals(lien.getTypeLien()) && !lien.getTitle().isEmpty()) {
            dto.getTextesTransposition().add(lien);
        } else if ((("MODIFICATION".equals(lien.getTypeLien())
              || "ABROGATION".equals(lien.getTypeLien())) && SENS_CIBLE.equals(lien.getSens()))
              || (("MODIFIE".equals(lien.getTypeLien()) || "ABROGE".equals(lien.getTypeLien()))
                    && SENS_SOURCE.equals(lien.getSens()))) {
            dto.getLiensAnterieurs().add(lien);
        } else if ((("MODIFICATION".equals(lien.getTypeLien())
              || "ABROGATION".equals(lien.getTypeLien())) && SENS_SOURCE.equals(lien.getSens()))
              || (("MODIFIE".equals(lien.getTypeLien()) || "ABROGE".equals(lien.getTypeLien()))
                    && SENS_CIBLE.equals(lien.getSens()))) {
            dto.getLiensPosterieurs().add(lien);
        }
      }

      if (displayJorfText.getJorfFileMetadata() != null
            && !displayJorfText.getJorfFileMetadata().isEmpty()) {

        for (FileMetadata file : displayJorfText.getJorfFileMetadata()) {
            if (file != null) {
              dto.getJorfFile()
                    .add(buildData(file, PdfOrigin.JO_PAT.name().equals(file.getOrigine())
                          || PdfOrigin.JOE_INAP.name().equals(file.getOrigine())));
            }
        }
      }

      return dto;
  }

  /**
   * Methode permettant de completer les champs du DTO selon conditions.
   *
   * @param fileMetadataId ID de la metadonnee associee au CONT.
   * @param dto Objet comportant l'ensemble des donnees.
   */
  private void addCustomIdToDto(String fileMetadataId, ContainerDTO dto) {
    // Creation d'un ID custom afin de pouvoir effectuer le TreeMap dans le JorfController.
    if(StringUtils.isEmpty(dto.getId()) && StringUtils.isNotEmpty(fileMetadataId) &&  dto != null) {
      dto.setId(fileMetadataId);
    }
  }

}
