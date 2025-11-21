package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.*;
import fr.gouv.lf.commons.impl.model.chrono.Chrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.commons.impl.model.chrono.dto.*;
import fr.gouv.lf.commons.impl.model.chrono.transformer.ChronoTransformer;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.core.coherence.VerificateurCoherenceKALI;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.*;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;
import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CalculChronoKALI extends AbstractReadProcessor {
  private static final Logger logger = LoggerFactory.getLogger(CalculChronoKALI.class);

  private static final String YYYY_MM_DD = "yyyy-MM-dd";

  private static final String SENS_SOURCE = "source";
  private static final String SENS_CIBLE = "cible";

  private static final String CHRONO_TEXT = "TEXT";
  private static final String CHRONO_SCTA = "SCTA";
  private static final String CHRONO_ARTI = "ARTI";

  private static final String ID_SOURCE_INCONNU = "UNKNOWN";
  private static final String ID_SOURCE_UNDEFINE = "UNDEFINE";

  private String altPath = null;

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor USE_CACHE = new PropertyDescriptor.Builder()
        .name("USE_CACHE").description("Use cache")
        .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final PropertyDescriptor HOST_ES = new PropertyDescriptor.Builder().name("HOST_ES")
        .description("Host es").addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true)
        .build();

  public static final PropertyDescriptor PORT_ES = new PropertyDescriptor.Builder().name("PORT_ES")
        .description("Port es").addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true)
        .build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
      properties.add(USE_CACHE);
      properties.add(HOST_ES);
      properties.add(PORT_ES);
      this.properties = Collections.unmodifiableList(properties);
  }

  /**
   * Extrait le contenu d'un fichier "structure de texte"
   *
   * @param context
   * @param session
   * @throws Exception
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_CHRONO_KALI.name(),
            null);

      GestionnaireCoherence gestionnaireCoherence = new GestionnaireCoherence();

      try {
        session.read(flowFile, in -> {
          ChronoDTO dto = calculChronoKALI(in, gestionnaireCoherence);

          Chrono es = ChronoTransformer.getInstance().dtoToEs(dto);
          traceur.marqueObjetES(es, flowFile);
          value.setValue(es);
        });
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, value);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier  " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();

  }

  protected ChronoDTO calculChronoKALI(InputStream in,
        GestionnaireCoherence gestionnaireCoherence) {
      StructureReader reader = new StructureReader();
      StructureXml xml = reader.process(in);

      // Récupère la nature du texte
      TexteXml tXML = ReaderUtils.getTexteXMLFromId(xml.getId(), rootDir, altPath);

      ChronoDTO chronoKALI = new ChronoDTO();

      // On récupère la date de publication du texte
      chronoKALI.setDatePublication(tXML.getDatePubli());

      // Mise à jour de la date d'indexation
      chronoKALI.setDateIndexation(new Date());

      // Lit le texte
      TexteStructure es = StructureTransformer.getInstance().transform(xml);
      chronoKALI.setCidTexte(es.getCid());

      // Récupère la liste des sections et articles de ce texte
      List<SectionXml> listeSections = new ArrayList<>();
      Map<String, SimpleArticle> mapArticles = ReaderUtils.extractArticlesEtParametreEntierModif(es,
            listeSections, rootDir, altPath, useCache, true);

      // Récupère la liste des textes
      List<TextesAgregesXml> listeTextes = litToutesLesVersionsDuTexte(xml);

      // Va construire l'objet chronoKALI à partir de ces listes
      traiteDonnees(chronoKALI, mapArticles, listeSections, tXML.getNature(), es.getCid(),
            listeTextes, tXML.getTitre(), tXML.getOriginePubli(), gestionnaireCoherence);

      return chronoKALI;
  }

  /**
   * Construit le chronoKALI d'un texte à partir de la liste de ses articles ou section ou texte
   *
   * @param articles
   * @param sections
   */
  private void traiteDonnees(ChronoDTO chronoKALII, Map<String, SimpleArticle> articles,
        List<SectionXml> sections, String natureTexte, String cidTexte,
        List<TextesAgregesXml> listeTextes, String titreTexte, String originePubli,
        GestionnaireCoherence gestionnaireCoherence) {
      // On charge les textes
      chargeChrono(chronoKALII, new ArrayList<Object>(Arrays.asList(listeTextes.toArray())),
            natureTexte, cidTexte, CHRONO_TEXT, titreTexte, originePubli, gestionnaireCoherence);
      // On charge les sections
      chargeChrono(chronoKALII, new ArrayList<Object>(Arrays.asList(sections.toArray())),
            natureTexte, cidTexte, CHRONO_SCTA, titreTexte, originePubli, gestionnaireCoherence);
      // On charge les articles
      chargeChrono(chronoKALII, new ArrayList<Object>(articles.values()), natureTexte, cidTexte,
            CHRONO_ARTI, titreTexte, originePubli, gestionnaireCoherence);
  }

  /**
   * Enrichie le chronoKALI à partir d'une list d'objets
   *
   * @param chronoKALI
   * @param objets
   * @param natureTexte
   * @param cidTexte
   */
  private void chargeChrono(ChronoDTO chronoKALI, List<Object> objets, String natureTexte,
        String cidTexte, String elementTraite, String titreTexte, String originePubli,
        GestionnaireCoherence gestionnaireCoherence) {
      // On traite les objets, objet cible par objet cible
      // en rajoutant les versions à la liste globale des versions
      for (Object objetCourantObject : objets) {
        LecteurChrono objetCourant = (LecteurChrono) objetCourantObject;

        VerificateurCoherenceKALI vc = new VerificateurCoherenceKALI(objetCourant,
              gestionnaireCoherence, natureTexte);

        // La date de début engendre systématiquement un évènement
        ajouteDateDebut(chronoKALI, objetCourant, natureTexte, cidTexte, elementTraite, vc);

        // Ajoute un évènement à la date de fin si elle existe
        // ajouteDateFin(chronoKALI, objetCourant, natureTexte, cidTexte, elementTraite, vc);
        // [ALM-540][Mantis-12777] : ne plus se referer de la date de fin, mais plutot ajouter un évènement pour les liens MODIFICATION, REMPLACE, DENONCIATION, ABROGE, PERIME
        ajouteEvenementModification(chronoKALI, objetCourant, natureTexte, cidTexte, elementTraite, vc);

        // Ajoute les évènement d'extension et d'élargissement
        ajouteExtensionEtElargissement(chronoKALI, objetCourant, natureTexte, cidTexte,
              elementTraite, vc);

        // Le traitement de l'objet est terminée, on consolide les vérification
        vc.termineAnalyseObjetEnCours();

      }
  }

  private void ajouteExtensionEtElargissement(ChronoDTO chronoKALI, LecteurChrono objetCourant,
        String natureTexte, String cidTexte, String elementTraite, VerificateurCoherenceKALI vc) {
      // On va parcourir tous les liens
      List<LienModification> lm = objetCourant.detailLectureChrono().getLienModifications();
      for (LienModification lmCourant : lm) {

        String idSource = lmCourant.getArticleId();
        String typeLien = lmCourant.getLinkType();

        // [ALM-540][Mantis-12777]: ne plus prendre la date de publication du texte, mais plutot la date de debut de l'article
        // Date datePublication = lmCourant.getDatePubliTexte();
        Date datePublication = objetCourant.detailLectureChrono().getDateDebut();

        // Si c'est un lien d'extension ou d'élargissement, on rajoute l'évènement au chronoKALI
        if (isLienEligible(typeLien) && !StringUtils.isEmpty(idSource)
              && isDateDefinie(datePublication)) {
          // Date datePublicationPlusUnJour =  ajouteUnJour(datePublication);
          ajouteEvenementDansArbre(chronoKALI, objetCourant, lmCourant, natureTexte, cidTexte,
                  elementTraite, datePublication, vc);
        }
      }
  }

  private Date ajouteUnJour(Date uneDate) {
      Calendar cal = Calendar.getInstance();
      cal.setTime(uneDate);
      cal.add(Calendar.DAY_OF_MONTH, 1);

      return cal.getTime();
  }

  /**
   * Ajoute un évènement pour la date de fin lorsqu'elle est présente
   *
   * @param chronoKALI
   * @param objetCourant
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajouteDateFin(ChronoDTO chronoKALI, LecteurChrono objetCourant, String natureTexte,
        String cidTexte, String elementTraite, VerificateurCoherenceKALI vc) {
      // Création d'un évènement si une date de fin existe
      Date dateFin = objetCourant.detailLectureChrono().getDateFin();
      if (isDateDefinie(dateFin)) {
        // On regarde si un lien de création existe pour en créer la source
        LienModification lienEtatFin = getLienEtatFin(objetCourant);
        if (lienEtatFin == null) {
            lienEtatFin = new LienModification();
            lienEtatFin.setLinkType(getTypeActionFinParEtatJuridique(
                  objetCourant.detailLectureChrono().getEtatJuridique()));
            lienEtatFin.setArticleId(ID_SOURCE_INCONNU);
            lienEtatFin.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());
            lienEtatFin.setTextTitle("Un texte d’une portée générale");
        }

        // On rajoute l'évènement de création de la version
        ajouteEvenementDansArbre(chronoKALI, objetCourant, lienEtatFin, natureTexte, cidTexte,
              elementTraite, dateFin, vc);
      }
  }

  /**
   * [ALM-1003][Mantis-13259]
   * Ajoute un évènement pour la version de l'article
   *
   * @param chronoKALI
   * @param objetCourant
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajoutEvementVersionArticle(ChronoDTO chronoKALI, LecteurChrono objetCourant, String natureTexte,
                              String cidTexte, String elementTraite, VerificateurCoherenceKALI vc) {
      LienModification lienCreation = getUnTypeDeLien(objetCourant, ModificationType.CREATION);
      if (lienCreation == null) {
        lienCreation = new LienModification();
        lienCreation.setLinkType("CREATION");
        lienCreation.setArticleId(ID_SOURCE_INCONNU);
        lienCreation.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());
        lienCreation.setTextTitle("Un texte d’une portée générale");
      }
      if(elementTraite.equals(CHRONO_ARTI)) {
        SimpleArticle article = (SimpleArticle) objetCourant;
        lienCreation.setArticleId(getUndefineID(article.getVersionArticle()));
      }

      // On rajoute l'évènement de REMPLACEMENT de la version uniquement si ce n'est pas la permière version
      if (!objetCourant.detailLectureChrono().isPremiereVersion()) {
        ajouteEvenementDansArbre(chronoKALI, objetCourant, lienCreation, natureTexte, cidTexte,
                elementTraite, objetCourant.detailLectureChrono().getDateDebut(), vc);
      }
  }

  /**
   * [ALM-540][Mantis-12777]
   * Ajoute un évènement pour les liens MODIFICATION, REMPLACE, DENONCIATION, ABROGE, PERIME
   *
   * @param chronoKALI
   * @param objetCourant
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajouteEvenementModification(ChronoDTO chronoKALI, LecteurChrono objetCourant, String natureTexte,
        String cidTexte, String elementTraite, VerificateurCoherenceKALI vc) {
      // On va parcourir tous les liens
      List<LienModification> lm = objetCourant.detailLectureChrono().getLienModifications();
      boolean linkFound = false;
      for (LienModification lmCourant : lm) {

        String idSource = lmCourant.getArticleId();
        String typeLien = lmCourant.getLinkType();
        Date datePublication = objetCourant.detailLectureChrono().getDateDebut();

        // Si c'est un lien MODIFICATION, REMPLACE, PERIME, DENONCIATION, ABROGE, on rajoute l'évènement au chronoKALI
        // [ALM-1003][Mantis-13259] ne plus tenir en compte de la nullité de l'id concernant les arti
        if (isLienIntermediareEligible(typeLien)
              && isDateDefinie(datePublication) && elementTraite.equals(CHRONO_ARTI)) {
            linkFound = true;
            if(StringUtils.isEmpty(idSource)){
              SimpleArticle article = (SimpleArticle) objetCourant;
              lmCourant.setArticleId(getUndefineID(article.getVersionArticle()));
            }
            ajouteEvenementDansArbre(chronoKALI, objetCourant, lmCourant, natureTexte, cidTexte,
                  elementTraite, datePublication, vc);
        }else if (isLienIntermediareEligible(typeLien) && !StringUtils.isEmpty(idSource)
                && isDateDefinie(datePublication)) {
            linkFound = true;
            ajouteEvenementDansArbre(chronoKALI, objetCourant, lmCourant, natureTexte, cidTexte,
                    elementTraite, datePublication, vc);
        }
      }

      //[ALM-1003][Mantis-13259] Ajouter toutes les versions, meme si pas de liens
      if(!linkFound && elementTraite.equals(CHRONO_ARTI)){
        ajoutEvementVersionArticle(chronoKALI, objetCourant, natureTexte,
                cidTexte, elementTraite, vc);
      }

  }

  /**
   * Détermine le type de l'action en fonction de l'état juridique Renvoi modifié par défaut
   *
   * @param etatJuridique
   * @return
   */
  private String getTypeActionFinParEtatJuridique(String etatJuridique) {
      switch (etatJuridique) {
      case "DENONCE":
        return ModificationType.DENONCIATION.getType();
      case "ABROGE":
        return ModificationType.ABROGATION.getType();
      case "PERIME":
        return ModificationType.PEREMPTION.getType();
      case "REMPLACE":
        return ModificationType.REMPLACEMENT.getType();
      }

      return ModificationType.MODIFICATION.getType();
  }

  /**
   * Retourne le premier lien de mise en état de fin en recherchant dans l'ordre suivant :
   * abrogatio, péremption et modification Si rien est trouvé, on retourne null
   *
   * @param objetCourant
   * @return
   */
  private LienModification getLienEtatFin(LecteurChrono objetCourant) {
      LienModification abrogation = getUnTypeDeLien(objetCourant, ModificationType.ABROGATION);
      if (abrogation != null) {
        return abrogation;
      }

      LienModification peremption = getUnTypeDeLien(objetCourant, ModificationType.PEREMPTION);
      if (peremption != null) {
        return peremption;
      }

      LienModification modification = getUnTypeDeLien(objetCourant, ModificationType.MODIFICATION);
      if (modification != null) {
        return modification;
      }

      return null;
  }

  /**
   * Créé un évènement de création à la date de début de l'objet Si un lien de création existe
   * alors associe la source du lien à l'évènement Seule la première version est considérée
   *
   * @param chronoKALI
   * @param objetCourant
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajouteDateDebut(ChronoDTO chronoKALI, LecteurChrono objetCourant,
        String natureTexte, String cidTexte, String elementTraite, VerificateurCoherenceKALI vc) {
      // On regarde si un lien de création existe pour en créer la source
      LienModification lienCreation = getUnTypeDeLien(objetCourant, ModificationType.CREATION);
      if (lienCreation == null) {
        lienCreation = new LienModification();
        lienCreation.setLinkType("CREATION");
        lienCreation.setArticleId(ID_SOURCE_INCONNU);
        lienCreation.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());
        lienCreation.setTextTitle("Un texte d’une portée générale");
      }

      // On rajoute l'évènement de création de la version uniquement si c'est la permière version
      if (objetCourant.detailLectureChrono().isPremiereVersion()) {
        ajouteEvenementDansArbre(chronoKALI, objetCourant, lienCreation, natureTexte, cidTexte,
              elementTraite, objetCourant.detailLectureChrono().getDateDebut(), vc);
      }
  }

  /**
   * Retourne le premier lien trouvé correspondant au type Null sinon
   *
   * @param objetCourant
   * @param type
   * @return
   */
  private LienModification getUnTypeDeLien(LecteurChrono objetCourant, ModificationType type) {
      // On parcourt chaque lien de modification
      List<LienModification> lm = objetCourant.detailLectureChrono().getLienModifications();
      for (LienModification lmCourant : lm) {
        String typeLien = lmCourant.getLinkType();
        String sensLien = lmCourant.getLinkOrientation();
        if ((type.getType().equals(typeLien)) && (SENS_SOURCE.equals(sensLien))) {
            return lmCourant;
        }
        if ((type.getReverseType().equals(typeLien)) && (SENS_CIBLE.equals(sensLien))) {
            return lmCourant;
        }
      }
      return null;
  }

  /**
   * Ajoute l'évènement dans l'arbre chronoKALI
   *
   * @param chronoKALI
   * @param objetCourant
   * @param lmCourant
   * @param vc
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajouteEvenementDansArbre(ChronoDTO chronoKALI, LecteurChrono objetCourant,
        LienModification lmCourant, String natureTexte, String cidTexte, String elementTraite,
        Date dateDebutVersion, VerificateurCoherenceKALI vc) {
      DetailContext detailParent = objetCourant.detailLectureChrono().getContext().getDetailParent(
            LegifranceDateUtils.getDate(objetCourant.detailLectureChrono().getDateDebut(),
                  YYYY_MM_DD),
            cidTexte);
      String idSource = lmCourant.getArticleId();
      String typeLien = lmCourant.getLinkType();
      String labelLien = lmCourant.getTextTitle();
      String sensLien = lmCourant.getLinkOrientation();

      // Récupère les infos du lien en cours
      vc.ajouteInfosLienCourant(lmCourant);

      // On détermine la date de version
      ModificationType typeAction = ModificationType.getTypePeuImporteSens(typeLien);

      String dateDebutVersionString = LegifranceDateUtils.getDate(dateDebutVersion, YYYY_MM_DD);
      String anneeVersion = dateDebutVersionString.substring(0, 4);

      String titreParent = detailParent.getTitre();
      String idParent = detailParent.getId();
      String cidParent = detailParent.getCid();

      // On raccroche l'élément dans l'abre en créant les noeuds nécessaires
      // et en renseignat les infos utiles

      // Les années
      RegroupementDTO regroupementCourant = (RegroupementDTO) ajouteElementDsArbreEtLeRetourne(
            chronoKALI, anneeVersion);
      regroupementCourant.setTitle(anneeVersion);

      // Les versions
      VersionDTO versionCourante = getVersion(dateDebutVersion, dateDebutVersionString,
            regroupementCourant);

      // Sources
      ArticleModificateurDTO sourcesCourantes = getSource(natureTexte, idSource, labelLien,
            versionCourante, lmCourant.getDateDebutCible());

      // Type d'action
      ActionChronoDTO actionsCourantes = (ActionChronoDTO) ajouteElementDsArbreEtLeRetourne(
            sourcesCourantes, typeAction.getType());
      actionsCourantes.setAction(typeAction);

      // Parent
      ParentChronoDTO parentCourant = getParentCourant(natureTexte, cidTexte, titreParent, idParent,
            actionsCourantes, detailParent);

      // On rajoute l'objet en feuille en bas de l'arbre
      CibleChronoDTO objetFeuille = getElementFeuille(natureTexte, cidTexte, objetCourant, idParent,
            cidParent, elementTraite, sensLien);
      switch (elementTraite) {
      case CHRONO_ARTI:
        String idOrdreArticle = Long.toString(objetCourant.detailLectureChrono().getNumeroOrdre())
              + "_" + objetCourant.detailLectureChrono().getId();
        parentCourant.getArticlesCibles().put(idOrdreArticle, objetFeuille);
        break;
      case CHRONO_SCTA:
        parentCourant.getSectionsCibles().put(objetCourant.detailLectureChrono().getId(),
              objetFeuille);
        break;
      case CHRONO_TEXT:
        parentCourant.setTexteCible(objetFeuille);
        break;
      default:
      }
  }

  private VersionDTO getVersion(Date dateDebutVersion, String dateDebutVersionString,
        RegroupementDTO regroupementCourant) {
      VersionDTO versionCourante = (VersionDTO) ajouteElementDsArbreEtLeRetourne(
            regroupementCourant, dateDebutVersionString);
      versionCourante.setDateDebut(dateDebutVersion);
      return versionCourante;
  }

  private ArticleModificateurDTO getSource(String natureTexte, String idSource, String labelLien,
        VersionDTO versionCourante, Date dateDebutSource) {
      ArticleModificateurDTO sourcesCourantes = (ArticleModificateurDTO) ajouteElementDsArbreEtLeRetourne(
            versionCourante, idSource);
      sourcesCourantes.setId(idSource);
      sourcesCourantes.setTitle(labelLien);
      sourcesCourantes.setDateDebutCible(dateDebutSource);
      sourcesCourantes.setNature(natureTexte);

      return sourcesCourantes;
  }

  private ParentChronoDTO getParentCourant(String natureTexte, String cidTexte, String titreParent,
        String idParent, ActionChronoDTO actionsCourantes, DetailContext contextParent) {
      SimpleDateFormat formatter = new SimpleDateFormat(YYYY_MM_DD);
      ParentChronoDTO parentCourant = (ParentChronoDTO) ajouteElementDsArbreEtLeRetourne(
            actionsCourantes, idParent);
      parentCourant.setName(titreParent);
      parentCourant.setCidText(cidTexte);
      parentCourant.setId(idParent);
      parentCourant.setCid(contextParent.getCid());
      parentCourant.setNature(natureTexte);
      try {
        parentCourant.setDateDebut(formatter.parse(contextParent.getDebut()));
      } catch (ParseException e) {
        // En cas de problème, on indique juste l'erreur et on laisse la date à null
        logger.error("Date du context au mauvais format", e);
      }
      return parentCourant;
  }

  private CibleChronoDTO getElementFeuille(String natureTexte, String cidTexte,
        LecteurChrono elementCourant, String idParent, String cidParent, String typeCible, String sensLien) {
      CibleChronoDTO articleFeuille = new CibleChronoDTO();
      articleFeuille.setId(elementCourant.detailLectureChrono().getId());
      articleFeuille.setCid(elementCourant.detailLectureChrono().getCid());
      articleFeuille.setIdParent(idParent);
      articleFeuille.setCidParent(cidParent);
      articleFeuille.setCidText(cidTexte);
      articleFeuille.setNature(natureTexte);
      articleFeuille.setSens(sensLien);
      articleFeuille.setName(elementCourant.detailLectureChrono().getNum());
      articleFeuille.setDateDebut(elementCourant.detailLectureChrono().getDateDebut());
      articleFeuille.setDateFin(elementCourant.detailLectureChrono().getDateFin());
      if (CHRONO_TEXT.equals(typeCible)) {
        articleFeuille.setPath(cidTexte);
      } else {
        articleFeuille.setPath(
              cidTexte + elementCourant.detailLectureChrono().getContext().getPathSansTexte() + "/"
                    + elementCourant.detailLectureChrono().getCid());
      }
      return articleFeuille;
  }

  /**
   * Ajoute une élément au noeud s'il n'existe pas et dans tous les cas, retourne cet élément
   *
   * @param noeudArbre
   * @param clef
   * @return
   */
  private ChronoArbre ajouteElementDsArbreEtLeRetourne(ChronoArbre noeudArbre, String clef) {
      if (!noeudArbre.clefExiste(clef)) {
        noeudArbre.ajouteElementVide(clef);
      }
      return noeudArbre.getElementByClef(clef);
  }

  /**
   * Indique si le lien est éligible
   *
   * @param type
   * @return
   */
  private boolean isLienEligible(String type) {
      if ((ModificationType.EXTENSION.getType().equals(type))
            || (ModificationType.EXTENSION.getReverseType().equals(type))) {
        return true;
      }
      if ((ModificationType.ELARGISSEMENT.getType().equals(type))
            || (ModificationType.ELARGISSEMENT.getReverseType().equals(type))) {
        return true;
      }

      return false;
  }

  /**
   * Indique si le lien est éligible  MODIFICATION, REMPLACE, PERIME, DENONCIATION, ABROGE
   *
   * @param type
   * @return
   */
  private boolean isLienIntermediareEligible(String type) {
      if ((ModificationType.MODIFICATION.getType().equals(type)) || (ModificationType.MODIFICATION.getReverseType().equals(type))
        || (ModificationType.PEREMPTION.getType().equals(type)) || (ModificationType.PEREMPTION.getReverseType().equals(type))
        || (ModificationType.REMPLACEMENT.getType().equals(type)) || (ModificationType.REMPLACEMENT.getReverseType().equals(type))
        || (ModificationType.DENONCIATION.getType().equals(type)) || (ModificationType.DENONCIATION.getReverseType().equals(type))
        || (ModificationType.ABROGATION.getType().equals(type)) || (ModificationType.ABROGATION.getReverseType().equals(type))) {
        return true;
      }
      return false;
  }

  /**
   * Lit le détail de toutes les versions du texte
   *
   * @param structureTexte
   * @return
   */
  private List<TextesAgregesXml> litToutesLesVersionsDuTexte(StructureXml structureTexte) {
      List<TextesAgregesXml> versionsTexte = new ArrayList<>();
      List<String> idsTextes = litIDsVersions(structureTexte);

      // On va lire chaque versions
      for (String idCourant : idsTextes) {
        TextesAgregesXml texteAgrege = new TextesAgregesXml();
        DetailLectureChrono dlc = new DetailLectureChrono();

        // On lit les 2 fichiers
        TexteXml versionsCourante = ReaderUtils.getTexteXMLFromId(idCourant, rootDir, altPath);
        StructureXml structureCourante = ReaderUtils.getStructureXMLFromId(idCourant, rootDir,
              altPath);

        // On créé un objet de context pour la compatibilité avc le reste
        Context context = new Context();
        DetailContext detailText = new DetailContext(versionsCourante.getDateDebut(),
              versionsCourante.getDateFin(), versionsCourante.getTitre(), "",
              versionsCourante.getCid(), versionsCourante.getId());
        context.getTitreTxt().add(detailText);

        // On créé l'objet de retour
        dlc.setId(idCourant);
        dlc.setDateDebut(versionsCourante.getDateDebut());
        dlc.setDateFin(versionsCourante.getDateFin());
        dlc.setContext(context);
        dlc.setNum(versionsCourante.getTitre());
        dlc.setCid(versionsCourante.getCid());
        dlc.setVersionPrecedente(versionsCourante.getVersionPrecedente());
        dlc.setEtatJuridique(versionsCourante.getEtat());
        dlc.setLienModifications(structureCourante.getLienModifications());

        texteAgrege.setDetailLectureChrono(dlc);

        versionsTexte.add(texteAgrege);
      }

      return versionsTexte;
  }

  private List<String> litIDsVersions(StructureXml structureTexte) {
      List<String> listeIDs = new ArrayList<>();

      for (StructureVersionXml versionCourante : structureTexte.getVersions()) {
        String idCourant = versionCourante.getLiensVersion().getId();
        if ((idCourant != null) && (idCourant.startsWith("KALI"))) {
            listeIDs.add(idCourant);
        }
      }

      return listeIDs;
  }

  /**
   * Détermine si une date est définie, à savoir elle est non null et son année est différente de
   * 2999.
   *
   * @param uneDate
   * @return
   */
  private boolean isDateDefinie(Date uneDate) {
      if (uneDate == null) {
        return false;
      }
      Calendar cal = Calendar.getInstance();
      cal.setTime(uneDate);

      return (cal.get(Calendar.YEAR) != 2999);
  }

  /**
   * Construit un ID pour les version qui n'ont pas d'ID
   *
   * @param versionNum
   * @return
   */
  private String getUndefineID(String versionNum){
      String version = ID_SOURCE_UNDEFINE;
      if(isNumeric(versionNum) && !versionNum.equals("1.0")){
        version += versionNum.replace(".0","").replace(".","");
      }
      return version;
  }

  private boolean isNumeric(String strNum) {
      if (StringUtils.isEmpty(strNum)) {
        return false;
      }
      try {
        double d = Double.parseDouble(strNum);
      } catch (NumberFormatException nfe) {
        return false;
      }
      return true;
  }

}
