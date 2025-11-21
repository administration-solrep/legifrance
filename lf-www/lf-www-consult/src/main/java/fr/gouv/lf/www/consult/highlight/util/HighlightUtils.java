package fr.gouv.lf.www.consult.highlight.util;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;

public class HighlightUtils {


  private HighlightUtils() {
    super();
  }

  public static KaliContDTO getConteneurOfKali(KaliConsultService kaliConsultService, String idConteneur, KaliTextDTO textDto,
          StringBuilder titreTexte, String searchedId, String searchedTxt, boolean isAbrogated) {

    KaliContDTO contDTO = null;

    if (StringUtils.isNotBlank(idConteneur)) {
      KaliContConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new KaliContConsultRequest(idConteneur,searchedTxt);
        }else {
          request = new KaliContConsultRequest(idConteneur);
        }

        contDTO = kaliConsultService.displayConteneur(request);
        kaliConsultService.getSectionFromKaliAndMarqueNoeuds(contDTO, searchedId, isAbrogated, null);

          if (!textDto.isTextBase() && StringUtils.isNotBlank(contDTO.getTitre())) {
            titreTexte.append(contDTO.getTitre());
              titreTexte.append(" - ");
              if (ConteneurTypeTexte.TEXTE_ATTACHE.toString().equals(textDto.getTypeTexte())) {
                titreTexte.append(ConteneurTypeTexte.TEXTE_ATTACHE.getValue());
              } else {
                titreTexte.append(ConteneurTypeTexte.TEXTE_SALAIRE.getValue());
              }
              titreTexte.append(" - ");
          }
        }
    else if (textDto.isTextBase()) {
      KaliContConsultRequest request;
      if(StringUtils.isNotBlank(searchedTxt)) {
        request = new KaliContConsultRequest(textDto.getIdConteneur(),searchedTxt);
      }else {
        request = new KaliContConsultRequest(textDto.getIdConteneur());
      }

      contDTO = kaliConsultService.displayConteneur(request);
      kaliConsultService.getSectionFromKaliAndMarqueNoeuds(contDTO, searchedId, isAbrogated, null);
    }

    return contDTO;
  }

  // [ALM-819] Gestion du Renvoi des KALI
  public static void addRenvoiToTitle(StringBuilder titreTexte, String id, String renvoi){
    Matcher m = Pattern.compile("\\((.*?)\\)").matcher(renvoi);
    while (m.find()) {
      String value = m.group();
      String digit = m.group(1);
      String link = "<a class='renvoiLink' id='RENVOI_"+id+"_"+digit+"' onclick=scrollToRenvoi('RENVOI_"+id+"_"+digit+"')>"+value+"</a>";
      titreTexte.append(link);
    }
  }

  public static SectionDTO getSectionFromText(List<SubPartDTO> lstSubParts, String id) {
    for (SubPartDTO subpart : lstSubParts) {
      if (subpart.isSection()) {
        SectionDTO sectionCourante = (SectionDTO) subpart;
              if (sectionCourante.getId().equals(id)
                    || foundInArticle(sectionCourante.getLstSubParts(), id)) {
                return sectionCourante;
              }

              SectionDTO subSection = getSectionFromText(sectionCourante.getLstSubParts(), id);
              if (subSection != null) {
                return subSection;
              }
      }
    }
    return null;
  }

  public static boolean foundInArticle(List<SubPartDTO> lstArticles, String id) {
    for (SubPartDTO article : lstArticles) {
      if (article.isArticle() && article.getId().equals(id)) {
              return true;
          }
    }
    return false;
  }

  public static ChronolegiDTO getChronologie(ConsultService legiConsultService, JorfTextDTO jorfText) {
        ChronolegiDTO chrono = new ChronolegiDTO();

        try {
          ChronolegiDTO chronoReel = legiConsultService.getChronoLegiText(jorfText.getCid());

          chrono.setIsCompareEnable(false);
      // [ALM-1098][MAntis-13825] désactiver le btn impression temporairement
          chrono.setIsImpressionEnable(true);
          chrono.setTitle(jorfText.getTitle());
          if (chronoReel != null && chronoReel.getRegroupement() != null
                && !chronoReel.getRegroupement().isEmpty()) {
              chrono.setIsAffichable(true);
              chrono.setIdToLoad(jorfText.getCid());
          }
        } catch (Exception e) {}

        return chrono;
    }
}
