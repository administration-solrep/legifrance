
import getopt
import sys
import os
import string
import math

# Constantes
PROCESS_GROUP_ELEM="<processGroup>"
FIN_PROCESS_GROUP_ELEM="</processGroup>"
PROCESSOR_ELEM="<processor>"
FIN_PROCESSOR_ELEM="</processor>"

PROCESS_GROUP_ELASTIC="<name>Elasticsearch</name>"
PROCESS_GROUP_PROCESSOR="<name>Processor</name>"
PROCESSOR_ELK_PROCESSOR="<name>ElasticProcessor</name>"
PROCESSOR_ELK_PROCESSOR_BIG="<name>ElasticProcessorBigFile</name>"

NB_THREAD_ELEM="<maxConcurrentTasks>"
LEN_THREAD_ELEM=len(NB_THREAD_ELEM)

DEBUT_ELEM="<"

NEW_NB_THREAD=10
NEW_NB_THREAD_ELK_PROCESSOR=40
NEW_NB_THREAD_ELK_PROCESSOR_BIG=20

ELEM_THREAD_COUNT="<maxTimerDrivenThreadCount>"
LEN_THREAD_COUNT=len(ELEM_THREAD_COUNT)

# Variable globale
G__TRACE=-1

#
# Pour afficher des messages de debug
#
def trace( msg ):
  global G__TRACE

  if (0==G__TRACE):
    print(""+str(msg))

#
# Manuel
#
def usage():
  print ("\nModifie la valeur de maxConcurrentTasks des processeurs")
  print ("des process groups Processor et Elasticsearch ")
  print ("et modifie le nombre maximum de thread total.")
  print ("")
  print ("Si le maxConcurrentTasks est <"+str(NEW_NB_THREAD)+", la valeur devient 5 sinon il ne fait rien .")
  print ("")
  print ("Les processeurs ElasticProcessor et ElasticProcessorBigFile font l'objet d'un traitement particulier,")
  print ("les valeurs des maxConcurrentTasks sont respectivement "+str(NEW_NB_THREAD_ELK_PROCESSOR)+", "+str(NEW_NB_THREAD_ELK_PROCESSOR_BIG))
  print ("")
  print ("[-h,--help] : \t\t\t Affiche le manuel")
  print ("[-f,--file] : \t\t\t Fichier flow file")
  print ("[-o,--output] : \t\t Fichier de sortie")
  print ("[-t,--threads] : \t\t Nombre de threads total")
  print ("[-v,--verbose] : \t\t Affiche des traces d'execution")
  print ("\n")


#
# Prend en entree le contenu du flow file , et retourne une liste
# avec le  nombre maximum de thread total modifie, et
# le nombre de threads modifie des processeurs des process groups Processor et Elasticsearch.
#
# Les processeurs ElasticProcessor et ElasticProcessorBigFile n'ont pas ete traite
#
def traite_fichier_flow(lignes_flow, nb_thread_max):

  # contient le contenu du fichier modifie
  contenu_modifie=[]

  # flag indiquant le passage dans un processGroup
  flag_process_group=-1
  flag_process_group_cible=-1

  # nombre de process group dans un process group cible
  nb_process_group=0

  # nombre de libgne
  k=1;

  # boucle sur les lignes du fichierr
  for ligne in lignes_flow:

    nouvelle_ligne=ligne

    # Changement du nombre total de thread
    pos_count=ligne.find(ELEM_THREAD_COUNT)
    if  pos_count!= -1:
      pos_count=pos_count+LEN_THREAD_COUNT
      pos2=ligne.find(DEBUT_ELEM,pos_count)
      nb_thread_total=ligne[pos_count:pos2]
      nouvelle_ligne=ligne.replace(nb_thread_total, str(nb_thread_max))

    # detection du debut d'un process group
    if ligne.find(PROCESS_GROUP_ELEM) != -1:
      flag_process_group=0

    # detection du debut d'un process group Elasticsearch ou processor
    if flag_process_group==0:
      if ligne.find(PROCESS_GROUP_ELASTIC)!=-1 or ligne.find(PROCESS_GROUP_PROCESSOR)!=-1:
        trace("debut cible "+ligne[:-1]+" ligne:"+str(k))
        flag_process_group_cible=0
        nb_process_group=1

    # detection du debut d'un process group dans un process group cible
    if ligne.find(PROCESS_GROUP_ELEM) != -1 and flag_process_group_cible==0:
      nb_process_group=nb_process_group+1
      trace("debut process group dans un cible "+ligne[:-1]+" ligne:"+str(k))

    # detection d'un element avec un nombre de thread
    if flag_process_group_cible==0:
      pos1=ligne.find(NB_THREAD_ELEM)
      if pos1!=-1:
        pos1l=pos1+LEN_THREAD_ELEM
        pos2=ligne.find(DEBUT_ELEM,pos1l)
        nb_thread=ligne[pos1l:pos2]
        inb_thread=int(nb_thread)
        if inb_thread<NEW_NB_THREAD:
          nouvelle_ligne=ligne.replace(nb_thread, str(NEW_NB_THREAD))

    # fin d'un process group dans un process group cible
    if ligne.find(FIN_PROCESS_GROUP_ELEM)!=-1 and flag_process_group_cible==0:
      nb_process_group=nb_process_group-1
      trace("fin process group dans un cible "+ligne[:-1]+" ligne:"+str(k))

    # fin d'un process group cible
    if ligne.find(FIN_PROCESS_GROUP_ELEM)!=-1 and flag_process_group_cible==0 and nb_process_group==0:
      flag_process_group_cible=-1
      flag_process_group=-1
      trace("fin cible "+ligne[:-1]+" ligne:"+str(k))

    contenu_modifie.append(nouvelle_ligne)
    k=k+1

  return(contenu_modifie)

