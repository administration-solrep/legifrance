/**
 *
 */
package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.pipeline.injector.model.LienXml;
import fr.gouv.lf.pipeline.injector.model.ModifiedSectionLinks;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;

/**
 *
 */
public class ModifiedSectionTransformer
      implements XmlToEsTransformer<SectionXml, ModifiedSectionLinks> {

  private ModifiedSectionTransformer() {
      // NOP
  }

  private static class ModifiedSectionTransformerHolder {
      private ModifiedSectionTransformerHolder() {
        // NOP
      }

      private static final ModifiedSectionTransformer instance = new ModifiedSectionTransformer();
  }

  public static ModifiedSectionTransformer getInstance() {
      return ModifiedSectionTransformerHolder.instance;
  }

  @Override
  public ModifiedSectionLinks transform(SectionXml sectionXml) {
      if (sectionXml == null) {
        return null;
      }

      ModifiedSectionLinks res = new ModifiedSectionLinks();
      res.getLienModifications().addAll(transformModifications(sectionXml.getLiensModification()));
      res.getLiensArticle().addAll(transformArticles(sectionXml.getLiensArticle()));
      res.getLiensSection().addAll(transformSections(sectionXml.getLiensSection()));
      return res;
  }

  private List<LienModification> transformModifications(List<LienXml> liensModificationXML) {
      return liensModificationXML.stream().map(this::transform).collect(Collectors.toList());
  }

  private LienModification transform(LienXml lienModificationXML) {
      return new LienModification(lienModificationXML.getTextCid(),
            lienModificationXML.getTextTitle(), lienModificationXML.getLinkType(),
            lienModificationXML.getLinkOrientation(), lienModificationXML.getArticleNum(),
            lienModificationXML.getArticleId(), lienModificationXML.getNatureText());
  }

  private List<StructureLienArticleXml> transformArticles(
        List<StructureLienArticleXml> liensArticle) {
      return liensArticle.stream().map(this::transform).collect(Collectors.toList());
  }

  private StructureLienArticleXml transform(StructureLienArticleXml lienArticleXml) {
      StructureLienArticleXml lien = new StructureLienArticleXml();
      lien.setId(lienArticleXml.getId());
      lien.setUrl(lienArticleXml.getUrl());
      lien.setDateDebut(lienArticleXml.getDateDebut());
      lien.setDateFin(lienArticleXml.getDateFin());
      if (StringUtils.isBlank(lienArticleXml.getEtat())
            && lienArticleXml.getId().startsWith("JORF")) {
        lien.setEtat(EtatJuridique.INITIALE.toString());
      } else {
        lien.setEtat(lienArticleXml.getEtat());
      }
      return lien;
  }

  private List<StructureLienSectionXml> transformSections(
        List<StructureLienSectionXml> liensSection) {
      return liensSection.stream().map(this::transform).collect(Collectors.toList());
  }

  private StructureLienSectionXml transform(StructureLienSectionXml sectionLienSectionXml) {
      StructureLienSectionXml lien = new StructureLienSectionXml();
      lien.setId(sectionLienSectionXml.getId());
      lien.setUrl(sectionLienSectionXml.getUrl());
      lien.setDateDebut(sectionLienSectionXml.getDateDebut());
      lien.setDateFin(sectionLienSectionXml.getDateFin());
      lien.setCid(sectionLienSectionXml.getCid());
      lien.setTitre(sectionLienSectionXml.getTitre());
      lien.setEtat(sectionLienSectionXml.getEtat());
      lien.setOrdre(sectionLienSectionXml.getOrdre());
      return lien;
  }

}
