package fr.gouv.lf.www.consult.kali.dto;

import com.google.common.collect.Iterables;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.LienCitation;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.commons.impl.model.texte.SignataireKali;
import fr.gouv.lf.engine.api.model.response.consult.*;
import fr.gouv.lf.www.consult.legi.dto.LienModificationDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.shared.dto.URLBuilder;
import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class KaliFactory {
  private static final String EMPTY_PARAPH = "<p></p>";

  private KaliFactory() {

  }

  public static KaliContDTO buildContDtoFromResponse(ConsultKaliContResponse response) {

      KaliContDTO dto = new KaliContDTO();
      if (response != null) {

        dto.setId(response.getId());
        dto.setNature(response.getNature());
        dto.setNum(response.getNum());
        dto.setNumeroTexte(response.getNumeroTexte());
        dto.setTitre(response.getTitre());
        dto.getCategorisation().addAll(response.getCategorisation());
        dto.getActivitePro().addAll(response.getActivitePro());
        dto.setDescriptionFusionHtml(response.getDescriptionFusionHtml());
        DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);

        for (ConsultSection section : response.getSections()) {
            dto.getSections().add(buildSectionDtoFromResponse(section, 1, false,
                  response.getTexteBaseId(), response.getId(), dateFormat));
        }
      }
      return dto;

  }

  private static Optional<KaliArticleDTO> getKeyFromMapRevision(
        Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticles, KaliArticleDTO articleDto, boolean withId) {

    Optional<KaliArticleDTO> kaliArticleDTO;
    if(!withId) {
      kaliArticleDTO = mapArticles.keySet().stream().filter(art -> art.getCid().equals(articleDto.getCid())).findFirst();
    }else {
      kaliArticleDTO = mapArticles.keySet().stream().filter(art -> (art.getCid().equals(articleDto.getCid()) && art.getId().equals(articleDto.getId()))).findFirst();
      if(!kaliArticleDTO.isPresent()) {
        kaliArticleDTO = mapArticles.values().stream()
            .flatMap(content -> content.stream())
            .filter(art -> (art.getCid().equals(articleDto.getCid()) && art.getId().equals(articleDto.getId())))
            .findFirst();
      }
    }

    return kaliArticleDTO;

  }

  private static Integer getIntVersionValue(String version) {
      try {

        if (version.contains(".")) {
            String splitVersion = version.substring(0, version.indexOf("."));
            return Integer.parseInt(splitVersion);
        }

        return Integer.parseInt(version);
      } catch (Exception e) {
        return 1;
      }
  }

  private static void buildMapArticlesRevisions(
        Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticles, KaliArticleDTO articleDto) {
      List<KaliArticleDTO> otherVersions = mapArticles.get(articleDto);

      // On récupère l'ancienne clé qui est toujours sensée exister puisqu'on l'a trouvée
      // plus haut
      Optional<KaliArticleDTO> optOldVersion = getKeyFromMapRevision(mapArticles, articleDto, false);

      if (optOldVersion.isPresent()) {
        KaliArticleDTO oldVersionKey = optOldVersion.get();
        Integer oldVersionValue = getIntVersionValue(oldVersionKey.getVersion());
        Integer newVersionValue = getIntVersionValue(articleDto.getVersion());

        if (newVersionValue > oldVersionValue) {
            // Si l'ancienne clé a une version inférieure à l'article en cours
            // On rajoute l'ancienne clé à la collection des révisions et on met la nouvelle
            // clé
            otherVersions.add(oldVersionKey);

            articleDto.getArticlesRevision().addAll(otherVersions);

            mapArticles.remove(articleDto);
            mapArticles.put(articleDto, otherVersions);
        } else {

            // Si l'ancienne clé a une version supérieure à l'article en cours
            // On rajoute la nouvelle clé à la collection des révisions
            mapArticles.get(articleDto).add(articleDto);
            oldVersionKey.getArticlesRevision().add(articleDto);
        }
      }
  }

  private static KaliSectionDTO buildSectionDtoFromResponse(ConsultSection section, int level,
                                                            boolean stockId, List<String> textBaseIds, String kaliContId, DateFormat dateFormat) {
      KaliSectionDTO dto = new KaliSectionDTO();
      if (stockId || textBaseIds.contains(section.getId())) {
        dto.setCid(section.getCid());
        dto.setId(section.getId());
      }
      dto.setJurisState(section.getEtat());
      dto.setAbrogated(EtatJuridique.getEnumFromString(section.getEtat()).isEtatFin());
      dto.setLevel(level);

      List<String> articleNums = section.getArticlesEnVigueurNums();
      // ceci est un algorithme fait pour résoudre le problème d'affichage des plages d'article pour les articles qui sont en vigeur et qui n'ont pas de num.
      boolean isLastArticleVigeurNotHavingANum = false;
      isLastArticleVigeurNotHavingANum = isLastArticleEnVigeurOfASectionNotHavingANum(section);

      String minNum = Iterables.getFirst(articleNums, StringUtils.EMPTY);
      String maxNum = Iterables.getLast(articleNums, StringUtils.EMPTY);
      String title = section.getTitle();
      // on check si le dernier article en vigeur de la dernière section a un num ou pas ; s'il est le dernier et qu'il est en vigueur et qu'il n'a pas de num alors on est censé affiché article non numéroté.
      maxNum = isLastArticleVigeurNotHavingANum ? StringUtils.EMPTY : maxNum;
      if (!minNum.equals(maxNum)) {
        title += " (Article" +  (StringUtils.EMPTY.equals(minNum) ? " non numéroté" : "s " + minNum);
        title += " à " + (StringUtils.EMPTY.equals(minNum) ? "article " : StringUtils.EMPTY);
        title += (StringUtils.EMPTY.equals(maxNum) ? " article non numéroté" : maxNum) + ")";
      } else if (!StringUtils.EMPTY.equals(minNum)) {
        title += " (Article " +  minNum + ")";
      }
      dto.setTitle(title);

      if (StringUtils.isNotBlank(section.getId())) {
        dto.setUrl(URLBuilder.buildURLKaliElemByID(section.getId(), kaliContId));
      } else {
        dto.setUrl("javascript:void(0)");
      }

      if (section.getSubParts() != null && !section.getSubParts().isEmpty()) {
        for (ConsultSubPart sousElem : section.getSubParts()) {
            if (sousElem instanceof ConsultSection) {
              ConsultSection sousSection = (ConsultSection) sousElem;
              dto.getSections().add(buildSectionDtoFromResponse(sousSection, level + 1, true,
                    textBaseIds, kaliContId, dateFormat));
            }
        }
      }

      if (section.getArticles() != null && !section.getArticles().isEmpty()) {
        Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticles = new LinkedHashMap<>();
        boolean hasVigeur_eten = false;
        for (ConsultArticle article : section.getArticles()) {
            KaliArticleDTO articleDto = buildArticleDtoFromResponse(article, level, kaliContId, dateFormat);

            if (mapArticles.containsKey(articleDto)) {
              buildMapArticlesRevisions(mapArticles, articleDto);
            } else {
              mapArticles.put(articleDto, new ArrayList<>());
              //[Mantis 18146] dans le cas d'un article VE et VNE affiché en consultation -> ne pas afficher les 2 dans sommaire
              if (articleDto.getJurisState().equals("VIGUEUR_ETEN")) {
                  hasVigeur_eten = true;
              }else if (hasVigeur_eten && articleDto.getJurisState().equals("VIGUEUR_NON_ETEN")) {
                  articleDto.setRemoveFromSummary(true);
              }
            }
        }

        dto.getArticles().addAll(mapArticles.keySet().stream().collect(Collectors.toList()));
      }

      dto.setDateDebut(section.getDateDebut());
      dto.setDateFin(section.getDateFin());
      dto.setNotaHtml(section.getNotaHtml());

      return dto;
  }
