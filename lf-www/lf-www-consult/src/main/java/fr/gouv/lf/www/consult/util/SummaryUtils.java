package fr.gouv.lf.www.consult.util;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

/**
 * Classe utilitaire permettant la construction des noeuds de sommaire pour :
 * <li>Les sections de codes</li>
 * <li>Les textes consolidés</li>
 * <li>Les textes JORF</li>
 * <li>Les conventions collectives</li>
 *
 * @author Sopra-Steria.
 */
public class SummaryUtils {

  private static final Logger logger = LoggerFactory.getLogger(SummaryUtils.class);

  private SummaryUtils() {
    // Constructeur prive.
  }

  /**
   * Methode permettant de genenrer le noeud du sommaire pour :
   * <li>Les codes</li>
   * <li>Les textes consolidés</li>
   * <li>Les textes JORF</li>
   *
   * @param computedTextDTO DTO cible de type {@link TextDTO}.
   * @param fund Fonds cible.
   * @return Le noeud du sommaire calcule.
   * @throws IllegalAccessException
   * @throws InvocationTargetException
   */
  public static TextDTO computeSummaryNode(TextDTO computedTextDTO, FondRecherche fund)  {
    TextDTO summaryNode = new TextDTO();
    summaryNode.setId(computedTextDTO.getId());
    summaryNode.setCid(computedTextDTO.getCid());
    summaryNode.setNor(computedTextDTO.getNota());
    String title = computedTextDTO.getTitle();
    if(StringUtils.isNotEmpty(title)) {
      summaryNode.setTitle(title);
      summaryNode.setTitleHash(HashUtil.hashString(CodeFacet.NOM_CODE.getName(), title));
    }
    List<SubPartDTO> firstSubParts = computedTextDTO.getLstSubParts();
    if(!firstSubParts.isEmpty()) {
      List<SubPartDTO> itemsForSummary;
      try {
        itemsForSummary = getItemsForSummary(firstSubParts, 1, fund);
      } catch (IllegalAccessException | InvocationTargetException e) {
        logger.error("Erreur survenue lors de la génération des noeuds du sommaire pour le document {} :", computedTextDTO.getId(), e);
        // Valorisation de la liste a vide.
        itemsForSummary = new ArrayList<>();
      }
      if(!itemsForSummary.isEmpty()) {
        summaryNode.getLstSubParts().addAll(itemsForSummary);
      }
    }
    return summaryNode;
  }

  /**
   * Methode permettant de genenrer le noeud du sommaire pour les KALITEXT.
   *
   * @param computedKaliContDTO DTO cible de type {@link TextDTO}.
   * @return Le noeud du sommaire calcule.
   */
  public static KaliContDTO computeSummaryNode(KaliContDTO computedKaliContDTO) {
    KaliContDTO summaryNode = new KaliContDTO();
    summaryNode.setId(computedKaliContDTO.getId());
    summaryNode.setTitre(computedKaliContDTO.getTitre());
    List<KaliSectionDTO> kaliSections = computedKaliContDTO.getSections();
    if(!kaliSections.isEmpty()) {
      List<KaliSectionDTO> itemsForSummary = kaliSections.stream()
          .filter(KaliSectionDTO::isNoeudCheminSommaire)
          .collect(Collectors.toList());
      if(!itemsForSummary.isEmpty()) {
        if(logger.isDebugEnabled()) {
          logger.debug("{} section(s)/article(s) ajouté(s) pour les noeuds du sommaire KALITEXT : {}", itemsForSummary.size(), itemsForSummary);
          itemsForSummary.forEach(item -> logger.debug("Id : {}, a des sections : {}", item.getId(), item.getSections().size()));
        }
        summaryNode.getSections().addAll(itemsForSummary);
      }
    }
    return summaryNode;
  }

