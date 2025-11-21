# -*- coding: utf-8 -*-

import sys
import os


def racineFond(reference):
    racine=''
    if 'ACCO' in reference:
        racine='texte/acco'
    elif '_F' in reference:
        racine='sp'
    elif 'CONS' in reference:
        racine='texte/juri/constit'
    elif 'CETA' in reference:
        racine='texte/juri/admin'
    elif 'JURI' in reference:
        racine='texte/juri/judi'
    elif 'CNIL' in reference:
        racine='texte/cnil'
    elif 'JORFTEXT' in reference:
        racine='texte/struct'
    elif 'LEGIARTI' in reference:
        racine='article'
    elif 'JORFARTI' in reference:
        racine='article'
    elif 'KALIARTI' in reference:
        racine='article'
    elif 'DOCATEXT' in reference:
        racine='documents_administratifs'
    elif 'JORFCONT' in reference:
        racine='conteneur'
    elif 'KALICONT' in reference:
        racine='conteneur'
    elif 'ANSETEXT' in reference:
        racine='debats'
    elif 'JORFDOLE' in reference:
        racine='dossiers_legislatifs'
    elif 'LEGISCTA' in reference:
        racine='section_ta'
    elif 'KALISCTA' in reference:
        racine='section_ta'
    elif 'JORFSCTA' in reference:
        racine='section_ta'
    elif 'LEGITEXT' in reference:
        racine='texte/struct'
    elif 'KALITEXT' in reference:
        racine='texte/struct'
    elif 'cir_' in reference:
        racine='circulaires/xml'
    elif 'CCO' in reference:
        racine='bocc'
    elif 'bdmr' in reference:
        racine='bodmr'
    elif 'QRASTEXT' in reference:
        racine='parution_qr'
    return racine

def cheminFichier(reference):
    separateur='/'
    chemin=""
    chemin+=reference[0:4]
    chemin+=separateur
    chemin+=reference[4:8]
    chemin+=separateur
    chemin+=reference[8:10]
    chemin+=separateur
    chemin+=reference[10:12]
    chemin+=separateur
    chemin+=reference[12:14]
    chemin+=separateur
    chemin+=reference[14:16]
    chemin+=separateur
    chemin+=reference[16:18]
    chemin+=separateur
    return chemin

# pour bocc
def cheminFichierBocc(reference):
    separateur='/'
    chemin=""
    chemin+=reference[3:7]
    chemin+=separateur
    chemin+=reference[7:11]
    chemin+=separateur
    return chemin

# pour bodmr
def cheminFichierBodmr(reference):
    separateur='/'
    chemin=""
    chemin+=reference[5:9]
    chemin+=separateur
    chemin+=reference[9:13]
    chemin+=separateur
    return chemin


# Charge la white liste dans une table depuis le fichier
# passé en paramètre
def charge_white_list(fichier_white_list):
    white_list = []
    fichier = open(fichier_white_list, "r")
    for ligne_courante in fichier:
        id_courant = ligne_courante.strip()
        white_list.append(id_courant)
    return white_list

fichierSource=sys.argv[1]
stockXML=sys.argv[2]
stockBlanc=sys.argv[3]
fichierSortie=sys.argv[4]
fichierWhiteList=sys.argv[5]

liste_blanche=charge_white_list(fichierWhiteList)


with open(fichierSortie, 'w') as fic_sortie:
    f = open(fichierSource, "r")
    fic_sortie.write('#!/bin/bash\n')
    list_sp = []
    for ligne in f:
        element=ligne.strip()
        if (element.startswith('-')):
            reference=element.replace('-','')
            if reference not in liste_blanche:
                racine=racineFond(reference)
                estCirculaireXml = racine == 'circulaires/xml'
                if(racine == 'sp'):
                    ficheName = reference.split("_")[2] if 'cir_' in reference else reference.split("_")[1]
                    if(ficheName not in list_sp):
                        list_sp.append(ficheName)
                        cheminSpe = stockBlanc+racine+'/'
                        if not os.path.exists(cheminSpe):
                            os.makedirs(cheminSpe)
                        commande = 'cp -l '+stockXML+racine+'/'+ ficheName +'.xml '+ cheminSpe
                        fic_sortie.write(commande+'\n')
                else:
                    if(racine == 'bocc'):
                        chemin = cheminFichierBocc(reference)+'bocc/'
                    elif(racine == 'bodmr'):
                        chemin = cheminFichierBodmr(reference)
                    else:
                        chemin=cheminFichier(reference)
                    cheminSpe = stockBlanc+'/'+racine if estCirculaireXml else stockBlanc+'/'+racine+'/'+chemin
                    if not os.path.exists(cheminSpe):
                        os.makedirs(cheminSpe)
                    commande = 'cp -l '+ stockXML +'/'+ racine+reference +'.xml '+ cheminSpe if estCirculaireXml else 'cp -l '+stockXML+'/'+racine+'/'+chemin+reference.strip('.xml') +'.xml '+ cheminSpe
                    fic_sortie.write(commande+'\n')
        if (element.startswith('INDEXE:')):
            fic_sortie.write(element)