/*
 * Cette méthode a été crée dans le but de corriger les numéros des plages d'articles des KALI
 *
 * */
  private static boolean isLastArticleEnVigeurOfASectionNotHavingANum(ConsultSection section) {
      // on récupère la dernière section
      Optional<ConsultSubPart> lastSection = section.getSubParts().stream().reduce((first, second) -> second);
      if (lastSection.isPresent()) {
        ConsultSubPart consultSubPart = lastSection.get();
        //si c'est une section on la cast
        if (consultSubPart instanceof ConsultSection) {
            ConsultSection sectionCast = (ConsultSection) consultSubPart;
            //on récupère les articles ordonnées de cette section
            SortedSet<ConsultSubPart> subParts = sectionCast.getSubParts();
            if (subParts != null && !subParts.isEmpty()) {
              //on récupère le dernier article dans cette section
              ConsultSubPart last = subParts.last();
              //cast
              if (last instanceof ConsultArticle) {
                  ConsultArticle lastArticle = (ConsultArticle) last;
                  //si c'est un article qui est en vigeur et qu'il n'a pas de num alors on met le boolean à true
                  return !EtatJuridique.isEtatFin(lastArticle.getEtat()) && lastArticle.getNum() == null;
              }
            }
            //si c'est un article on le cast
        } else if (consultSubPart instanceof ConsultArticle) {
            ConsultArticle lastArticle = (ConsultArticle) consultSubPart;
            //si c'est un article qui est en vigeur et qu'il n'a pas de num alors on met le boolean à true
            return !EtatJuridique.isEtatFin(lastArticle.getEtat()) && lastArticle.getNum() == null;
        }
      }
      return false;
  }

  private static KaliArticleDTO buildArticleDtoFromResponse(ConsultArticle article, int level,
                                                            String kaliContId, DateFormat dateFormat) {

      KaliArticleDTO articleDto = new KaliArticleDTO();

      articleDto.setCid(article.getCid());
      articleDto.setId(article.getId());
      articleDto.setContent(article.getContent());
      articleDto.setJurisState(article.getEtat());
      articleDto.setAbrogated(EtatJuridique.getEnumFromString(article.getEtat()).isEtatFin());
      articleDto.setVersion(article.getArticleVersion());
      articleDto.setUrl(URLBuilder.buildURLKaliElemByID(article.getId(), kaliContId));
      articleDto.setConditionDiff(article.getConditionDiffere());
      articleDto.setHistorique(article.getHistorique());

      if (StringUtils.isNotBlank(article.getType())
            && "ENTIEREMENT_MODIF".equals(article.getType())) {
        articleDto.setFullyModificator(true);
      }

      articleDto.setNum(computeArticleNum(article));

      articleDto.setLevel(level);

      if (StringUtils.isNotBlank(article.getNota())) {

        articleDto.setNota(article.getNota().replaceAll(EMPTY_PARAPH, ""));

        if (articleDto.getNota().startsWith("NOTA : ")) {
            articleDto.setNota(articleDto.getNota().replaceFirst("NOTA : ", ""));
        }
      }

      List<LienModificationDTO> lstLiensDto = buildListLienModification(
            article.getLstLienModification(), article.getModificatorDate(), false, dateFormat);
      articleDto.getLstLiensModif().addAll(lstLiensDto);

      Comparator<LienModification> comparator = Comparator.comparing(
            LienModification::getDateDebutCible, Comparator.nullsFirst(Comparator.naturalOrder()));

      List<LienModification> filteredModifLinks = article.getLstLienModification().stream()
            .filter(l -> isLienModificationValide(l, buildListLienModificationFilter()))
            .sorted(comparator).collect(Collectors.toList());
      articleDto.getLstLiensModifPar().addAll(
            buildListLienModification(filteredModifLinks, article.getModificatorDate(), true, dateFormat));

      List<LienCitation> lstLienSource = article.getLstLienCitation().stream()
            .filter(citation -> "source".equals(citation.getLinkOrientation()))
            .collect(Collectors.toList());
      List<LienCitation> lstLienCible = article.getLstLienCitation().stream()
            .filter(citation -> "cible".equals(citation.getLinkOrientation()))
            .collect(Collectors.toList());

      if (lstLienSource != null && !lstLienSource.isEmpty()) {
        articleDto.getCitations().addAll(buildListLienCitation(lstLienSource));
      }
      if (lstLienCible != null && !lstLienCible.isEmpty()) {
        articleDto.getCiteurs().addAll(buildListLienCitation(lstLienCible));
      }

      if (StringUtils.isNotBlank(article.getSurtitre())) {
        articleDto.setSurtitre(article.getSurtitre());
      }

      articleDto.setInfosComplementairesHtml(article.getInfosComplementairesHtml());
      articleDto.setInfosRestructurationBrancheHtml(article.getInfosRestructurationBrancheHtml());
      articleDto.setDateDebut(article.getDateDebut());
      articleDto.setDateFin(article.getDateFin());
      articleDto.setNotaSectionsAafficher(article.getNotaSectionsAafficher());

      return articleDto;
  }

  private static String computeArticleNum(ConsultArticle article) {
    StringBuilder sbArticleNum = new StringBuilder();
    updateStringBuilder(sbArticleNum, StringUtils.stripToEmpty(article.getNum()), "articleNum");
    updateStringBuilder(sbArticleNum, article.getRenvoi(), "articleNum");
    return sbArticleNum.toString();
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

  private static Map<KaliArticleDTO, List<KaliArticleDTO>> initMapRevisions(
          Set<ConsultSubPart> subParts, String idConteneur, DateFormat dateFormat) {
      Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticleRevisions = new LinkedHashMap<>();

      // On parcourt une première fois pour récupérer les articles
      for (ConsultSubPart subPart : subParts) {
        if (subPart instanceof ConsultArticle) {
            KaliArticleDTO articleDTO = buildArticleDtoFromResponse((ConsultArticle) subPart, 1,
                  idConteneur, dateFormat);
            if (mapArticleRevisions.containsKey(articleDTO)) {
              buildMapArticlesRevisions(mapArticleRevisions, articleDTO);
            } else {
              mapArticleRevisions.put(articleDTO, new ArrayList<>());
            }
        }
      }

      return mapArticleRevisions;
  }

  public static KaliTextDTO buildTextDTO(ConsultKaliTextResponse engineText) {

      KaliTextDTO textDto = new KaliTextDTO();

      if (engineText != null && StringUtils.isNotBlank(engineText.getId())) {
        textDto.setCid(engineText.getCid());
        textDto.setId(engineText.getId());
        textDto.setLibelles(computeLabels(engineText));
        textDto.setDereferenced(engineText.isDereferenced());
        textDto.setIdConteneur(engineText.getConteneurs().get(0).getCid());
        textDto.setTitle(engineText.getTitle());
        textDto.setJurisState(engineText.getJurisState());
        textDto.setSignataires(buildSignataires(engineText.getSignataires()));
        textDto.setTypeTexte(engineText.getTypeTexte());
        if (StringUtils.isNotBlank(engineText.getNota())) {
            textDto.setNota(engineText.getNota());
        }
        textDto.getCodeNaf().addAll(engineText.getCodesNomenclature());
        textDto.getMotsCles().addAll(engineText.getMotsCles());
        if (StringUtils.isNotBlank(engineText.getConditionDiffere())) {
            textDto.setConditionDiffere(engineText.getConditionDiffere());
        }
        textDto.setNumeroBo(engineText.getNumeroBo());

        textDto.setRenvoi(engineText.getRenvoi());
        textDto.setVisa(engineText.getVisa());
        textDto.setVisasHtml(engineText.getVisasHtml());

        ArrayList<SubPartDTO> resPartsDTO = new ArrayList<>();
        DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
        Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticleRevisions = initMapRevisions(
              engineText.getSubParts(), engineText.getIdConteneur(), dateFormat);

        // On parcourt une seconde fois pour mapper les données
        for (ConsultSubPart subPart : engineText.getSubParts()) {
            if (subPart instanceof ConsultSection) {
              resPartsDTO.add(buildSectionDTO((ConsultSection) subPart, 1, dateFormat));
            } else if (subPart instanceof ConsultArticle) {

              // Pas besoin de plus pour l'égalité
              KaliArticleDTO articleDTO = new KaliArticleDTO();
              articleDTO.setCid(subPart.getCid());
              articleDTO.setId(subPart.getId());

              Optional<KaliArticleDTO> key = getKeyFromMapRevision(mapArticleRevisions,
                    articleDTO, true);

              if (key.isPresent()) {
                  resPartsDTO.add(key.get());
              }
            }
        }

        textDto.setInfosRestructurationBrancheHtml(engineText.getInfosRestructurationBrancheHtml());
        textDto.setInfosComplementairesHtml(engineText.getInfosComplementairesHtml());

        textDto.getLstSubParts().addAll(resPartsDTO);
      }

      if (engineText!=null && !engineText.getConteneurs().isEmpty()) {
        for (Conteneur conteneurEngine : engineText.getConteneurs()) {
            KaliContLightDTO cont = new KaliContLightDTO();
            cont.setId(conteneurEngine.getCid());
            cont.setTitle(conteneurEngine.getTitre());
            cont.setNum(conteneurEngine.getNum());
            cont.setNumero(conteneurEngine.getNumero());
            textDto.getConteneurs().add(cont);
        }
      }

      return textDto;
  }

  /**
   * Methode permettant de generer le sous titre comportant le(s) libelle(s)
   * d'extension et elargissement.
   *
   * @param engineText Reponse de l'engine contenant les libelles.
   * @return Une chaine comportant le(s) libelle(s) d'extension et elargissement, vide sinon.
   */
  private static String computeLabels(ConsultKaliTextResponse engineText) {
    StringBuilder sbLabel = new StringBuilder();
    if (engineText != null) {
      // Ajout du libelle d'extension uniquement si present.
      updateStringBuilder(sbLabel, engineText.getLibelleExtension(), "label");
      // Ajout du libelle d'elargissement uniquement si present.
      updateStringBuilder(sbLabel, engineText.getLibelleElargissement(), "label");
    }
    return StringUtils.isNotEmpty(sbLabel) ? sbLabel.toString() : StringUtils.EMPTY;
  }

  /**
   * Methode permettant d'ajouter un label au stringbuilder dedie, avec
   * ajout d'un <br> entre chaque.
   *
   * @param stringBuilder StringBuilder dedie aux libelles.
   * @param data Libelle a ajouter.
   */
  private static void updateStringBuilder(StringBuilder stringBuilder, String data, String type) {
    // Double verification afin de ne pas ajouter de <br> si pas de nouvelle valeur a ajouter.
    if (StringUtils.isNotEmpty(stringBuilder.toString()) && StringUtils.isNotEmpty(data)) {
      // Retour chariot pour chaque nouveau libelle.
      stringBuilder.append("label".equals(type) ? "<br>" : " ");
      stringBuilder.append(data);
    } else if (StringUtils.isNotEmpty(data)) {
      stringBuilder.append(data);
    }
  }

  private static List<SubPartDTO> buildListSubPartsDTO(Set<ConsultSubPart> subParts, int level, DateFormat dateFormat) {
      ArrayList<SubPartDTO> resPartsDTO = new ArrayList<>();

      Map<KaliArticleDTO, List<KaliArticleDTO>> mapArticlesRevision = initMapRevisions(subParts,
            null, dateFormat);

      for (ConsultSubPart subPart : subParts) {
        if (subPart instanceof ConsultSection) {
            resPartsDTO.add(buildSectionDTO((ConsultSection) subPart, level, dateFormat));
        } else if (subPart instanceof ConsultArticle) {
            // Pas besoin de plus pour l'égalité
            KaliArticleDTO articleDTO = new KaliArticleDTO();
            articleDTO.setCid(subPart.getCid());
            articleDTO.setId(subPart.getId());

            Optional<KaliArticleDTO> key = getKeyFromMapRevision(mapArticlesRevision, articleDTO, true);

            if (key.isPresent()) {
              //mapArticlesRevision.remove(articleDTO);
              // ALM 1362 : valorisation du libellé de version de l'article KALIARTI.
              key.get().setVersionLabel(((ConsultArticle) subPart).getVersionLabel());
              resPartsDTO.add(key.get());
            }
        }
      }

      return resPartsDTO;
  }

  private static SectionDTO buildSectionDTO(ConsultSection section, int level, DateFormat dateFormat) {
      SectionDTO dto = new SectionDTO();

      dto.setId(section.getId());
      dto.setCid(section.getCid());
      dto.setTitle(section.getTitle());
      dto.setLevel(level);
      dto.setJurisState(section.getEtat());
      dto.setAbrogated(EtatJuridique.getEnumFromString(section.getEtat()).isEtatFin());
      dto.setRenvoi(section.getRenvoi());
      dto.setRenvoiNum(section.getRenvoiNum());
      dto.setDateDebut(section.getDateDebut());
      dto.setDateFin(section.getDateFin());
      dto.setNotaHtml(section.getNotaHtml());

      Set<ConsultSubPart> sectionSubParts = section.getSubParts();
      dto.getLstSubParts().addAll(buildListSubPartsDTO(sectionSubParts, level + 1, dateFormat));

      return dto;
  }

  private static List<LienModificationDTO> buildListLienModification(
          List<LienModification> lstLiens, Date modificatorDate, boolean sens, DateFormat dateFormat) {
      List<LienModificationDTO> lstDto = new ArrayList<>();

      for (LienModification lien : lstLiens) {
        LienModificationDTO dtoLien = new LienModificationDTO();

        // Si le textCid est différent de l'id on va chercher dans LEGI sinon on va chercher dans
        // JORF
        if (!lien.getArticleId().equals(lien.getTextCid())) {
            if (lien.getArticleId().startsWith("KALI")) {
              dtoLien.setUrl(URLBuilder.buildURLKaliElemByID(lien.getArticleId()));
            } else {
              if (lien.getDateDebutCible() != null) {
                  dtoLien.setUrl(URLBuilder.buildURLLEGIByIDetDate(lien.getArticleId(),
                        lien.getDateDebutCible(), lien.getNatureText(), dateFormat));
              } else if (modificatorDate != null) {
                  dtoLien.setUrl(URLBuilder.buildURLLEGIByIDetDate(lien.getArticleId(),
                        modificatorDate, lien.getNatureText(), dateFormat));
              }
            }
        } else {
            dtoLien.setUrl(URLBuilder.buildURLJORFByID(lien.getTextCid()));
        }
        dtoLien.setLinkTitle(lien.getTextTitle());

        if (StringUtils.isNotBlank(lien.getLinkType())) {
            try {
              if (sens) {

                  dtoLien.setModifType(ModificationType.getTypePeuImporteSens(lien.getLinkType())
                        .getActionTextInverse());

              } else {

                  dtoLien.setModifType(ModificationType.getTypePeuImporteSens(lien.getLinkType())
                        .getActionArticleModificateur());

              }
            } catch (IllegalArgumentException e) { // Just in case
              dtoLien.setModifType(
                    StringUtils.capitalize(lien.getLinkType().toLowerCase(Locale.ROOT)));
            }
        }

        dtoLien.setArticleId(lien.getArticleId());
        dtoLien.setArticleNum(lien.getArticleNum());

        lstDto.add(dtoLien);
      }

      return lstDto;
  }

  private static List<KaliLienCitationDTO> buildListLienCitation(List<LienCitation> lstLiens) {
      List<KaliLienCitationDTO> lstDto = new ArrayList<>();

      for (LienCitation lien : lstLiens) {
        KaliLienCitationDTO dtoLien = new KaliLienCitationDTO();

        dtoLien.setCidParent(lien.getParentCid());
        dtoLien.setCidText(lien.getTextCid());
        dtoLien.setId(lien.getArticleId());
        dtoLien.setName(lien.getTextTitle());
        dtoLien.setDateVigeur(lien.getDateDebut());
        if ("JORF".equalsIgnoreCase(lien.getNatureText())
              || "CODE".equalsIgnoreCase(lien.getNatureText())
              || "LODA".equalsIgnoreCase(lien.getNatureText())) {
            dtoLien.setNature(TextNature.valueOf(lien.getNatureText()));
        }

        lstDto.add(dtoLien);
      }

      return lstDto;
  }

  private static SignataireDTO buildSignataires(SignataireKali signataires) {
      SignataireDTO dto = new SignataireDTO();
      boolean hasData = false;

      if (StringUtils.isNotBlank(signataires.getAdhesion())) {
        hasData = true;
        dto.setAdhesion(signataires.getAdhesion());
      }

      if (StringUtils.isNotBlank(signataires.getDenonciation())) {
        hasData = true;
        dto.setDenonciation(signataires.getDenonciation());
      }

      if (StringUtils.isNotBlank(signataires.getFaitA())) {
        hasData = true;
        dto.setFaitA(signataires.getFaitA());
      }
      if (StringUtils.isNotBlank(signataires.getPatron())) {
        hasData = true;
        dto.setPatron(signataires.getPatron());
      }

      if (StringUtils.isNotBlank(signataires.getSyndic())) {
        hasData = true;
        dto.setSyndic(signataires.getSyndic());
      }

      if (StringUtils.isNotBlank(signataires.getExecution())) {
        hasData = true;
        dto.setExecution(signataires.getExecution());
      }

      if (StringUtils.isNotBlank(signataires.getSignExt())) {
        hasData = true;
        dto.setSignExt(signataires.getSignExt());
      }

      return hasData ? dto : null;
  }

}
