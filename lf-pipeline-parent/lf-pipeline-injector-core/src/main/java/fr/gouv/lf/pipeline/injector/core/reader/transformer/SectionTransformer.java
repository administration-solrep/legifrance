package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.article.Lien;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.pipeline.injector.model.LienXml;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;

public class SectionTransformer implements XmlToEsTransformer<SectionXml, Section> {

  /**
   * Constructeur privé
   */
  private SectionTransformer() {
      // NOP
  }

  private static class SectionTransformerHolder {
      private SectionTransformerHolder() {
        // NOP
      }

      private static final SectionTransformer instance = new SectionTransformer();
  }

  public static SectionTransformer getInstance() {
      return SectionTransformerHolder.instance;
  }

  public Section transform(SectionXml xml) {
      Section section = new Section();

      section.setCid(xml.getCid());
      section.setCommentaire(xml.getCommentaire());
      section.setContext(xml.getContext());
      section.setDateDebut(xml.getDateDebut());
      section.setDateFin(xml.getDateFin());
      section.setId(xml.getId());
      section.setTitre(xml.getTitre());
      section.getLiensArticle().addAll(transformArticle(xml.getLiensArticle()));
      section.getLiensSection().addAll(transformSection(xml.getLiensSection()));
      section.getLiensModification().addAll(transform(xml.getLiensModification()));
      section.setNota(xml.getNota());
      section.setNotaHtml(xml.getNotaHtml());

      return section;
  }

  private List<Lien> transform(List<LienXml> liensModification) {
      List<Lien> liens = new ArrayList<>();
      for (LienXml lien : liensModification) {
        liens.add(transform(lien));
      }
      return liens;
  }

  private Lien transform(LienXml lien) {
      Lien es = new Lien();
      es.setArticleId(lien.getArticleId());
      es.setArticleNum(lien.getArticleNum());
      es.setLinkOrientation(lien.getLinkOrientation());
      es.setLinkType(lien.getLinkType());
      es.setNatureText(lien.getNatureText());
      es.setTextCid(lien.getTextCid());
      es.setTextTitle(lien.getTextTitle());

      return es;
  }

  private List<StructureLienSection> transformSection(List<StructureLienSectionXml> liensSection) {
      List<StructureLienSection> liens = new ArrayList<>();
      for (StructureLienSectionXml structureLienSectionXml : liensSection) {
        liens.add(transform(structureLienSectionXml));
      }
      return liens;
  }

  private List<StructureLienArticle> transformArticle(List<StructureLienArticleXml> liensArticle) {
      List<StructureLienArticle> liens = new ArrayList<>();
      for (StructureLienArticleXml structureLienArticleXml : liensArticle) {
        liens.add(transform(structureLienArticleXml));
      }
      return liens;
  }

  public List<StructureLien> transformLiens(SectionXml xml) {
      if (xml == null) {
        return null;
      }

      List<StructureLien> es = new ArrayList<>();

      if (!xml.getLiensArticle().isEmpty()) {
        for (StructureLienArticleXml lienArticle : xml.getLiensArticle()) {
            es.add(transform(lienArticle));
        }
      }
      if (!xml.getLiensSection().isEmpty()) {
        for (StructureLienSectionXml lienSection : xml.getLiensSection()) {
            es.add(transform(lienSection));
        }
      }

      return es;
  }

  private StructureLienArticle transform(StructureLienArticleXml xml) {
      StructureLienArticle es = new StructureLienArticle();

      es.setId(xml.getId());
      es.setUrl(xml.getUrl());
      es.setDateDebut(xml.getDateDebut());
      es.setDateFin(xml.getDateFin());
      if (StringUtils.isBlank(xml.getEtat()) && xml.getId().startsWith("JORF")) {
        es.setEtat(EtatJuridique.INITIALE.toString());
      } else {
        es.setEtat(xml.getEtat());
      }

      return es;
  }

  private StructureLienSection transform(StructureLienSectionXml xml) {
      StructureLienSection es = new StructureLienSection();

      es.setId(xml.getId());
      es.setUrl(xml.getUrl());
      es.setDateDebut(xml.getDateDebut());
      es.setDateFin(xml.getDateFin());
      es.setCid(xml.getCid());
      es.setTitre(xml.getTitre());
      es.setOrdre(xml.getOrdre());
      es.setCommentaire(xml.getCommentaire());
      es.setRenvoiNum(xml.getRenvoiNum());
      es.setRenvoi(xml.getRenvoi());
      if (StringUtils.isBlank(xml.getEtat()) && xml.getId().startsWith("JORF")) {
        es.setEtat(EtatJuridique.INITIALE.toString());
      } else {
        es.setEtat(xml.getEtat());
      }

      return es;
  }
}
