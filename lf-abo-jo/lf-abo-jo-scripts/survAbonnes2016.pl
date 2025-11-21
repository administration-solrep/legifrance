
use strict;
use warnings;
require("/DILA/mail/script_abonnement/UtilitairesAbonnes2016.pl");
require("/DILA/mail/script_abonnement/RMIAPI.pl");


my %hash_proprietes_mail = Load_Properties("/DILA/mail/script_abonnement/properties/legifranceEmail.properties");

my $from ="abonnement\@legifrance.gouv.fr";

my $subject=$hash_proprietes_mail{"email.title.abonnement"};
my $message=$hash_proprietes_mail{"email.message.abonnement"};
my $linkMessage=$hash_proprietes_mail{"email.backLink.abonnement"};

sub traiteMail($$);

my $ownmodule="survAbonnes2016.pl";

# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
# tente de récuperer la liste des abonnements et si on en trouve, envoyer un mail de confirmation, et si ca s'est bien passé, notifier sword
#
#3.3.1 Détail des actions pour Atos
#1.	Récupération de la liste des utilisateurs abonnés au sommaire
#java -jar userEmailClientMail.jar LISTE_ENVOI_SOMMAIRE [DEBUT FIN]
#Retourne la liste des utilisateurs avec statut = « ACTIF » et la date de DernierEnvoi inférieure à la date du jour. DEBUT et FIN sont optionnels et doivent être des entiers.
#Il est préférable de récupérer la liste en une seule commande puis de la découper pour la traiter plus rapidement.
#Les tests ont démontré qu’une liste de 80000 utilisateurs était générée en quelques minutes.
#Format de sortie « EMAIL#;#HASH »
#=> Etape 2
#2.	Lecture ligne par ligne
#Si pas de ligne à lire => Etape 5
#Si au moins une ligne à lire => Etape 3
#3.	Envoi du mail
#On envoie le sommaire à l’adresse EMAIL et on utilise le HASH pour les contenus personnalisés de l’email.
#On va en 4
#4.	Mise à jour des données
#java -jar userEmailClientMail.jar SOMMAIRE_ENVOYE HASH
#Met à jour la base pour l’utilisateur correspondant au HASH en modifiant la date de Dernier envoi à la date du jour.
#Cette commande retourne le statut de l’utilisateur dans la base à la fin du traitement.
#On va en 2
#5.	Fin des traitements


log_date(  "$ownmodule>DEBUG debut script $ownmodule " );
my $stdoutRef= "test";

my $returnValue = Appel_RMI_LISTE_ENVOI_SOMMAIRE(\$stdoutRef, 1, 2);
log_date(  "$ownmodule> DEBUG retour de Appel_RMI_LISTE_ENVOI_SOMMAIRE = $stdoutRef" );

#  Codes retour:
#    0 = OK
#    1 = Problème de connexion avec le serveur
#    2 = Problème avec la configuration
#    3 = Problème avec l'utilisation des arguments des commandes
#    4 = Hash non présent en BDD


if ( "$returnValue" ne "0" ) {


  log_date ( "$ownmodule> ERREUR : une erreur est survenue la verrification du bon fonctionnement de l'API $stdoutRef', code d erreur : '$returnValue'" );

  # Envoi du mail
                &EnvoyerMailMime('integration@legifrance.gouv.fr',
'legifrance@atos.net',
                                '[[LEGIFRANCE][EXPLOIT]] [PROD] TEST KO du lien avec l API Abonnes ',
                                " code d erreur retourne par LISTE_ENVOI_SOMMAIRE : '$returnValue' <br><br>  Rappel des codes retour possibles :<br/>  1 = Problème de connexion avec le serveur, <br/>  2 = Problème avec la configuration,<br/>  3 = Problème avec lutilisation des arguments des commandes, <br/>  4 = Hash non présent en BDD");



} else {
  log_date ( "$ownmodule> DEBUG : surveillance de l'API OK : '$stdoutRef'" );

}
