package fr.gouv.lf.pipeline.injector.core.reader.delta_mode;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.tools.DeltaModeTools;
import fr.gouv.lf.pipeline.injector.core.tools.XmlTools;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementStorageEnum;
import fr.gouv.lf.pipeline.injector.model.debat.DebatXml;
import fr.gouv.lf.pipeline.injector.model.delta_mode.XmlDatas;
import fr.gouv.lf.pipeline.injector.model.delta_mode.XmlDeletionDatas;

public class FileReader {

  private static final Logger LOGGER = LoggerFactory.getLogger(FileReader.class);
  /**
   * Constructeur
   */
  public FileReader() {
      // NOP
  }

  /**
   * Lit le fichier et retourne un objet contenant les données lues
   *
   * @param datas
   *           Objet à remplir
   * @param fileToRead
   *           Fichier à lire
   * @param sourcePath
   *           Chemin source
   * @param stockPath
   *           Chemin vers le stock
   * @param bureautiquePath
   *           Chemin vers les fichiers bureautiques de l'archive
   * @param debatPdfPath
   *           Chemin vers les fichiers PDF des débats
   * @param circulairePdfPath
   *           Chemin vers les fichiers PDF des circulaires
   * @param circulaireXmlPath
   *           Chemin vers les fichiers XML des circulaires
   * @throws DeltaModeException
   */
  public void readFile(final XmlDatas datas, Path fileToRead, String sourcePath, String stockPath,
        String bureautiquePath, String debatPdfPath, String circulairePdfPath,
        String circulaireXmlPath) throws DeltaModeException {
      String filename = fileToRead.toFile().getName();
      Path resourcePath = null;
      TypeElementEnum elementType = XmlTools.getTypeElementFromFilename(filename);
      FondsEnum elementFund = TypeElementEnum.ANQUE_SENQUE.equals(elementType) ? FondsEnum.ANQUE_SENQUE : XmlTools.getFondsFromFilename(filename);
      String elementId = filename.substring(0, filename.indexOf('.'));
      Set<String> containersId = null;
      Set<String> textIdentifiers = new HashSet<>();
      Set<String> computedIdentifiers = new HashSet<>();

      datas.setFilepath(fileToRead);
      datas.setFilename(filename);
      datas.setFonds(elementFund);
      datas.setType(elementType);
      datas.setId(elementId);
      datas.setContainersId(containersId);
      datas.setTextIdentifiers(textIdentifiers);
      datas.setComputedIdentifiers(computedIdentifiers);

      if (TypeElementEnum.JOPDF.equals(elementType) || TypeElementEnum.PDF_DEBAT.equals(elementType)
            || TypeElementEnum.BUREAUTIQUE_ACCO.equals(elementType)
            || TypeElementEnum.PDF_CIRCULAIRE.equals(elementType)
            || TypeElementEnum.RESOURCE_XML.equals(elementType)
            || TypeElementEnum.PDF_QUESTIONS_ECRITES.equals(elementType)
            || TypeElementEnum.PDF_BOCC.equals(elementType)
            || TypeElementEnum.PDF_BODMR.equals(elementType)
            || TypeElementEnum.LEGI_KALI_PDF.equals(elementType)
            || TypeElementEnum.LIEN_SP.equals(elementType)) {
        String filepath = fileToRead.toFile().getAbsolutePath();
        if (filepath.startsWith(bureautiquePath)) {
            filepath = filepath.replace(bureautiquePath, "");
        } else if (filepath.startsWith(circulairePdfPath)) {
            filepath = filepath.replace(circulairePdfPath, "");
        }

        filepath = filepath.replace(sourcePath, "");
        resourcePath = Paths.get(filepath);
        datas.setResourcePath(resourcePath);
        LOGGER.debug("Ajout de {} aux datas pour le fichier {}", resourcePath, filepath);
      } else if (TypeElementEnum.ABROGATION_CIRCULAIRE.equals(elementType)) {
        // Lecture du fichier contenant les circulaires à supprimer
        List<String> lines = DeltaModeTools.readFileLines(fileToRead.toFile().getAbsolutePath());
        datas.setFileContent(lines);
      } else {
        Document document = XmlTools.parseDocument(fileToRead, elementFund);
        LOGGER.debug("Document issu du parsing du fichier {} pour le fonds {} (n'est pas nul: {})", fileToRead, elementFund, document != null);
        String textId = null;
        String textCid = XmlTools.getCidTexte(document, elementType, elementFund);
        LOGGER.debug("textCid {} issu du parsing du fichier {} pour le fonds {}", textCid, fileToRead, elementFund);
        String cid = XmlTools.getCid(document, elementType, elementFund);
        LOGGER.debug("cid {} issu du parsing du fichier {} pour le fonds {}", cid, fileToRead, elementFund);

        datas.setDocument(document);
        datas.setTextCid(textCid);
        datas.setCid(cid);
        XmlTools.getDateDebut(document, elementType, elementId).ifPresent(datas::setDateDebut);
        XmlTools.getDateFin(document, elementType, elementId).ifPresent(datas::setDateFin);

        try {
            containersId = XmlTools.getIdConteneurs(document, elementType, elementFund);

            if (FondsEnum.JORF.equals(elementFund)) {
              textIdentifiers.add(textCid + "_" + XmlTools.DEFAULT_JORF_DATE);

              if (containersId != null && !containersId.isEmpty()) {
                  String containerId = containersId.iterator().next();
                  String elementUrl = XmlTools.idToRelativeFilepath(containerId);
                  String source = XmlTools.findXmlOrCidFileSource(sourcePath, stockPath,
                        containerId, false);
                  Document containerDocument = XmlTools
                        .parseDocument(Paths.get(source, elementUrl), FondsEnum.JORF);
                  String containerTitle = XmlTools.getTitreConteneur(containerDocument,
                        TypeElementEnum.CONTENEUR, FondsEnum.JORF);
                  if (containerTitle != null
                        && (containerTitle.startsWith(XmlTools.JOCE_TITLE_START)
                              || containerTitle.startsWith(XmlTools.JOUE_TITLE_START))) {
                    datas.setJoceContainer(true);
                  }
              }
            } else if (FondsEnum.LEGI.equals(elementFund)) {
              textId = XmlTools.getIdTexteLegi(document, elementType, elementFund);
              textIdentifiers = XmlTools.getLegiIdentifiers(textCid, sourcePath, stockPath);
              computedIdentifiers = XmlTools.getLegiIdentifiersWithDate(textCid, sourcePath,
                    stockPath);
            } else if (FondsEnum.KALI.equals(elementFund)) {
              for (String idConteneur : containersId) {
                  textIdentifiers.addAll(
                        XmlTools.getKaliTextIdentifiers(idConteneur, sourcePath, stockPath));
              }
              if ((TypeElementEnum.ARTICLE.equals(elementType))
                    || (TypeElementEnum.SECTION_TA.equals(elementType))) {
                  textId = XmlTools.getIdTexteKali(document, elementType, elementFund);
              }
            } else if (FondsEnum.ACCO.equals(elementFund)) {
              resourcePath = Paths
                    .get(XmlTools.getCheminFichierBureautique(document, elementType, elementFund));
            } else if (FondsEnum.ANSE.equals(elementFund)
                  && TypeElementEnum.TEXTE.equals(elementType)) {
              DebatXml debatXml = ReaderUtils.getDebatXmlFromUrl(fileToRead.toString());

              resourcePath = Paths.get(debatPdfPath,
                    XmlTools.calculateDebatFilepath(debatXml.getDateParution(),
                          debatXml.getTypeAssemblee(), debatXml.getAttachmentUrl()));

              textId = elementId;
              datas.setTextCid(elementId);
              String originPath = XmlTools.calculateDebatOriginFilepath(debatXml.getDateParution(),
                    debatXml.getTypeAssemblee(), debatXml.getNumeroParution(),
                    debatXml.getAnneeParution(), debatXml.getAttachmentUrl());

              datas.setOriginResourcePath(Paths.get(sourcePath, originPath));
            } else if (TypeElementEnum.TEXTE.equals(elementType) && textIdentifiers.isEmpty()) {
              textIdentifiers.add(elementId);
            } else if (TypeElementEnum.CIRCULAIRE.equals(elementType)) {
              // récupération de l'état
              datas.setState(XmlTools.getEtat(document, elementType, elementFund));

              // récupération du nom du fichier pdf
              resourcePath = DeltaModeTools.joinFilepath(circulairePdfPath,
                    XmlTools.getCheminFichierPdfCirculaire(document, elementType, elementFund));

              // chemin original du fichier
              datas.setOriginResourcePath(
                    Paths.get(fileToRead.toFile().getAbsolutePath().replace(sourcePath, "")));
            }

            datas.setContainersId(containersId);
            datas.setTextIdentifiers(textIdentifiers);
            datas.setComputedIdentifiers(computedIdentifiers);
            datas.setTextId(textId);
            datas.setResourcePath(resourcePath);
        } catch (DeltaModeException e) {
            throw new DeltaModeException(e);
        }
      }
  }

