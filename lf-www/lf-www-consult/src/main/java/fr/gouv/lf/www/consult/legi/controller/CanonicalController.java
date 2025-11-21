package fr.gouv.lf.www.consult.legi.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import org.joda.time.Interval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.www.consult.legi.dto.CanonicalVersionDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.shared.controller.AbstractController;

public abstract class CanonicalController extends AbstractController{

  protected static final String URL_ARTICLE = "/codes/article_lc/";
  protected static final String URL_SECTION = "/codes/section_lc/";
  protected static final String ARTICLE_LODA_URL = "/loda/article_lc/";

  @Autowired
  ConsultService consultService;

  protected static final String CANONICAL = "canonical";

  protected void addCanonical(String textId,String sctCid,String juriState, Date validDate,Date dateDebutVersion,Date dateFinVersion, ModelAndView mav,String url) {
    Date today=new Date();
    if ((validDate==null || LegifranceDateUtils.isSameDay(validDate,today))
        && (EtatJuridique.VIGUEUR.getValue().equals(juriState) || EtatJuridique.ABROGE_DIFF.getValue().equals(juriState))) {
      addCanonical(mav,url);
    }
    else {
      CanonicalVersionDTO canonicalVersionDTO=consultService.getCanonicalVersion(textId, sctCid, validDate);
      Interval interval = new Interval(canonicalVersionDTO.getDateDebut().getTime(), canonicalVersionDTO.getDateFin().getTime());
      if (interval.contains(today.getTime())) {
        addCanonical(mav,url);
      }
      else {
        addCanonical(mav, url+LegifranceDateUtils.formatDate(canonicalVersionDTO.getDateDebut(), "yyyy-MM-dd"));
      }

    }

  }

  protected void addCanonicalArticle(String articleId, Date validDate, ModelAndView mav,String url) {
    List<ArticleVersion> articlesVersions=consultService.getCanonicalArticleVersion(articleId);
    for (ArticleVersion version : articlesVersions) {
      long startInstant = version.getDateDebut().getTime();
      long endInstant = version.getDateFin().getTime();
      // Si l'etat juridique est mort ne et que l'intervalle n'est pas valide, l'articleVersion
      // est rejete.
      if(!EtatJuridique.MODIFIE_MORT_NE.name().equals(version.getEtat()) && startInstant < endInstant) {
        Interval interval = new Interval(startInstant, endInstant);
        if (interval.contains(validDate.getTime()) || LegifranceDateUtils.isSameDay(validDate,version.getDateDebut())) {
          if (EtatJuridique.VIGUEUR.name().equals(version.getEtat()) || EtatJuridique.ABROGE_DIFF.name().equals(version.getEtat())) {
            addCanonical(mav,url);
            break;
          }
          else {
            addCanonical(mav, url+LegifranceDateUtils.formatDate(version.getDateDebut(), "yyyy-MM-dd"));
            break;
          }
        }
      }
    }
  }

  protected void addCanonical(ModelAndView mav,String url) {
    mav.addObject(CANONICAL, url);
  }

  protected void makeAbrogedJurisState(String repealStartDateInString, StringBuilder jurisState, SimpleDateFormat sdf) throws ParseException {

    // Récupération de la date de début d'abrogation
        SimpleDateFormat formatter =new SimpleDateFormat("dd MMM yyyy", Locale.FRANCE);
        Date repealStartDate = formatter.parse(repealStartDateInString);

      // Récupération de la date de fin de vigueur
        Calendar effectiveEndDate = new GregorianCalendar();
        effectiveEndDate.setTime(repealStartDate);

        jurisState.append("depuis le ");
        jurisState.append(sdf.format(effectiveEndDate.getTime()));

  }

  /**
   * Re-calcul des états juridique (jurisstate) des subparts d'un Text en fonction de la date de consultation de l'utilisateur
   * Prévu dans le cas d'une date de consultation postérieur aux dates de début et de fin des articles ou sections
   * @param subParts subparts d'un Text
   * @param consultDate date de consultation
   */
  protected void calculateSubPartsStatesOnDate(List<SubPartDTO> subParts, Date consultDate) {
    subParts.replaceAll(subPartDTO -> {
      if (subPartDTO.isSection())
        calculateSubPartsStatesOnDate(((SectionDTO)subPartDTO).getLstSubParts(), consultDate);

      if (subPartDTO.isAbrogatedOnDate(consultDate)) {
        subPartDTO.setAbrogated(true);
        subPartDTO.setJurisState(EtatJuridique.ABROGE.name());
      }
      return subPartDTO;
    });
  }
}
