package fr.gouv.lf.pipeline.nifi.injector.processor.model;

import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.es.intf.IMarqueES;

public class TraceProcesseurs {
  private static final Logger logger = LoggerFactory.getLogger(TraceProcesseurs.class);

  public  static final  String FLOW_OBJECT_ID_ATTRIBUTE = "FLOW_OBJECT_ID_ATTRIBUTE";
  private static final  String TRACE_ERREUR = "TRACE_ERREUR";
  private static final  String TRACE_INFO = "TRACE_INFO";
  private static final  String TRACE_DEBUG = "TRACE_DEBUG";

  private final String idModeDelta;
  private boolean logTracingEnabled = false;

  public boolean isLogTracingEnabled() {
    return logTracingEnabled;
  }

  public void setLogTracingEnabled(boolean logTracingEnabled) {
    this.logTracingEnabled = logTracingEnabled;
  }

  public TraceProcesseurs(String idModeDelta) {
    this.idModeDelta = idModeDelta;
  }

  public void logMarqueurIn(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";in_" + nettoieRefPassage(referencePassage),
      TRACE_DEBUG, false);
  }
  //pour la nouvelle trace comprenant les noms des archives traitées
  public void logMarqueurInArchiveName(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";in_" + referencePassage,
      TRACE_DEBUG, false);
  }

  public void logMarqueurOut(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";out_" + nettoieRefPassage(referencePassage),
      TRACE_DEBUG, false);
  }

  /**
   * Affiche la trace même si on est pas en mode delta
   *
   * @param referencePassage reference de passage
   * @param flowFile FlowFile
   */
  public void logMarqueurOutForcePourIG(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";out_" + nettoieRefPassage(referencePassage),
      TRACE_DEBUG, true);
  }

  public void logErreur(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";err_" + nettoieRefPassage(referencePassage),
      TRACE_ERREUR, false);
  }

  public void logErreurSp(String msgErreurPersonnalise, String referencePassage, FlowFile flowFile, String typeLog) {
    //2023-09-29 11:14:52,272 MD-20230929_091449_112_SP:F1.xml;err_ReadLienServicePublic_Aucun lien de la fiche ne possède de CID valide
    if("TRACE_INFO".equals(typeLog)) {
      traceGenerale(flowFile,
        extraitRefObjet(flowFile) + ".xml;info_" + nettoieRefPassage(referencePassage) + "_" + msgErreurPersonnalise,
        typeLog, false);
    }else {
      traceGenerale(flowFile,
        extraitRefObjet(flowFile) + ".xml;err_" + nettoieRefPassage(referencePassage) + "_" + msgErreurPersonnalise,
        typeLog, false);
    }
  }
  public void logErreurSp(String msgErreurPersonnalise, String referencePassage) {
    //2023-09-29 11:14:52,272 ;err_ReadLienServicePublic_Erreur lors de la rÃ©cupÃ©ration du cid associÃ© au lien SP
    // : le fichier TRACE_ERREUR n'est pas prÃ©sent dans le stock XML /LEGI/SCTA/00/00/06/19/18/LEGISCTA000006191827.xml
    logger.error(";err_" + nettoieRefPassage(referencePassage) +"_"+ msgErreurPersonnalise,
      TRACE_ERREUR, false);
  }

  public void logIgnore(String referencePassage, FlowFile flowFile) {
    traceGenerale(flowFile,
      extraitRefObjet(flowFile) + ";ign_" + nettoieRefPassage(referencePassage),
      TRACE_ERREUR, false);
  }

  private String extraitRefObjet(FlowFile flowFile) {
    if (flowFile == null) {
      return "";
    }
    return flowFile.getAttribute(FLOW_OBJECT_ID_ATTRIBUTE);
  }

  public void amorceFlowObjectId(String detail, FlowFile flowFile, ProcessSession session, String referencePassage) {
    session.putAttribute(flowFile, FLOW_OBJECT_ID_ATTRIBUTE, detail);
    traceGenerale(flowFile, detail + ";amo_" + nettoieRefPassage(referencePassage),
      TRACE_INFO, false);
  }

  public String enrichieSurBifuraction(String detail, FlowFile currentFlowFile,
                                       FlowFile newFlowFile,
                                       ProcessSession session, String referencePassage) {
    String baseId = extraitRefObjet(currentFlowFile);
    String nouvelId = baseId + ":" + detail;
    session.putAttribute(newFlowFile, FLOW_OBJECT_ID_ATTRIBUTE, nouvelId);
    traceGenerale(newFlowFile, nouvelId + ";bif_" + nettoieRefPassage(referencePassage),
      TRACE_INFO, false);
    return nouvelId;
  }

  private String nettoieRefPassage(String refPassage) {
    String[] morceauxChemin = refPassage.split("\\.");
    if (morceauxChemin.length > 0) {
      return morceauxChemin[morceauxChemin.length - 1].replaceAll("Processor", "");
    } else {
      return refPassage;
    }
  }

  public void marqueObjetES(IMarqueES objetAMarquer, FlowFile flowFile) {
    marqueObjetES(objetAMarquer, extraitRefObjet(flowFile));
  }

  public void marqueLienSpObjetES(IMarqueES objetAMarquer, FlowFile flowFile, String flowObjectIdAttribute) {
    marqueObjetES(objetAMarquer, flowObjectIdAttribute);
  }

  public void marqueObjetES(IMarqueES objetAMarquer, String idAMarquer) {
    String refInjection = idAMarquer;
    String idTechInjection = idAMarquer;
    if (idAMarquer != null) {
      String[] elements = idAMarquer.split(":");
      if ((elements != null) && (elements.length > 1)) {
        refInjection = elements[0];
        idTechInjection = idAMarquer.replaceAll(refInjection + ":", "");
      }
    }
    objetAMarquer.setRefInjection(refInjection);
    objetAMarquer.setIdTechInjection(idTechInjection);
  }

  private void traceGenerale(FlowFile flowFile, String message, String typeTrace, boolean forceTracePourIndexationGlobale) {
    if (forceTracePourIndexationGlobale ||
      (((flowFile != null) && (Boolean.parseBoolean(flowFile.getAttribute(this.idModeDelta))))
        || (isLogTracingEnabled()))) {
      switch (typeTrace) {
        case TRACE_ERREUR:
          logger.error(message);
          break;
        case TRACE_DEBUG:
          logger.debug(message);
          break;
        case TRACE_INFO:
          logger.info(message);
          break;
        default:
          break;
      }
    }
  }

  public void traceGenerale(boolean isModeDelta, String message, String typeTrace,
                            boolean forceTracePourIndexationGlobale) {
    if (forceTracePourIndexationGlobale || isModeDelta || (isLogTracingEnabled())) {
      switch (typeTrace) {
        case TRACE_ERREUR:
          logger.error(message);
          break;
        case TRACE_DEBUG:
          logger.debug(message);
          break;
        case TRACE_INFO:
          logger.info(message);
          break;
        default:
          break;
      }
    }
  }
}
