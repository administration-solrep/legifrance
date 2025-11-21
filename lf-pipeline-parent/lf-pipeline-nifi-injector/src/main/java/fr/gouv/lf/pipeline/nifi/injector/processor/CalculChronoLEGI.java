package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Context;
import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.DetailLectureChrono;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.chrono.Chrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ChronoArbre;
import fr.gouv.lf.commons.impl.model.chrono.dto.ChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.CibleChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ParentChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import fr.gouv.lf.commons.impl.model.chrono.transformer.ChronoTransformer;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.TextesAgregesXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;
import src.main.java.fr.gouv.lf.pipeline.injector.core.coherence.VerificateurCoherenceLEGI;

public class CalculChronoLEGI extends CalculChronoGeneral {
  private static final Logger logger = LoggerFactory.getLogger(CalculChronoLEGI.class);

  private static final String YYYY_MM_DD = "yyyy-MM-dd";

  private static final String SENS_SOURCE = "source";
  private static final String SENS_CIBLE = "cible";

  private static final String CHRONO_TEXT = "TEXT";
  private static final String CHRONO_SCTA = "SCTA";
  private static final String CHRONO_ARTI = "ARTI";

  private static final String ID_SOURCE_INCONNU = "UNKNOWN";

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

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_CHRONO_LEGI.name(),
            null);
      GestionnaireCoherence gestionnaireCoherence = new GestionnaireCoherence();
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              ChronoDTO dto = calculChronoLEGI(in, gestionnaireCoherence);

              Chrono es = ChronoTransformer.getInstance().dtoToEs(dto);
              traceur.marqueObjetES(es, flowFile);
              value.setValue(es);
            }

        });

        // On va sauvegarder les anomalies détéctées
        traiteListeAnomalies(gestionnaireCoherence, session, context, HOST_ES, PORT_ES);
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, value);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier  " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();

  }

  protected ChronoDTO calculChronoLEGI(InputStream in,
        GestionnaireCoherence gestionnaireCoherence) {
      StructureReader reader = new StructureReader();
      StructureXml xml = reader.process(in);

      // Récupère la nature du texte
      TexteXml tXML = ReaderUtils.getTexteXMLFromId(xml.getId(), rootDir, altPath);

      ChronoDTO chronoLEGI = new ChronoDTO();

      // On récupère la date de publication du texte
      chronoLEGI.setDatePublication(tXML.getDatePubli());

      // Mise à jour de la date d'indexation
      chronoLEGI.setDateIndexation(new Date());

      // Lit le texte
      TexteStructure es = StructureTransformer.getInstance().transform(xml);
      chronoLEGI.setCidTexte(es.getCid());

      // Récupère la liste des sections et articles de ce texte
      List<SectionXml> listeSections = new ArrayList<>();
      Map<String, SimpleArticle> mapArticles = ReaderUtils.extractArticlesEtParametreEntierModif(es,
            listeSections, rootDir, altPath, useCache, true);

      // Récupère la liste des textes
      List<TextesAgregesXml> listeTextes = litToutesLesVersionsDuTexte(xml);

      // Va construire l'objet chronoLEGI à partir de ces listes
      traiteDonnees(chronoLEGI, mapArticles, listeSections, tXML.getNature(), es.getCid(),
            listeTextes, tXML.getTitre(), tXML.getOriginePubli(), gestionnaireCoherence);

      if (MapUtils.isEmpty(chronoLEGI.getChronoLEGI())) {
        logger.warn("Le chronolegi du texte {} ne contient pas de regroupement", es.getCid());
      }
      return chronoLEGI;
  }

  /**
   * Construit le chronoLEGI d'un texte à partir de la liste de ses articles ou section ou texte
   *
   * @param articles
   * @param sections
   */
  private void traiteDonnees(ChronoDTO chronoLEGI, Map<String, SimpleArticle> articles,
        List<SectionXml> sections, String natureTexte, String cidTexte,
        List<TextesAgregesXml> listeTextes, String titreTexte, String originePubli,
        GestionnaireCoherence gestionnaireCoherence) {
      // On charge les textes
      chargeChrono(chronoLEGI, new ArrayList<Object>(Arrays.asList(listeTextes.toArray())),
            natureTexte, cidTexte, CHRONO_TEXT, titreTexte, originePubli, gestionnaireCoherence);
      // On charge les sections
      chargeChrono(chronoLEGI, new ArrayList<Object>(Arrays.asList(sections.toArray())),
            natureTexte, cidTexte, CHRONO_SCTA, titreTexte, originePubli, gestionnaireCoherence);
      // On charge les articles
      chargeChrono(chronoLEGI, new ArrayList<Object>(articles.values()), natureTexte, cidTexte,
            CHRONO_ARTI, titreTexte, originePubli, gestionnaireCoherence);
  }

  /**
   * Enrichie le chronoLEGI à partir d'une list d'objets
   *
   * @param chronoLEGI
   * @param objets
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void chargeChrono(ChronoDTO chronoLEGI, List<Object> objets, String natureTexte,
        String cidTexte, String elementTraite, String titreTexte, String originePubli,
        GestionnaireCoherence gestionnaireCoherence) {
      // On traite les objets, objet cible par objet cible
      // en rajoutant les versions à la liste globale des versions

    // la liste des articles qui sont mort_ne
    List<LecteurChrono> articlesMortNe = new ArrayList<LecteurChrono>();

      for (Object objetCourantObject : objets) {
        LecteurChrono objetCourant = (LecteurChrono) objetCourantObject;

        // On regarde chaque version de chaque objet
        List<LienModification> lm = objetCourant.detailLectureChrono().getLienModifications();

        // On ignore les morts-nés
        if (!"MODIFIE_MORT_NE".equals(objetCourant.detailLectureChrono().getEtatJuridique())) {

            // Ajoute un lien de versement JORF vers LEGI si c'est la v1.0 et qu'on est pas dans un
            // code
            ajouteLienVersionInitiale(lm, objetCourant, natureTexte, titreTexte, originePubli,
                  elementTraite);

            // [ALM-477][MAntis-12720] ajouter les version initiale quand la V1.0 est un mort_ne
            if(elementTraite.equals(CHRONO_ARTI) && articlesMortNe.size()>0) {
              ajouterLienVInitialeSiV1MortNe(lm, objetCourant, natureTexte, titreTexte, originePubli, elementTraite, articlesMortNe);
            }

            // On va traiter les autres liens

            // On récupère les infos utiles
            DetailContext detailParent = objetCourant.detailLectureChrono().getContext()
                  .getDetailParent(
                        LegifranceDateUtils.getDate(
                              objetCourant.detailLectureChrono().getDateDebut(), YYYY_MM_DD),
                        cidTexte);
            // Prépare un vérificateur pour l'objet courant
            VerificateurCoherenceLEGI vc = new VerificateurCoherenceLEGI(objetCourant, detailParent,
                  gestionnaireCoherence, natureTexte);
            boolean objetAjoute = false;
            for (LienModification lmCourant : lm) {

              String idSource = lmCourant.getArticleId();
              String typeLien = lmCourant.getLinkType();
              String sensLien = lmCourant.getLinkOrientation();

              // Si c'est un lien d'historique valide, on rajoute la version au chronoLEGI
              // Et on en enrichi les éléments
              if (isLienEligible(typeLien, sensLien) && !StringUtils.isEmpty(idSource)) {
                  ajouteEvenementDansArbre(chronoLEGI, objetCourant, lmCourant, vc, natureTexte,
                        cidTexte, elementTraite);
                  objetAjoute = true;
              }
            }

            // Aucune version n'a été créée, on l'ajoute artificiellement
            if (!objetAjoute) {
              ajouteVersionFantome(chronoLEGI, objetCourant, vc, natureTexte, cidTexte,
                    elementTraite);
            }

            // Le traitement de l'objet est terminée, on consolide les vérification
            vc.termineAnalyseObjetEnCours();
        }
        else if(elementTraite.equals(CHRONO_ARTI)) {
          // si c'est un mort né et c'est un article, on l'ajoute dans la liste
          articlesMortNe.add(objetCourant);
        }
      }
  }

  private void ajouteVersionFantome(ChronoDTO chronoLEGI, LecteurChrono objetCourant,
        VerificateurCoherenceLEGI vc, String natureTexte, String cidTexte, String elementTraite) {
      // On rajoute l'évènement de création de la version
      LienModification lienCreation = new LienModification();
      lienCreation.setLinkType("CREATION");
      lienCreation.setArticleId(ID_SOURCE_INCONNU);
      lienCreation.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());
      lienCreation.setTextTitle("Un texte d’une portée générale");
      ajouteEvenementDansArbre(chronoLEGI, objetCourant, lienCreation, vc, natureTexte, cidTexte,
            elementTraite);

      String typeLienFin = retourneTypeLienSiFinSinonNull(objetCourant);
      if ((typeLienFin != null) && (objetCourant.detailLectureChrono().getDateFin() != null)) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(objetCourant.detailLectureChrono().getDateFin());
        // On ne retient que les dates inférieures. Les autres sont considérées comme vides
        if (cal.get(Calendar.YEAR) < 2222) {
            LienModification lienDeFin = new LienModification();
            lienDeFin.setLinkType(typeLienFin);
            lienDeFin.setArticleId(ID_SOURCE_INCONNU);
            lienDeFin.setTextTitle("Un texte d’une portée générale");
            lienDeFin.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());
            ajouteEvenementDansArbre(chronoLEGI, objetCourant, lienDeFin, vc, natureTexte, cidTexte,
                  elementTraite);
        }
      }
  }

  private String retourneTypeLienSiFinSinonNull(LecteurChrono objetCourant) {
      if (objetCourant.detailLectureChrono().getEtatJuridique() == null) {
        return null;
      }
      switch (objetCourant.detailLectureChrono().getEtatJuridique()) {
      case "ABROGE":
        return "ABROGATION";
      case "TRANSFERE":
        return "TRANSFERT";
      case "MODIFIE":
        return "MODIFICATION";
      case "ANNULE":
        return "ANNULATION";
      case "PERIME":
        return "PEREMPTION";
      case "DISJOINT":
        return "DISJONCTION";
      default:
        return null;
      }
  }

  /**
   * Ajoute l'évènement dans l'arbre chronoLEGI
   *
   * @param chronoLEGI
   * @param objetCourant
   * @param lmCourant
   * @param vc
   * @param natureTexte
   * @param cidTexte
   * @param elementTraite
   */
  private void ajouteEvenementDansArbre(ChronoDTO chronoLEGI, LecteurChrono objetCourant,
        LienModification lmCourant, VerificateurCoherenceLEGI vc, String natureTexte,
        String cidTexte, String elementTraite) {
      DetailContext detailParent = objetCourant.detailLectureChrono().getContext().getDetailParent(
            LegifranceDateUtils.getDate(objetCourant.detailLectureChrono().getDateDebut(),
                  YYYY_MM_DD),
            cidTexte);
      String idSource = lmCourant.getArticleId();
      String typeLien = lmCourant.getLinkType();
      String labelLien = lmCourant.getTextTitle();

      // Récupère les infos du lien en cours
      vc.ajouteInfosLienCourant(lmCourant);

      // On détermine la date de version
      ModificationType typeAction = ModificationType.getTypePeuImporteSens(typeLien);
      Date dateDebutVersion = getDateVersionChrono(typeAction,
            objetCourant.detailLectureChrono().getDateDebut(),
            objetCourant.detailLectureChrono().getDateFin(), lmCourant);

      String dateDebutVersionString = LegifranceDateUtils.getDate(dateDebutVersion, YYYY_MM_DD);
      String anneeVersion = dateDebutVersionString.substring(0, 4);

      String titreParent = detailParent.getTitre();
      String idParent = detailParent.getId();
      String cidParent = detailParent.getCid();

      // On raccroche l'élément dans l'abre en créant les noeuds nécessaires
      // et en renseignat les infos utiles

      // Les années
      RegroupementDTO regroupementCourant = (RegroupementDTO) ajouteElementDsArbreEtLeRetourne(
            chronoLEGI, anneeVersion);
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
            cidParent, elementTraite);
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

  /**
   *
   */
  private void ajouteLienVersionInitiale(List<LienModification> lm, LecteurChrono objetCourant,
        String natureTexte, String titreTexte, String originePubli, String elementTraite) {
      // On ne s'intéresse pas aux codes
      if (!"CODE".equals(natureTexte)) {
        String idVersionPrecedente = objetCourant.detailLectureChrono().getVersionPrecedente();
        if ((idVersionPrecedente != null) && (idVersionPrecedente.startsWith("JORF"))) {
            LienModification lienV1 = new LienModification();
            lienV1.setLinkType(ModificationType.VERSEMENT.getType());
            lienV1.setArticleId(objetCourant.detailLectureChrono().getCid());
            lienV1.setDateDebutCible(objetCourant.detailLectureChrono().getDateDebut());

            switch (elementTraite) {
            case CHRONO_ARTI:
              StringBuilder titreOrigine = new StringBuilder();

              if ((objetCourant.detailLectureChrono().getNum() != null)
                    && (!"".equals(objetCourant.detailLectureChrono().getNum()))) {
                  titreOrigine.append("l'article ");
                  titreOrigine.append(objetCourant.detailLectureChrono().getNum());
              } else {
                  titreOrigine.append("un article");
              }

              titreOrigine.append(" du texte ");
              titreOrigine.append(titreTexte);

              if ((originePubli != null) && (!"".equals(originePubli))) {
                  titreOrigine.append(" du ");
                  titreOrigine.append(originePubli);
              }
              lienV1.setTextTitle(titreOrigine.toString());
              break;
            case CHRONO_SCTA:
              lienV1.setTextTitle(titreTexte);
              break;
            case CHRONO_TEXT:
              lienV1.setTextTitle(titreTexte);
              break;
            default:
              lienV1.setTextTitle("");
            }

            lm.add(lienV1);
        }
      }
  }

  /**
   * cette methode permet d'ajouter une version initiale à un article v2.0 dont la version prescedente est un v1.0 mort né
   */
  private void ajouterLienVInitialeSiV1MortNe(List<LienModification> lm, LecteurChrono objetCourant,
        String natureTexte, String titreTexte, String originePubli, String elementTraite, List<LecteurChrono> articlesMortNe) {
      // On ne s'intéresse pas aux codes
      if (!"CODE".equals(natureTexte)) {
      SimpleArticle articleCourant = (SimpleArticle) objetCourant;
      String numVersionCourant = articleCourant.getVersionArticle();

        if(numVersionCourant.equalsIgnoreCase("2.0") && articlesMortNe.size()>0) {
          String idVersionPrecedente = objetCourant.detailLectureChrono().getVersionPrecedente();

          LecteurChrono articlePrecedent = articlesMortNe.stream()
              .filter(x->x.detailLectureChrono().getId().equals(idVersionPrecedente))
              .findFirst()
              .orElse(null);
          boolean isEtatVersionPrecedenteMortNe = (articlePrecedent!=null && "MODIFIE_MORT_NE".equals(articlePrecedent.detailLectureChrono().getEtatJuridique()));
          if(isEtatVersionPrecedenteMortNe) {
            // Ajoute un lien de versement JORF vers LEGI si c'est la v1.0 et qu'on est pas dans un code
            ajouteLienVersionInitiale(lm, articlePrecedent, natureTexte, titreTexte, originePubli, elementTraite);
          }
        }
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
      parentCourant.setNature(natureTexte);
      parentCourant.setCidText(cidTexte);
      parentCourant.setId(idParent);
      parentCourant.setCid(contextParent.getCid());
      try {
        parentCourant.setDateDebut(formatter.parse(contextParent.getDebut()));
      } catch (ParseException e) {
        // En cas de problème, on indique juste l'erreur et on laisse la date à null
        logger.error("Date du context au mauvais format", e);
      }
      return parentCourant;
  }

  private CibleChronoDTO getElementFeuille(String natureTexte, String cidTexte,
        LecteurChrono elementCourant, String idParent, String cidParent, String typeCible) {
      CibleChronoDTO articleFeuille = new CibleChronoDTO();
      articleFeuille.setId(elementCourant.detailLectureChrono().getId());
      articleFeuille.setCid(elementCourant.detailLectureChrono().getCid());
      articleFeuille.setIdParent(idParent);
      articleFeuille.setCidParent(cidParent);
      articleFeuille.setCidText(cidTexte);
      articleFeuille.setNature(natureTexte);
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
   * Choisi la date de début ou de fin de l'article comme date de version du chrono en fonction du
   * type d'action
   *
   * @param typeAction
   * @param dateDebut
   * @param dateFin
   * @return
   */
  private Date getDateVersionChrono(ModificationType typeAction, Date dateDebut, Date dateFin,
        LienModification lmCourant) {
      Date dateVersion = dateDebut;

      if ((ID_SOURCE_INCONNU.equals(lmCourant.getArticleId()))
            && (typeAction == ModificationType.MODIFICATION)) {
        return dateFin;
      }

      switch (typeAction) {
      case ABROGATION:
      case ANNULATION:
      case PEREMPTION:
      case DISJONCTION:
        // Pour les actions de mise en état de fin, si la date
        // est non renseignée, on met la date inconnue
        dateVersion = getDateInconnueSiDateVide(dateFin);
        break;
      default:
        // NOP
      }
      return dateVersion;
  }

  /**
   * Retourne la date inconnue (22/02/2222) si la date est vide (année à 2999) Sinon retourne la
   * date donnée en entrée
   *
   * @param uneDate
   * @return
   */
  private Date getDateInconnueSiDateVide(Date uneDate) {
      // Si la date est null, on ne va pas plus loin
      if (uneDate == null) {
        return null;
      }

      Calendar cal = Calendar.getInstance();
      cal.setTime(uneDate);
      // On regarde si la date est inconnue (année à 2999)
      if (cal.get(Calendar.YEAR) == 2999) {
        // On retourne à la date inconnue
        Calendar dateInconnue = Calendar.getInstance();
        dateInconnue.set(2222, 1, 22);
        return dateInconnue.getTime();
      }

      // Retourne la date d'entrée dans les autres cas
      return uneDate;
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
   * @param sens
   * @return
   */
  private boolean isLienEligible(String type, String sens) {
      if (ModificationType.VERSEMENT.getType().equals(type)) {
        return true;
      }

      for (ModificationType mt : ModificationType.values()) {
        if ((mt.getType().equals(type)) && (SENS_SOURCE.equals(sens))) {
            return true;
        }
        if ((mt.getReverseType().equals(type)) && (SENS_CIBLE.equals(sens))) {
            return true;
        }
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
        if ((idCourant != null) && (idCourant.startsWith("LEGI"))) {
            listeIDs.add(idCourant);
        }
      }

      return listeIDs;
  }

}
