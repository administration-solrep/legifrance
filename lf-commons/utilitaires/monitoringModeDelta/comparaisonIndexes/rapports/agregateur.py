# -*- coding: utf-8 -*-
import os

def calculEcartsFond(fichier):
    f = open(fichier, "r")
    erreur=False
    # On récupère le timestamp de la mesure
    sortie=fichier.replace("mesure_","").replace(".csv","")
    ecartsParFond=[]
    # On lit le fichier ligne par ligne
    for ligne in f:
        csv=ligne.strip().split(" ")
        if len(csv)>=4:
            xml=int(csv[1])
            es=int(csv[3])
            ecart=xml-es
            # On calcul l'écart pour le fond en cours
            ecartsParFond.append(ecart)
        else:
            erreur=True
    # Si les fichiers ont bien été lus, on affiche sur une ligne les écarts par fond
    if (erreur==False) and (len(ecartsParFond)==9):
        for valeur in ecartsParFond:
            sortie+=str(";")
            sortie+=str(valeur)
        print(sortie)

# Récupère les fichiers de mesure du plus ancien au plus récent
# et les traite
files = [f for f in os.listdir('.') if os.path.isfile(f)]
for f in sorted(files):
    if "mesure" in f:
        calculEcartsFond(f)
