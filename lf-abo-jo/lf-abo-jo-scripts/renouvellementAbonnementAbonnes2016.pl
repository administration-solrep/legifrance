
use strict;
use warnings;
require("/DILA/mail/script_abonnement/UtilitairesAbonnes2016.pl");
require("/DILA/mail/script_abonnement/RMIAPI.pl");


my %hash_proprietes_mail = Load_Properties("/DILA/mail/script_abonnement/properties/legifranceEmail.properties");

my $from ="renouvellement\@legifrance.gouv.fr";

my $subject=$hash_proprietes_mail{"email.title.renouvellement"};
my $message=$hash_proprietes_mail{"email.message.renouvellement"};
my $linkMessage=$hash_proprietes_mail{"email.backLink.renouvellement"};

sub traiteMail($$);

my $ownmodule="renouvellementAbonnementAbonnes2016";




# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
#
# tente de récuperer la liste des reabonnements et si on en trouve, envoyer un mail de relance, et si ca s'est bien passé, notifier sword
#
#1.	Récupération de la liste des utilisateurs en cours de réabonnement
#java -jar userEmailClientMail.jar LISTE_ENVOI_REABONNEMENT [DEBUT FIN]
#Retourne la liste des utilisateurs avec statut = « REABONNEMENT » et emailEnvoye a Faux. DEBUT et FIN sont optionnels et doivent être des entiers.
#Il est préférable de récupérer la liste en une seule commande puis de la découper pour la traiter plus rapidement.
#Format de sortie « EMAIL#;#HASH »
#=> Etape 2
#2.	Lecture ligne par ligne
#Si pas de ligne à lire => Etape 5
#Si au moins une ligne à lire => Etape 3
#3.	Envoi du mail
#On envoie le sommaire à l’adresse EMAIL et on utilise le HASH pour les contenus personnalisés de l’email.
#=> Etape 4
#4.	Mise à jour des données
#java -jar userEmailClientMail.jar REABONNEMENT_ENVOYE HASH
#Met à jour la base pour l’utilisateur correspondant au HASH en modifiant la valeur emailEnvoye à True.
#Cette commande retourne le statut de l’utilisateur dans la base à la fin du traitement.
#=> Etape 2
#5.	Fin des traitements


log_date(  "$ownmodule>DEBUG debut script $ownmodule " );
my $stdoutRef= "test";
my $stdoutRef2= "test";

my $returnValue = Appel_RMI_LISTE_ENVOI_REABONNEMENT(\$stdoutRef);
log_date(  "$ownmodule> DEBUG retour de Appel_RMI_LISTE_ENVOI_REABONNEMENT =  $stdoutRef" );

my $count = 0;
my $nb = 0;
while ($stdoutRef =~ /#;#/g) { $count++ }
log_date(  "$ownmodule>INFO il y a $count couples mail/hash au total" );

if ( $count > 0)
{
    log_date ("$ownmodule> INFO j'ai trouve $count elements");



    for my $element (split/\n/, $stdoutRef)
    {
        $nb++;
        log_date ("$ownmodule> DEBUG debut de l element $nb / $count ");

        log_date( "$ownmodule> INFO relance de abonnement en attente pour $element " );

        #david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883
        my ($mail, $hash) = split(/#;#/, $element);

        # envoi de mail et passage de l utilisateur en valide
        log_date ( "$ownmodule> INFO :  boucle $nb / $count : tentative d'envoi de mail et passage de l utilisateur en relance de hash $hash et de mail $mail " );

        # envoi mail
        log_date ( "$ownmodule> DEBUG : boucle $nb / $count : tentative d'envoi de mail..." );
        my $returnValueError=traiteMail($mail, $hash);
        log_date ( "$ownmodule> DEBUG : traiteMail a retourne '$returnValueError' " );

        if ( "$returnValueError" eq "1" ) {
            # sauvegarde des erreurs
            log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant l'envoi du mail de relance d'abonnement de utilisateur de hash $hash et de mail $mail" );
            log_date ( "$ownmodule> ERREUR : on arrete le traitement avec cet utilisateur" );


        } else
        {
            log_date ( "$ownmodule> DEBUG : envoi OK du mail de relance d'abonnement de utilisateur de hash $hash et de mail $mail" );



            # envoi notif OK a sword
            log_date ( "$ownmodule> DEBUG : boucle $nb / $count : tentative de confirmation de la relance via l'api SWORD..." );

          $returnValue = Appel_RMI_REABONNEMENT_ENVOYE(\$stdoutRef2, $hash);
          if ( "$returnValue" ne "0" ) {
                log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant la confirmation de la relance mail de utilisateur de via l'API:  mail : '$mail' , hash = '$hash',  retourné : '$stdoutRef2', code d erreur : '$returnValue'" );
          } else {
                log_date ( "$ownmodule> DEBUG : notification de l'API OK lors de la confirmation de la relance mail de utilisateur de hash '$hash' et de mail '$mail' : retourné : '$stdoutRef2'" );


                log_date ("$ownmodule> INFO : tout s'est bien passe pour l utilisateur de hash $hash et de mail $mail ");


          }

        }

        log_date ("$ownmodule>DEBUG fin de l element $nb / $count ");



    }

}
log_date(  "$ownmodule>DEBUG fin script $ownmodule " );






sub traiteMail($$) {
my ($mail,$hash) = @_;
                print "Mail de relance abonnement a emettre pour l'adresse $mail \n";

                # Construction du mail
                # Envoi du mail
                # Déacement vers le second rértoire
                # from ==> ok
                # construction du sujet ==> $subject
                # construction du message
                # construction du lien
                # ODE modif pour les clients ne gerant pas le html
                my $lien="<a href='$linkMessage$hash'>Lien de reabonnement : $linkMessage$hash</a>";
                my $messageFinal=$message.$lien."\n";
                # Envoi du mail
                &EnvoyerMailMime($from,
                                $mail,
                                $subject,
                                $messageFinal);

}
