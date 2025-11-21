package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.StructureLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;

public class StructureTransformer implements XmlToEsTransformer<StructureXml, TexteStructure> {

  /**
   * Constructeur privé
   */
  private StructureTransformer() {
      // NOP
  }

  private static class StructureTransformerHolder {
      private StructureTransformerHolder() {
        // NOP
      }

      private static final StructureTransformer instance = new StructureTransformer();
  }

  public static StructureTransformer getInstance() {
      return StructureTransformerHolder.instance;
  }

  public TexteStructure transform(StructureXml xml) {
      if (xml == null) {
        return null;
      }

      TexteStructure es = new TexteStructure();

      // Transfert d'attributs simples
      es.setId(xml.getId());
      es.setCid(xml.getCid());
      es.setUrl(xml.getUrl());
      es.setOrigine(xml.getOrigine());
      es.setNature(xml.getNature());
      if(StringUtils.isNotEmpty(xml.getAncienId())) {
        es.setAncienId(xml.getAncienId());
      }

      // Construction
      List<StructureLien> liensTextes = new ArrayList<>();
      if (!xml.getLiensArticle().isEmpty()) {
        for (StructureLienArticleXml xmlLienArticle : xml.getLiensArticle()) {
            liensTextes.add(transform(xmlLienArticle));
        }
      }
      if (!xml.getLiensSection().isEmpty()) {
        for (StructureLienSectionXml xmlLienSection : xml.getLiensSection()) {
            liensTextes.add(transform(xmlLienSection));
        }
      }
      for (StructureVersionXml version : xml.getVersions()) {
        es.getVersions().add(transform(version));
      }
      es.getLiensTextes().addAll(liensTextes);

      if(StringUtils.isNotEmpty(xml.getLibelle())) {
        es.setLibelle(xml.getLibelle());
      }

      return es;
  }

  private StructureVersion transform(StructureVersionXml versionXml) {
      StructureVersion version = new StructureVersion();
      version.setDateDebut(versionXml.getLiensVersion().getDateDebut());
      version.setDateFin(versionXml.getLiensVersion().getDateFin());
      version.setEtat(versionXml.getEtat());
      version.setId(versionXml.getLiensVersion().getId());
      version.setVersion(versionXml.getLiensVersion().getVersion());
      return version;
  }

  private StructureLienArticle transform(StructureLienArticleXml xml) {
      StructureLienArticle es = new StructureLienArticle();

      es.setId(xml.getId());
      es.setUrl(xml.getUrl());
      es.setDateDebut(xml.getDateDebut());
      es.setDateFin(xml.getDateFin());
      es.setEtat(xml.getEtat());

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
      es.setEtat(xml.getEtat());
      es.setOrdre(xml.getOrdre());

      return es;
  }

  /**
   * Methode permettant de mettre a jour un objet de type {@link FlatTexte} avec un
   * libelle si celui-ci est extrait par {@link TexteReader} depuis le fichier de version
   * associe au texte structure de type KALITEXT.
   *
   * @param altPath Chemin des fichiers (si mode Delta active).
   * @param rootDir Chemin de stockage des fichiers XML.
   * @param flatTexte Objet de type {@link FlatTexte} a mettre a jour, genere suite
   * a serialisation du fichier XML avec {@link TexteReader}.
   */
  public void updateFlatTexteWithRelevantLabel(String altPath, String rootDir, FlatTexte flatTexte) {
    String id = flatTexte.getId();
    if (StringUtils.isNotEmpty(id)) {
      // Recuperation de la version correspond au texte structure cible.
      TexteXml versionXml = ReaderUtils.getTexteXMLFromId(id, rootDir, altPath);
      if (versionXml != null) {
        // Choix du libelle d'extension.
        if (StringUtils.isNotEmpty(versionXml.getLibelleExtension())
            && StringUtils.isEmpty(versionXml.getLibelleElargissement())) {
          flatTexte.setLibelleExtension(versionXml.getLibelleExtension());
          // Choix du libelle d'elargissement.
        } else if (StringUtils.isEmpty(versionXml.getLibelleExtension())
            && StringUtils.isNotEmpty(versionXml.getLibelleElargissement())) {
          flatTexte.setLibelleElargissement(versionXml.getLibelleElargissement());
          // Si tous les deux presents, affichage des deux libelles.
        } else if (StringUtils.isNotEmpty(versionXml.getLibelleExtension())
            && StringUtils.isNotEmpty(versionXml.getLibelleElargissement())) {
          flatTexte.setLibelleExtension(versionXml.getLibelleExtension());
          flatTexte.setLibelleElargissement(versionXml.getLibelleElargissement());
        }
      }
    }
  }


}
