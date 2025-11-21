# -*- coding: utf-8 -*-

import sys
import os


# Charge la white liste dans une table depuis le fichier
# passé en paramètre
def charge_white_list(fichier_white_list):
    white_list = []
    fichier = open(fichier_white_list, "r")
    for ligne_courante in fichier:
        id_courant = ligne_courante.strip()
        white_list.append(id_courant)
    return white_list


fichierSource = sys.argv[1]
stockPDF = sys.argv[2]
stockBlancPDF = sys.argv[3]
fichierSortie = sys.argv[4]
fichierWhiteList = sys.argv[5]

liste_blanche = charge_white_list(fichierWhiteList)

with open(fichierSortie, 'a') as fic_sortie:
    f = open(fichierSource, "r")
    for ligne in f:
        element = ligne.strip()
        if (element.startswith('-')):
            reference = element[1:]
            if reference not in liste_blanche:
                elementTab = reference.rsplit('/', 1)
                pdfPath = elementTab[0]
                cheminSpe = stockBlancPDF +pdfPath +'/'
                if not os.path.exists(cheminSpe):
                    os.makedirs(cheminSpe)
                commande = 'cp -l ' + stockPDF+reference + ' ' + cheminSpe
                fic_sortie.write(commande + '\n')
        if (element.startswith('INDEXE:')):
            fic_sortie.write(element)
