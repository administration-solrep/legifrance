package fr.gouv.lf.www.consult.legi.dto;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;

import com.google.common.collect.Iterables;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.engine.api.model.response.consult.ConsultArticle;
import fr.gouv.lf.engine.api.model.response.consult.ConsultSection;
import fr.gouv.lf.engine.api.model.response.consult.ConsultSubPart;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.URLBuilder;

public class LODAFactory {

  private static final String EMPTY_PARAPH = "<p></p>";

  public static TextDTO buildTextDTO(ConsultTextResponse engineText, String externalUrl) {
      TextDTO resText = new TextDTO();
      String textId = engineText.getId();
      String textAlias = engineText.getAlias();
      String textEli = engineText.getEli();
      String textJorfText = engineText.getJorfText();
      String datePubli = LegifranceDateUtils.getDate(engineText.getDateParution(), "yyyy/MM/dd");
      String textJurisState = engineText.getJurisState();
      String textNor = engineText.getNor();
      String textTitle = engineText.getTitle();
      String textVisa = engineText.getVisa();
      List<String> appellations = engineText.getAppellations();
      String jurisDate = StringUtils.EMPTY;
      String modifDate = StringUtils.EMPTY;
      if( engineText.getJurisDate() != null || engineText.getModifDate() != null) {
        DateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);
        jurisDate = extractDisplayDateOrWarn(engineText.getJurisDate(), dateFormat);
        modifDate = extractDisplayDateOrWarn(engineText.getModifDate(), dateFormat);
      }

      resText.setDereferenced(engineText.isDereferenced());
      resText.setId(textId);
      resText.setCid(engineText.getCid());

      if (StringUtils.isNotBlank(textAlias) && StringUtils.isNotBlank(externalUrl)) {
        resText.setAlias(externalUrl + textAlias);
      }

      if (StringUtils.isNotBlank(textEli) && StringUtils.isNotBlank(externalUrl)) {
        resText.setEli(externalUrl + textEli);
      }
      resText.setJorfText(textJorfText);
      if (StringUtils.isNotBlank(engineText.getNumParution())) {

        String textJorfUrl = "/jorf/jo/" + datePubli + "/" + engineText.getNumParution();
        resText.setJorfUrl(textJorfUrl);
      } else if (StringUtils.isNotBlank(engineText.getIdConteneur())) {
        resText.setJorfUrl("/jorf/jo/id/" + engineText.getIdConteneur());
      } else {
        resText.setJorfUrl("");
      }
      if (StringUtils.isNotBlank(engineText.getId()) && engineText.getId().startsWith("JORF")) {
        textJurisState = EtatJuridique.INITIALE.getValue();
      }

      DateFormat sdf = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      resText.setUrlInitVersion(URLBuilder.defineTextUrlForVersion(
          engineText.getCid(), Base.JORF, null, new Date(), sdf));
      resText.setJurisState(textJurisState);
      resText.setNor(textNor);
      resText.setTitle(textTitle);
      resText.setInap(engineText.getInap());
      resText.setVisa(textVisa);
      resText.setAppellations(appellations);
      resText.setJurisDate(jurisDate);
      resText.setModifDate(modifDate);
      resText.setSigners(engineText.getSigners());
      resText.setPrepWork(engineText.getPrepWork());
      resText.setNotice(engineText.getNotice());
      resText.setTextNumber(engineText.getTextNumber());
      resText.setPubDate(engineText.getDateParution());
      resText.setTextAbroge(engineText.isTextAbroge());
      resText.setNature(engineText.getNature());
      resText.setDateDebutVersion(engineText.getDateDebutVersion());
      resText.setDateFinVersion(engineText.getDateFinVersion());
      if (StringUtils.isNotBlank(engineText.getNota())
            && !EMPTY_PARAPH.equalsIgnoreCase(engineText.getNota())) {
        resText.setNota(engineText.getNota());
      }
      Set<ConsultSubPart> engineSubParts = engineText.getSubParts();
      List<SubPartDTO> subPartsDTO = buildListSubPartsDTO(engineSubParts, 1, sdf, null);
      resText.getLstSubParts().addAll(subPartsDTO);

      resText.getDossiersLegislatifs().addAll(engineText.getDossiersLegislatifs());

      // Valorisation des informations d'un eventuel PDF associe.
    if (StringUtils.isNotEmpty(engineText.getFileName()) && StringUtils.isNotEmpty(engineText.getFilePath())
        && StringUtils.isNotEmpty(engineText.getFileSize())) {
      resText.setAttachmentName(engineText.getFileName());
      resText.setAttachmentPath(engineText.getFilePath());
      resText.setAttachmentSize(engineText.getFileSize());
      }

