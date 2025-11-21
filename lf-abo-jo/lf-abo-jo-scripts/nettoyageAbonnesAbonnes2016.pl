
use strict;
use warnings;
require("/DILA/mail/script_abonnement/UtilitairesAbonnes2016.pl");
require("/DILA/mail/script_abonnement/RMIAPI.pl");



my $ownmodule="nettoyageAbonnesAbonnes2016";

#
#
# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
#3.6.3 Nettoyage des utilisateurs désabonnés
#Détail de l’étape 4 :
#Une fois par jour, il faudra supprimer de la base tous les utilisateurs avec le statut « DESABONNEMENT » et emailEnvoye à Vrai.
#java -jar userEmailClientMail.jar NETTOYAGE_DESABONNEMENT
#Cette commande retourne la liste de tous les utilisateurs répondant aux critères :
#-	Statut « DESABONNEMENT »
#-	EmailEnvoye à Vrai
#Pour chaque utilisateur on affiche l’utilisateur puis on le supprime.
#
#

log_date(  "$ownmodule>DEBUG debut script $ownmodule " );


my $stdoutRef= "test";

my $returnValue = Appel_RMI_NETTOYAGE_DESABONNEMENT(\$stdoutRef);
if ( "$returnValue" ne "0" ) {
    log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant le Nettoyage des utilisateurs désabonnés : '$stdoutRef', code d erreur : '$returnValue'" );
} else {
    log_date ( "$ownmodule> DEBUG : notification de l'API OK lors du nettoyage des utilisateurs désabonnés' : retourné : '$stdoutRef'" );

}


log_date(  "$ownmodule>DEBUG fin script $ownmodule " );
