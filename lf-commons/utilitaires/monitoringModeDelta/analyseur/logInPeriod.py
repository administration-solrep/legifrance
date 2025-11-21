# -*- coding: utf-8 -*-
import re
import sys
import time
import datetime

def getTimeStamp(chaine):
    return time.mktime(datetime.datetime.strptime(re.sub(r',.*', '', chaine), "%Y-%m-%d %H:%M:%S").timetuple())

def afficheErreur(detail, nombre, exempleLigne):
    if nombre>0:
        print("    - Erreur "+detail+";" +str(nombre)+";"+exempleLigne)


fichier=sys.argv[1]
debut=getTimeStamp(sys.argv[2])
fin=getTimeStamp(sys.argv[3])

erreur_socketTimeout=0
erreur_idErreur=0
erreur_kaliGenerale=0
erreur_parentManquant=0
erreur_recupPDF=0
erreur_fichierSX=0
erreur_recupCIDTexte=0
erreur_deplacementNull=0
erreur_suppression=0
erreur_appelProcCid=0
erreur_accoIndexation=0

f = open(fichier, "r")
for ligne in f:
    ligneBrute=ligne.strip()
    try:
        horodate=getTimeStamp(ligneBrute.split(",")[0])
        if (horodate>=debut) and (horodate<=fin):
            if ("java.net.SocketTimeoutException" in ligneBrute) and ("ElasticProcessor" in ligneBrute):
                erreur_socketTimeout+=1
            elif ("Ids en erreur" in ligneBrute) and ("ElasticProcessor" in ligneBrute):
                erreur_idErreur+=1
            elif ("KALI" in ligneBrute) and ("DeltaModeAnalyseArchiveIndexProcessor" in ligneBrute):
                erreur_kaliGenerale+=1
#    	    elif ("" in ligneBrute) and ("" in ligneBrute):
#    	    	+=1
            elif ("injector.core.tools.FileTools Erreur lors du déplacement du fichier /stock_pipeline/delta/SOURCE/BDJQUOT/" in ligneBrute) and ("bureautique/desindexation vers /stock_pdf/PDF/accords_entreprise/desindexation" in ligneBrute):
                erreur_accoIndexation+=1
            elif "DeltaModeAnalyseArchiveIndexProcessor Erreur lors de la suppression des index pour" in ligneBrute:
                erreur_suppression+=1
            elif "merProcessor mauvais appel au processeur car l'identifiant de texte n'est par founi, ou la liste des périodes du mode delta est vide." in ligneBrute:
                erreur_appelProcCid+=1
            elif "injector.core.tools.FileTools Erreur lors du déplacement du fichier null vers null" in ligneBrute:
                erreur_deplacementNull+=1
            elif ("njector.core.tools.XmlTools Erreurs lors de la r" in ligneBrute) and ("ration du cid texte" in ligneBrute):
        #ERROR [Timer-Driven Process Thread-35] f.g.l.p.injector.core.tools.XmlTools Erreurs lors de la récupération du cid texte
                erreur_recupCIDTexte+=1
            elif "commons.impl.model.article.Context Pas de parent trouv" in ligneBrute:
                erreur_parentManquant+=1
            elif ("XmlTools" in ligneBrute) and ("ation du chemin vers le fichier pdf" in ligneBrute):
                erreur_recupPDF+=1
            elif ("DeltaModeAnalyseArchiveIndexProcessor" in ligneBrute) and ("_sx00.xml" in ligneBrute):
                erreur_fichierSX+=1
            else :
                print("    - Nouvelle erreur;"+ligneBrute)
    except:
        logMalForme=True
    #print("Log malformé : " + ligneBrute)

afficheErreur("socket timeout",erreur_socketTimeout,"")
afficheErreur("id en erreur",erreur_idErreur,"")
afficheErreur("KALI générale",erreur_kaliGenerale,"")
afficheErreur("de suppression;",erreur_suppression,"ERROR [Timer-Driven Process Thread-35] f.g.l.p.n.i.p.DeltaModeAnalyseArchiveIndexProcessor Erreur lors de la suppression des index pour l'élément")
afficheErreur("de récupération du CID",erreur_appelProcCid,"ERROR [Timer-Driven Process Thread-36] f.g.l.p.n.i.p.DeltaModeCodeVersionASupprimerProcessor mauvais appel au processeur car l'identifiant de texte n'est par founi, ou la liste des ériodes du mode delta est vide.")
afficheErreur("de déplacement null;",erreur_deplacementNull,"ERROR [Timer-Driven Process Thread-42] f.g.l.p.injector.core.tools.FileTools Erreur lors du déplacement du fichier null vers null")
afficheErreur("de récupréation du CID texte;",erreur_recupCIDTexte,"ERROR [Timer-Driven Process Thread-35] f.g.l.p.injector.core.tools.XmlTools Erreurs lors de la récupération du cid texte")
afficheErreur("fichier SX",erreur_fichierSX,"")
afficheErreur("récupération du PDF",erreur_recupPDF,"")
afficheErreur("parent manquant",erreur_parentManquant,"")
afficheErreur("indexation acco",erreur_accoIndexation,"ERROR [Timer-Driven Process Thread-29] f.g.l.p.injector.core.tools.FileTools Erreur lors du déplacement du fichier /stock_pipeline/delta/SOURCE/BDJQUOT/20190520_094601_752_BDJQUOT/bureautique/desindexation vers /stock_pdf/PDF/accords_entreprise/desindexation")