  /**
   * Methode permettant de recuperer les elements pour les ajouter au noeud du sommaire,
   * qu'il s'agisse de section ou d'article.
   *
   * @param targetedSubParts Elements (articles ou sections).
   * @param level Niveau dans l'arbre des sections.
   * @param fund Fonds cible.
   * @return Une liste d'elements a ajouter au noeud du sommaire.
   * @throws IllegalAccessException
   * @throws InvocationTargetException
   */
  private static List<SubPartDTO> getItemsForSummary(List<SubPartDTO> targetedSubParts, int level, FondRecherche fund)
      throws IllegalAccessException, InvocationTargetException {
    ArrayList<SubPartDTO> subParts = new ArrayList<>();
    for (SubPartDTO subPart : targetedSubParts) {
      if (subPart instanceof SectionDTO) {
        SectionDTO s = (SectionDTO) subPart;
        if (isPartOfTheNode(s, fund)) {
          subParts.add(getIntoDeepthLevels(fund, s, level));
          logger.debug("Ajout de la section {}", s.getId());
        }
      } else if (subPart instanceof ArticleDTO) {
        ArticleDTO associatedArticle = (ArticleDTO) subPart;
        subParts.add(associatedArticle);
        logger.debug("Ajout de l'article {}", associatedArticle.getNum());
      }
    }
    return subParts;
  }

  /**
   * Methode permettant de naviguer dans les arborescences de sections
   * et de recuperer les elements a ajouter au noeud du sommaire.
   *
   * @param fund Fonds cible.
   * @param sectionDTO DTO cible de section.
   * @param level Niveau dans l'arbre des sections.
   * @return Recupere la section a ajouter au noeud du sommaire.
   * @throws IllegalAccessException
   * @throws InvocationTargetException
   */
  private static SectionDTO getIntoDeepthLevels(FondRecherche fund, SectionDTO sectionDTO, int level) throws IllegalAccessException, InvocationTargetException {
    SectionDTO targetSection = new SectionDTO();
    switch (fund) {
    case CODE_ETAT:
      // Parcours recursif de l'ensemble de l'arbre de sections
      // jusqu'a aboutir sur la section consultee.
      targetSection = selectSectionAndSubSections(sectionDTO, level, fund);
      break;
    case LODA_ETAT:
    case JORF:
      // Sommaire de faible granularite : seule(s) la(es) premiere(s) section(s)
      // est (sont) affichées.
      targetSection = sectionDTO;
      break;
    default:
      break;
    }
    return targetSection;
  }

  /**
   * Methode permettant de retourner la section choisie pour etre
   * integree au sommaire.
   * <b>Attention</b> : utilise la recursivite pour naviguer dans l'ensemble
   * des niveaux de sections, sous sections etc.
   *
   * @param sectionDTO DTO cible de section.
   * @param level Niveau dans l'arbre des sections.
   * @param fund Fond cible.
   * @return La section choisie pour etre integree au sommaire.
   * @throws IllegalAccessException
   * @throws InvocationTargetException
   */
  private static SectionDTO selectSectionAndSubSections(SectionDTO sectionDTO, int level, FondRecherche fund) throws IllegalAccessException, InvocationTargetException {
    SectionDTO sectionToAdd = new SectionDTO();
    BeanUtils.copyProperties(sectionDTO, sectionToAdd);
    List<SubPartDTO> containedItems = sectionDTO.getLstSubParts();
    if(!containedItems.isEmpty()) {
      sectionToAdd.getLstSubParts().addAll(getItemsForSummary(containedItems, level + 1, fund));
    }
    return sectionToAdd;
  }

  /**
   * Methode permettant d'indiquer si une section fait partie ou non du noeud
   * du sommaire.
   *
   * @param section Section cible.
   * @param fund Fond cible.
   * @return {@code true} si la section fait partie du noeud du sommaire, {@code false} sinon.
   */
  private static boolean isPartOfTheNode(SectionDTO section, FondRecherche fund) {
    return section.isNoeudCheminSommaire() || FondRecherche.LODA_ETAT.equals(fund) || FondRecherche.JORF.equals(fund);
  }

}
