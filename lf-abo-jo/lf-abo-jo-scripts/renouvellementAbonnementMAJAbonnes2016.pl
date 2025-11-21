
use strict;
use warnings;
require("/DILA/mail/script_abonnement/UtilitairesAbonnes2016.pl");
require("/DILA/mail/script_abonnement/RMIAPI.pl");



my $ownmodule="renouvellementAbonnementMAJAbonnes2016";

# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
#L’action des deux cron à effectuer au moins une fois par jour, idéalement avant d’effectuer l’envoi des mails de réabonnement a été regroupée sur une unique commande :
#java -jar userEmailClientMail.jar REABONNEMENT_MAJ DUREE_ABONNEMENT INTERVALE_RELANCE NB_RELANCE
#Les arguments DUREE_ABONNEMENT, INTERVALE_RELANCE et NB_RELANCE sont des entiers positifs.
#DUREE_ABONNEMENT est la durée de l’abonnement en jours
#INTERVALE_RELANCE correspond au nombre de jours à attendre entre deux relances
#NB_RELANCE correspond au nombre de relances maximum avant suppression
#3.4.2.1  Nouveaux réabonnement
#La première étape consiste à identifier les utilisateurs devant recevoir un mail de réabonnement pour la première fois.
#On récupère la liste des utilisateurs répondant aux critères suivants :
#-	Statut « ACTIF »
#-	Date d’inscription inférieure à (Date du jour - DUREE_ABONNEMENT)
#Pour chaque utilisateur on effectue les opérations suivantes :
#-	Statut « REABONNEMENT »
#-	Date d’inscription = Date du  jour
#-	EmailEnvoye = Faux
#Le statut de l’utilisateur modifié est affiché

#3.4.2.2 Gestion des relances
#On récupère la liste des utilisateurs répondant aux critères suivants :
#-	STATUT « REABONNEMENT »
#-	Date d’inscription inférieure à (Date du jour - INTERVALE_RELANCE)
#Pour chaque utilisateur on effectue les actions suivantes :
#Si relance est inférieure à NB_RELANCE
#-	Relance = relance + 1
#-	Date d’inscription = Date du  jour
#-	EmailEnvoye = Faux
#Si relance est supérieur ou égal à NB_RELANCE on affiche le statut de l’utilisateur et on supprime l’utilisateur.


#pour legifrance,
#l'abonnement dur 3 mois (90 jours)
#la supression est a partir de 4 mois (120 jours)
#entre le deux, une relance par jour
# demande de stamatia PHTDILA-2606 : recette prep
#my $DUREE_ABONNEMENT = 360;
my $DUREE_ABONNEMENT = 547;
#my $DUREE_ABONNEMENT = 1;
my $INTERVALE_RELANCE = 1;
#my $INTERVALE_RELANCE = 1;
my $NB_RELANCE = 30;
# my $NB_RELANCE = 2;


log_date(  "$ownmodule>DEBUG debut script $ownmodule " );


my $stdoutRef= "test";

my $returnValue = Appel_RMI_REABONNEMENT_MAJ(\$stdoutRef, $DUREE_ABONNEMENT, $INTERVALE_RELANCE, $NB_RELANCE );
if ( "$returnValue" ne "0" ) {
    log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant le Nettoyage des utilisateurs en attente de confirmation : '$stdoutRef', code d erreur : '$returnValue'" );
} else {
    log_date ( "$ownmodule> DEBUG : notification de l'API OK lors du Nettoyage des utilisateurs en attente de confirmation' : retourné : '$stdoutRef'" );

}


log_date(  "$ownmodule>DEBUG fin script $ownmodule " );