  /**
   * Lit le fichier et retourne un objet contenant les données lues (données requises selon les
   * index/type/fonds)
   *
   * @param datas
   *           Objet à remplir
   * @param fileToRead
   *           Fichier à lire
   * @param sourcePath
   *           Chemin source
   * @param stockPath
   *           Chemin vers le stock
   * @param bureautiquePath
   *           Chemin vers les fichiers bureautiques de l'archive
   * @param circulairePdfPath
   *           Chemin vers les fichiers PDF des circulaires
   * @throws DeltaModeException
   */
  public void readDeletedFile(final XmlDeletionDatas datas, Path fileToRead, String sourcePath,

        String stockPath, String bureautiquePath, String circulairePdfPath)
        throws DeltaModeException {
      String filename = fileToRead.normalize().toFile().getName();
      FondsEnum elementFund = XmlTools.getFondsFromFilename(filename);
      TypeElementEnum elementType = XmlTools.getTypeElementFromFilename(filename);
      String elementId = filename.substring(0, filename.indexOf('.'));

      datas.setId(elementId);
      datas.setFonds(elementFund);
      datas.setType(elementType);
      datas.setFilepath(fileToRead);

      if (TypeElementEnum.JOPDF.equals(elementType) || TypeElementEnum.PDF_DEBAT.equals(elementType)
        || TypeElementEnum.PDF_QUESTIONS_ECRITES.equals(elementType)
            || TypeElementEnum.BUREAUTIQUE_ACCO.equals(elementType)
            || TypeElementEnum.PDF_CIRCULAIRE.equals(elementType)) {
        String filepath = fileToRead.toFile().getAbsolutePath();
        if (filepath.startsWith(bureautiquePath)) {
            filepath = filepath.replace(bureautiquePath, "");
        } else if (filepath.startsWith(circulairePdfPath)) {
            filepath = filepath.replace(circulairePdfPath, "");
        }

        filepath = filepath.replace(sourcePath, "");
        Path resourcePath = Paths.get(filepath);
        datas.setResourcePath(resourcePath);
      } else {
        try {
            Path stockFile = Paths
                  .get(fileToRead.toFile().getAbsolutePath().replace(sourcePath, stockPath))
                  .normalize();

            Document document = null;
            String textCid = null;
            String cid = null;

            if (stockFile.toFile().exists()) {
              document = XmlTools.parseDocument(stockFile, null);
              textCid = XmlTools.getCidTexte(document, elementType, elementFund);
              cid = XmlTools.getCid(document, elementType, elementFund);
            } else {
              // On indique que le fichier est manquant
              datas.setStockFileManquant(true);
            }

            datas.setCid(cid);

            // Traitements spécifiques selon le type de l'élément
            // et le fonds
            if (FondsEnum.ACCO.equals(elementFund)) {
              datas.setResourcePath(Paths.get(
                    XmlTools.getCheminFichierBureautique(document, elementType, elementFund)));
            } else if (TypeElementEnum.TEXTE.equals(elementType)) { // Texte
              if (FondsEnum.JORF.equals(elementFund)) {
                  datas.addComputedIdentifier(
                        elementId.concat("_").concat(XmlTools.DEFAULT_JORF_DATE));
              } else if (FondsEnum.LEGI.equals(elementFund)) {
                  datas.setCid(textCid);
              }
            } else if (TypeElementEnum.ARTICLE.equals(elementType)
                  && FondsEnum.LEGI.equals(elementFund)) {
              datas.setTextCid(textCid);
            } else if (TypeElementEnum.SECTION_TA.equals(elementType)) { // Sections
              datas.setId(filename);
            } else if (TypeElementEnum.CIRCULAIRE.equals(elementType)) {
              stockFile = DeltaModeTools.joinFilepath(TypeElementStorageEnum.CIRCULAIRE.getPath(),
                    stockFile.toString().replace(stockPath, ""));
              stockFile = Paths.get(stockPath, stockFile.toString());
              document = XmlTools.parseDocument(stockFile, FondsEnum.CIRCULAIRE);

              elementId = XmlTools.getCirculaireIdFromCirculaireFilename(filename);
              datas.setId(elementId);

              // récupération du nom du fichier pdf
              Path relativePath = DeltaModeTools.joinFilepath(circulairePdfPath.toString(),
                    XmlTools.getCheminFichierPdfCirculaire(document, elementType, elementFund)
                          .toString());

              datas.setResourcePath(relativePath);
            }
        } catch (Exception e) {
            throw new DeltaModeException(e);
        }
      }
  }

  /**
   * Recherche dans le fichier XML fournit la date de début et de fin de l'élément.
   *
   * @param xmlPath
   *           chemin vers le fichier XML
   * @param elementType
   *           type d'élément {@link TypeElementEnum} contenu dans le fichier XML
   * @param elementId
   *           identifiant de l'élément qui sera tracé dans les logs
   * @return un optional contenant la période si les deux dates de début et fin ont été trouvées,
   *         autrement un optional vide
   * @throws DeltaModeException
   *            si le document XML n'a pas pu être analysé
   */
  public Optional<DatePeriod> extractElementPeriodFromXml(Path xmlPath,
        TypeElementEnum elementType, String elementId) throws DeltaModeException {
      DatePeriod elementPeriod = null;
      if (xmlPath.toFile().isFile()) {
        Document document = XmlTools.parseDocument(xmlPath, null);
        Date dateDebut = XmlTools.getDateDebut(document, elementType, elementId).orElse(null);
        Date dateFin = XmlTools.getDateFin(document, elementType, elementId).orElse(null);
        if (dateDebut != null && dateFin != null) {
            elementPeriod = new DatePeriod(dateDebut, dateFin);
        }
      }
      return Optional.ofNullable(elementPeriod);
  }

}