#
# Modifie le nombre de threads d'un processeur spécifique
#
def traite_processeur_specifique( contenu, nom_elem, num_thread):

  k=0

  # recherche la position du nom du processeur
  while contenu[k].find(nom_elem)==-1:
    k=k+1

  # recherche le debut du processeur
  while contenu[k].find(PROCESSOR_ELEM)==-1:
    k=k-1

  # recherche du nombre de thread et changement de la valeur
  j=k
  while contenu[k].find(FIN_PROCESSOR_ELEM)==-1:
    ligne=contenu[k]
    pos1=ligne.find(NB_THREAD_ELEM)
    if pos1!=-1:
      pos1l=pos1+LEN_THREAD_ELEM
      pos2=ligne.find(DEBUT_ELEM,pos1l)
      nb_thread=ligne[pos1l:pos2]
      contenu[k]=ligne.replace(nb_thread, str(num_thread))

    k=k+1

  return(contenu)

#
# Calcul le nombre total des processeurs d'un flow file
#
def cacul_nb_threads_total(contenu):

  nb_threads=0;

  for ligne in contenu:
    pos1=ligne.find(NB_THREAD_ELEM)
    if pos1!=-1:
      pos1l=pos1+LEN_THREAD_ELEM
      pos2=ligne.find(DEBUT_ELEM,pos1l)
      nb_thread=ligne[pos1l:pos2]
      inb_thread=int(nb_thread)
      nb_threads=nb_threads+inb_thread

  return(nb_threads)

#
# Ouvre le fichier et retourne son contenu
#
#
def ouvre_fichier(fichier_flow):

  file = open(fichier_flow,"r")
  lignes_flow = file.readlines()
  file.close()

  return(lignes_flow)

#
# Ecrit le contenu d'un fichier texte
#
def ecrit_fichier(fichier_sortie, contenu_modifie):
  file = open(fichier_sortie,"w")
  file.writelines(contenu_modifie)
  file.close()


def main():
  global G__TRACE

  fichier_flow =""
  fichier_sortie=""
  nb_thread_max=-1

  try:
    opts, args = getopt.getopt(sys.argv[1:], "hf:o:t:v", ["help","file","output","threads","verbose"])
  except getopt.GetoptError as err:
      print(err)
      usage()
      sys.exit(2)

  for o, a in opts:
    if o in ("-h", "--help"):
      usage()
      sys.exit(0)
    elif o in ("-f", "--file"):
      fichier_flow=a
    elif o in ("-o", "--output"):
      fichier_sortie=a
    elif o in ("-t", "--threads"):
      nb_thread_max=int(a)
    elif o in ("-v", "--verbose"):
      G__TRACE=0
    else:
      assert False, "unhandled option"

  if fichier_flow =="" or fichier_sortie =="" :
    usage()
    sys.exit(0)

  lignes_flow=ouvre_fichier(fichier_flow)

  nb_threads=cacul_nb_threads_total(lignes_flow)
  print("nombre total de threads avant traitement dans les processors :"+str(nb_threads))

  contenu_modifie=traite_fichier_flow(lignes_flow,nb_thread_max)
  contenu_modifie=traite_processeur_specifique(contenu_modifie,PROCESSOR_ELK_PROCESSOR,NEW_NB_THREAD_ELK_PROCESSOR)
  contenu_modifie=traite_processeur_specifique(contenu_modifie,PROCESSOR_ELK_PROCESSOR_BIG,NEW_NB_THREAD_ELK_PROCESSOR_BIG)

  ecrit_fichier(fichier_sortie, contenu_modifie)

  nb_threads=cacul_nb_threads_total(contenu_modifie)
  print("nombre total de threads apres traitement dans les processors :"+str(nb_threads))

#
# Bootstrap
#
if __name__ == "__main__":
    # execute only if run as a script
    main()
