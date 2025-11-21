# -*- coding: utf-8 -*-
import sys

fichierEntree=sys.argv[1]
chemin=sys.argv[2]
sortieHorodatee="ecarts/listeEcartsRattrapage.lst"
sortieHorodateePdf="ecarts/listeEcartsPdfRattrapage.lst"

print("#!/bin/bash")
print("rm -f " + sortieHorodatee + " " + sortieHorodateePdf)
print("touch " + sortieHorodatee)
print("touch " + sortieHorodateePdf)

f = open(chemin+fichierEntree, "r")
# On lit le fichier ligne par ligne

# Fonds complexes
print("/bin/bash ./listeEcartsIndKaliText.sh >> " + sortieHorodatee)
print("/bin/bash ./listeEcartsIndLegiComputed.sh >> " + sortieHorodatee)
#print("/bin/bash ./listeEcartsIndSommaire.sh >> " + sortieHorodatee)
print("/bin/bash ./listeEcartsChronoKali.sh >> " + sortieHorodatee)
print("/bin/bash ./listeEcartsChronoLegi.sh >> " + sortieHorodatee)
print("/bin/bash ./listeEcartsDataLegi.sh >> " + sortieHorodatee)

for ligne in f:
    csv=ligne.strip().split(" ")
    if len(csv)>=4:
        fond=csv[0]
        xml=int(csv[1])
        es=int(csv[3])
        ecart=xml-es
        if ecart!=0:
            if fond=="ACCO" : print("/bin/bash ./listeEcartsAcco.sh >> " + sortieHorodatee)
            if fond=="ADMIN" : print("/bin/bash ./listeEcartsAdmin.sh >> " + sortieHorodatee)
            if fond=="CNIL" : print("/bin/bash ./listeEcartsTextesCnil.sh >> " + sortieHorodatee)
            if fond=="CONSTIT" : print("/bin/bash ./listeEcartsConstit.sh >> " + sortieHorodatee)
            if fond=="JORFARTI" : print("/bin/bash ./listeEcartsArticlesJorf.sh >> " + sortieHorodatee)
            if fond=="JORFTEXT" : print("/bin/bash ./listeEcartsTextesJorf.sh >> " + sortieHorodatee)
            if fond=="JUDI" : print("/bin/bash ./listeEcartsJudi.sh >> " + sortieHorodatee)
            if fond=="KALIARTI" : print("/bin/bash ./listeEcartsArticlesKali.sh >> " + sortieHorodatee)
            if fond=="LEGIARTI" : print("/bin/bash ./listeEcartsArticlesLegi.sh >> " + sortieHorodatee)
            if fond=="DEBAT" : print("/bin/bash ./listeEcartsDebat.sh >> " + sortieHorodatee)
            if fond=="DOCA" : print("/bin/bash ./listeEcartsDoca.sh >> " + sortieHorodatee)
            if fond=="JORFCONT" : print("/bin/bash ./listeEcartsJorfCont.sh >> " + sortieHorodatee)
            if fond=="KALICONT" : print("/bin/bash ./listeEcartsKaliCont.sh >> " + sortieHorodatee)
            if fond=="DOLE" : print("/bin/bash ./listeEcartsDole.sh >> " + sortieHorodatee)
            if fond=="LEGISCTA" : print("/bin/bash ./listeEcartsSectionsLegi.sh >> " + sortieHorodatee)
            if fond=="KALISCTA" : print("/bin/bash ./listeEcartsSectionsKali.sh >> " + sortieHorodatee)
            if fond=="JORFSCTA" : print("/bin/bash ./listeEcartsSectionsJorf.sh >> " + sortieHorodatee)
            if fond=="LIENSP" : print("/bin/bash ./listeEcartsLienServicePublic.sh >> " + sortieHorodatee)
            if fond=="CIRC": print("/bin/bash ./listeEcartsCirculaire.sh >> " + sortieHorodatee)
            if fond=="BOCC": print("/bin/bash ./listeEcartsBocc.sh >> " + sortieHorodatee)
            if fond=="BODMR": print("/bin/bash ./listeEcartsBodmr.sh >> " + sortieHorodatee)
            if fond=="QRASTEXT": print("/bin/bash ./listeEcartsQuestionReponse.sh >> " + sortieHorodatee)
            if fond=="BOCC_PDF": print("/bin/bash ./listeEcartsPdfBocc.sh >> " + sortieHorodateePdf)
            if fond=="BODMR_PDF": print("/bin/bash ./listeEcartsPdfBodmr.sh >> " + sortieHorodateePdf)
            if fond=="CIRC_PDF": print("/bin/bash ./listeEcartsPdfCirculaire.sh >> " + sortieHorodateePdf)
            if fond=="DEBAT_PDF": print("/bin/bash ./listeEcartsPdfDebat.sh >> " + sortieHorodateePdf)
            if fond=="DOC_ADMIN_PDF": print("/bin/bash ./listeEcartsPdfDocAdmin.sh >> " + sortieHorodateePdf)
            if fond=="JO_PAT_PDF": print("/bin/bash ./listeEcartsPdfJoPat.sh >> " + sortieHorodateePdf)
            if fond=="JOEA_PDF": print("/bin/bash ./listeEcartsPdfJoea.sh >> " + sortieHorodateePdf)
            if fond=="KALI_PDF": print("/bin/bash ./listeEcartsPdfKali.sh >> " + sortieHorodateePdf)
            if fond=="LEGI_PDF": print("/bin/bash ./listeEcartsPdfLegi.sh >> " + sortieHorodateePdf)
            if fond=="QRAS_PDF": print("/bin/bash ./listeEcartsPdfQuestionReponse.sh >> " + sortieHorodateePdf)
            if fond=="ACCO_DOCX": print("/bin/bash ./listeEcartsPdfDocxAcco.sh >> " + sortieHorodateePdf)
