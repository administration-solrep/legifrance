
use strict;
use warnings;
use FindBin;
require("$FindBin::Bin/UtilitairesAbonnes2016.pl");
require("$FindBin::Bin/RMIAPI.pl");


my $ownmodule="nettoyageAttenteConfirmationAbonnes2016";


#3.2.3 Gestion des abonnements non confirmés
#Il est possible que le lien de confirmation ne soit pas utilisé par l’abonné, nous avons mis en place une commande permettant de nettoyer la base.
#L’exploitant devra mettre en place un cron quotidien pour cette commande :
#java -jar userEmailClientMail.jar ANCIENS_ABONNEMENT JOURS_ATTENTE
#JOURS_ATTENTE est un entier déterminant le nombre de jour d’attente autorisés pour la confirmation d’un abonnement.
#Cette commande récupère tous les utilisateurs ayant le statut « ABONNEMENT », emailEnvoyé à true et leur date d’inscription inférieure à date du jour – JOURS_ATTENTE.
#Le statut de chaque utilisateur est affiché en retour puis l’utilisateur est supprimé.


# 2 jours d'expiration
my $delay=2;

log_date(  "$ownmodule>DEBUG debut script $ownmodule " );

my $stdoutRef= "test";

my $returnValue = Appel_RMI_ANCIENS_ABONNEMENT(\$stdoutRef, $delay );
if ( "$returnValue" ne "0" ) {
    log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant le Nettoyage des utilisateurs en attente de confirmation : '$stdoutRef', code d erreur : '$returnValue'" );
} else {
    log_date ( "$ownmodule> DEBUG : notification de l'API OK lors du Nettoyage des utilisateurs en attente de confirmation' : retourné : '$stdoutRef'" );
}


log_date(  "$ownmodule>DEBUG fin script $ownmodule " );
