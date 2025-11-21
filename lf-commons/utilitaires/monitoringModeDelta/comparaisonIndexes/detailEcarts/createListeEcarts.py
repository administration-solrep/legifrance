# -*- coding: utf-8 -*-
import sys

fichierEntree=sys.argv[1]
chemin=sys.argv[2]
sortieHorodatee="ecarts/listeEcarts_"+fichierEntree.split("_")[1].split(".")[0]+".lst"

print("#!/bin/bash")
print("rm -f " + sortieHorodatee)

f = open(chemin+fichierEntree, "r")
# On lit le fichier ligne par ligne
for ligne in f:
    csv=ligne.strip().split(" ")
    if len(csv)>=4:
        fond=csv[0]
        xml=int(csv[1])
        es=int(csv[3])
        ecart=xml-es
        if ecart!=0:
            if fond=="ACCO" : print ("/bin/bash ./listeEcartsAcco.sh >> " + sortieHorodatee)
            if fond=="ADMIN" : print("/bin/bash ./listeEcartsAdmin.sh >> " + sortieHorodatee)
            if fond=="CNIL" : print("/bin/bash ./listeEcartsTextesCnil.sh >> " + sortieHorodatee)
            if fond=="CONSTIT" : print("/bin/bash ./listeEcartsConstit.sh >> " + sortieHorodatee)
            if fond=="JORFARTI" : print("/bin/bash ./listeEcartsArticlesJorf.sh >> " + sortieHorodatee)
            if fond=="JORFTEXT" : print("/bin/bash ./listeEcartsTextesJorf.sh >> " + sortieHorodatee)
            if fond=="JUDI" : print("/bin/bash ./listeEcartsJudi.sh >> " + sortieHorodatee)
            if fond=="KALIARTI" : print("/bin/bash ./listeEcartsArticlesKali.sh >> " + sortieHorodatee)
            if fond=="LEGIARTI" : print("/bin/bash ./listeEcartsArticlesLegi.sh >> " + sortieHorodatee)
