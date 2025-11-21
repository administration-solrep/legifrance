# -*- coding: utf-8 -*-


import sys

fichierEquivalences=sys.argv[1]
fichierEcarts=sys.argv[2]
equivalence={}

f = open(fichierEquivalences, "r")
for x in f:
    ligne=x.strip()
    elements=ligne.split(';')
    equivalence[elements[1]]=elements[0]

f2 = open(fichierEcarts, "r")
for x in f2:
    ligne=x.strip()
    if (ligne.startswith('-')):
        print('-'+equivalence.get(ligne.replace('-','')))
