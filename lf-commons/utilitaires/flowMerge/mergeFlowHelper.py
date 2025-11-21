# -*- coding: utf-8 -*-
import xml.etree.ElementTree as et

###############################################################################
#
# Facilitateur de merge du flow.xml produit par Nifi dans git
# Entrées : - fichier source fromGit.xml. Ce fichier est variablisé par ansible
#           - fichier toNifi.xml d'origine préparé par ansible. Les variables sont remplacées
#           - fichier fromNifi modifié dans Nifi qu'il faut merger
# Sortie :  - fichier toGit prêt pour le merge
#
# Principe : Revariabliser le fichier modifié dans Nifi pour pouvoir le merger
#            Création des éléments qui ont été variablisés à partir du fichier
#            git et du fichier transformé par ansible
#            Remise en place des variables dans le nouveau fichier à merger
#
###############################################################################

# Lecture des fichiers XML
fromGit=et.parse('fromGit.xml')
toNifi=et.parse('toNifi.xml')
fromNifi=et.parse('fromNifi.xml')

# Map contenant les éléments à revariabliser
# Clef : ID de l'objet
# Valeur : Liste des chemins avec la variables et le nom de la propriété si nécessaire
variablesParId={}

###############################################################################
# Chargement des variables ansible
def chargeVariables(elementCourant, chemin):
    global idCourant
    global lastPropertyName
    cheminCourant=chemin+'/'+elementCourant.tag                                             # Enregistrement du chemin en cours
    if 'id' in elementCourant.tag:
        idCourant=elementCourant.text
    lpn='###NADA###'
    if 'value' in elementCourant.tag:                                                       # Sauvegarde éventuelle de la propriété
        lpn=lastPropertyName
    if 'name' in repr(elementCourant.tag):
        lastPropertyName=repr(elementCourant.text)
    if '{{' in repr(elementCourant.text):                                                   # L'élément contient une variable
        if idCourant in variablesParId:
            variablesParId[idCourant].append([cheminCourant,elementCourant.text,lpn])       # L'id existe, on rajoute à la liste
        else:
            variablesParId[idCourant]=[[cheminCourant,elementCourant.text,lpn]]             # Sinon on crée le 1er élément dans la liste
    for enfant in elementCourant.findall('*'):                                              # On itère récursivement
        chargeVariables(enfant,cheminCourant)                                               # Pour tout lire le fichier

# Lance le chargement des variables
idCourant=''
lastPropertyName='-'
chargeVariables(fromGit.getroot(),'')

###############################################################################
# Enrichissement avec la valeur mise par ansible pour avoir l'équivalence :
# variable ansible - valeur mise dans le flow.xml
def chargeValeurs(elementCourant, chemin):
    global idCourant
    global lastPropertyName
    cheminCourant=chemin+'/'+elementCourant.tag
    if 'id' in elementCourant.tag:                                                          # Enregistrement du chemin en cours
        idCourant=elementCourant.text
    if 'name' in repr(elementCourant.tag):                                                  # Sauvegarde éventuelle de la propriété
        lastPropertyName=repr(elementCourant.text)
    if idCourant in variablesParId:                                                         # L'ID existe
        for x in variablesParId[idCourant]:                                                 # On cherche un chemin
            if cheminCourant==x[0]:
                if 'value' in elementCourant.tag:                                           # Il a une valeur qui match
                    if x[2]==lastPropertyName:
                        x.append(elementCourant.text)                                       # on enrichie
                else:
                    x.append(elementCourant.text)                                           # Un chemin match directement, on l'enrichie
    for enfant in elementCourant.findall('*'):                                              # Parcourt récursif
        chargeValeurs(enfant,cheminCourant)

# Lance l'enrichissement
idCourant=''
lastPropertyName='-'
chargeValeurs(toNifi.getroot(),'')

###############################################################################
# Remplacement des valeurs par la variables ansible à partir de la map
def remplaceValeurs(elementCourant, chemin):
    global idCourant
    global lastPropertyName
    cheminCourant=chemin+'/'+elementCourant.tag
    if 'id' in elementCourant.tag:
        idCourant=elementCourant.text
    if 'name' in repr(elementCourant.tag):
        lastPropertyName=repr(elementCourant.text)
    if idCourant in variablesParId:
        for x in variablesParId[idCourant]:
            if cheminCourant==x[0]:
                if 'value' in elementCourant.tag:                                           # Un élément match pour l'ID et le chemin
                    if x[2]==lastPropertyName:                                              # Et la variabme
                        if x[3] in elementCourant.text:
                            elementCourant.text=x[1]                                        # Remplace la valeur par la variable
                else:
                    if x[3] in elementCourant.text:                                         # Un élément match pour l'ID et le chemin
                        elementCourant.text=x[1]                                            # Remplace la valeur par la variable
    for enfant in elementCourant.findall('*'):
        remplaceValeurs(enfant,cheminCourant)

idCourant=''
lastPropertyName='-'
remplaceValeurs(fromNifi.getroot(),'')

# Linéarisation du XML en string
xmlstr=et.tostring(fromNifi.getroot(), method='xml').decode()

# Remise en forme
xmlstr=xmlstr.replace(' />','/>')
xmlstr=xmlstr.replace('<value/>','<value></value>')

# Ecriture du résultat dans le fichier de sortie
sortie=xmlstr.encode('utf-8')
f=open('toGit.xml','w')
f.write(sortie)