      return resText;
  }

  private static List<SubPartDTO> buildListSubPartsDTO(Set<ConsultSubPart> subParts, int level, DateFormat dateFormat, String idSectionParent) {
      ArrayList<SubPartDTO> resPartsDTO = new ArrayList<>();

      for (ConsultSubPart subPart : subParts) {
        if (subPart instanceof ConsultSection) {
            resPartsDTO.add(buildSectionDTO((ConsultSection) subPart, level, dateFormat, idSectionParent));
        } else if (subPart instanceof ConsultArticle) {
            resPartsDTO.add(buildArticleDTO((ConsultArticle) subPart, level + 1, dateFormat));
        }
      }

      return resPartsDTO;
  }

  public static SectionDTO buildSectionDTO(ConsultSection section, int level, DateFormat dateFormat, String idSectionParent) {
      SectionDTO dto = new SectionDTO();

      dto.setId(section.getId());
      dto.setCid(section.getCid());
      dto.setLevel(level);
      dto.setJurisState(section.getEtat());
      dto.setAbrogated(EtatJuridique.getEnumFromString(section.getEtat()).isEtatFin());
      dto.setCurrentlySelected(section.isSectionConsultee());
      dto.setIdSectionParent(idSectionParent);

      dto.setDateDebut(section.getDateDebut());
      dto.setDateFin(section.getDateFin());

      List<String> articleNums = section.getArticlesEnVigueurNums();
      String minNum = Iterables.getFirst(articleNums, StringUtils.EMPTY);
      String maxNum = Iterables.getLast(articleNums, StringUtils.EMPTY);
      String title = section.getTitle();

      if (!minNum.equals(maxNum)) {
        title += " (Article" +  (StringUtils.EMPTY.equals(minNum) ? " non numéroté" : "s " + minNum);
        title += " à " + (StringUtils.EMPTY.equals(minNum) ? "article " : StringUtils.EMPTY);
        title += (StringUtils.EMPTY.equals(maxNum) ? " article non numéroté" : maxNum) + ")";
      } else if (!StringUtils.EMPTY.equals(minNum)) {
        title += " (Article " +  minNum + ")";
      }
      dto.setTitle(title);
      dto.setCommentaire(section.getCommentaire());
      Set<ConsultSubPart> sectionSubParts = section.getSubParts();
      dto.getLstSubParts().addAll(buildListSubPartsDTO(sectionSubParts, level + 1, dateFormat, section.getId()));

      return dto;
  }

  // TODO Refactor pour supprimer si unitilisé
  public static List<ArticleDTO> buildListArticleDTO(Set<ConsultArticle> listArticles, int level) {
      List<ArticleDTO> lstRetour = new ArrayList<>();

      for (ConsultArticle article : listArticles) {
        lstRetour.add(buildArticleDTO(article, level, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      }

      return lstRetour;
  }

  public static ArticleDTO buildArticleDTO(ConsultArticle article, int level, DateFormat dateFormat) {
      ArticleDTO dto = new ArticleDTO();

      dto.setVersionLabel(article.getVersionLabel());
      dto.setContent(article.getContent());
      dto.setId(article.getId());
      dto.setCid(article.getCid());
      dto.setNum(article.getNum());
      dto.setPath(article.getPath());
      dto.setPathTitle(article.getPathTitle());
      dto.setLevel(level);
      dto.setComporteLiens(article.isComporteLiens());
      dto.setComporteLiensSP(article.isComporteLiensSP());
      dto.setJurisState(article.getEtat());
      dto.setAbrogated(EtatJuridique.getEnumFromString(article.getEtat()).isEtatFin());
      dto.setMultipleVersions(article.isMultipleVersions());
      if (StringUtils.isNotBlank(article.getNota())
            && StringUtils.isNotBlank(Jsoup.parse(article.getNota()).text())) {
        dto.setNota(article.getNota().replaceAll(EMPTY_PARAPH, "<br/>"));
        dto.setNota(StringUtils.stripToNull(dto.getNota()));
      }

      dto.setDateDebut(article.getDateDebut());
      dto.setDateFin(article.getDateFin());

      if (StringUtils.isNotBlank(article.getType())
            && "ENTIEREMENT_MODIF".equals(article.getType())) {
        dto.setFullyModificator(true);
      }

      if (article.getArticleVersion() != null
            && !article.getArticleVersion().equalsIgnoreCase("initiale")) {

        List<LienModificationDTO> lstLiensDto = buildListLienModification(
              article.getLstLienModification(), article.getModificatorDate(), false, dateFormat);
        dto.getLstLiensModif().addAll(lstLiensDto);

        List<LienModificationDTO> lstLiensDtoModifPar = buildListLienModificationOnFilteredModifLink(
                article.getLstLienModification(), article.getModificatorDate(), true, dateFormat);
        dto.getLstLiensModifPar().addAll(lstLiensDtoModifPar);
      }

      return dto;
  }

  private static List<LienModification> buildListLienModificationFilter() {
      List<LienModification> lstSelectedLinks = new ArrayList<>();
      String source = "source";
      String cible = "cible";

      lstSelectedLinks.add(createEmptyLink(source, "ABROGATION"));
      lstSelectedLinks.add(createEmptyLink(cible, "ABROGE"));
      lstSelectedLinks.add(createEmptyLink(source, "ANNULATION"));
      lstSelectedLinks.add(createEmptyLink(cible, "ANNULE"));
      lstSelectedLinks.add(createEmptyLink(source, "TRANSFERT"));
      lstSelectedLinks.add(createEmptyLink(cible, "TRANSFERE"));
      lstSelectedLinks.add(createEmptyLink(source, "PEREMPTION"));
      lstSelectedLinks.add(createEmptyLink(cible, "PERIME"));
      lstSelectedLinks.add(createEmptyLink(source, "CREATION"));
      lstSelectedLinks.add(createEmptyLink(cible, "CREE"));
      lstSelectedLinks.add(createEmptyLink(source, "MODIFICATION"));
      lstSelectedLinks.add(createEmptyLink(cible, "MODIFIE"));

      return lstSelectedLinks;
  }

  private static LienModification createEmptyLink(String direction, String modifType) {
      LienModification link = new LienModification();
      link.setLinkOrientation(direction);
      link.setLinkType(modifType);
      return link;
  }

  private static boolean isLienModificationValide(LienModification lienTest,
        List<LienModification> validateurs) {
      return validateurs.stream()
            .anyMatch(valid -> valid.getLinkOrientation().equals(lienTest.getLinkOrientation())
                  && valid.getLinkType().equals(lienTest.getLinkType()));
  }

  public static List<LienModificationDTO> buildListLienModificationOnFilteredModifLink(
          List<LienModification> lstLiens, Date modificatorDate, boolean sens, DateFormat dateFormat) {

      Comparator<LienModification> comparator = Comparator.comparing(
              LienModification::getDatePubliTexte,
              Comparator.nullsFirst(Comparator.naturalOrder()));

      List<LienModification> filteredModifLinks = lstLiens.stream()
              .filter(l -> isLienModificationValide(l, buildListLienModificationFilter()))
              .sorted(comparator.reversed()).collect(Collectors.toList());

      return buildListLienModification(filteredModifLinks, modificatorDate, sens, dateFormat);

  }

  public static List<LienModificationDTO> buildListLienModification(
        List<LienModification> lstLiens, Date modificatorDate, boolean sens, DateFormat dateFormat) {
      List<LienModificationDTO> lstDto = new ArrayList<>();

      for (LienModification lien : lstLiens) {
        LienModificationDTO dtoLien = new LienModificationDTO();

        // Si le textCid est différent de l'id on va chercher dans LEGI sinon on va chercher dans
        // JORF
        if (!lien.getArticleId().equals(lien.getTextCid())) {
            if (lien.getDateDebutCible() != null) {
              dtoLien.setUrl(URLBuilder.buildURLLEGIByIDetDate(lien.getArticleId(),
                    lien.getDateDebutCible(), lien.getNatureText(), dateFormat));
            } else if (modificatorDate != null) {
              dtoLien.setUrl(URLBuilder.buildURLLEGIByIDetDate(lien.getArticleId(),
                    modificatorDate, lien.getNatureText(), dateFormat));
            }
        } else {
            dtoLien.setUrl(URLBuilder.buildURLJORFByID(lien.getTextCid()));
        }
        dtoLien.setLinkTitle(lien.getTextTitle());
        if (StringUtils.isNotBlank(lien.getLinkType())) {
            if (sens) {
              try {
                  dtoLien.setModifType(ModificationType.getTypePeuImporteSens(lien.getLinkType())
                        .getActionTextInverse());
              } catch (IllegalArgumentException e) { // Just in case
                  dtoLien.setModifType(
                        StringUtils.capitalize(lien.getLinkType().toLowerCase(Locale.ROOT)));
              }
            } else {
              try {
                  dtoLien.setModifType(ModificationType.getTypePeuImporteSens(lien.getLinkType())
                        .getActionArticleModificateur());
              } catch (IllegalArgumentException e) { // Just in case
                  dtoLien.setModifType(
                        StringUtils.capitalize(lien.getLinkType().toLowerCase(Locale.ROOT)));
              }
            }
        }
        lstDto.add(dtoLien);
      }

      return lstDto;
  }

  private static String extractDisplayDateOrWarn(Date textDate, DateFormat formatDateLongue) {
      String displayDate = StringUtils.EMPTY;
      if (textDate != null) {
        displayDate = formatDateLongue.format(textDate);
      }
      return displayDate;
  }

}
