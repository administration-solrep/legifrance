
use strict;
use warnings;
use FindBin;
require("$FindBin::Bin/UtilitairesAbonnes2016.pl");
require("$FindBin::Bin/RMIAPI.pl");


my %hash_proprietes_mail = Load_Properties("$FindBin::Bin/resources/legifranceEmail.properties");

my $from ="abonnement\@legifrance.gouv.fr";

my $subject=$hash_proprietes_mail{"email.title.abonnement"};
my $base_link=$hash_proprietes_mail{"email.backLink.abonnement"};
my $base_url=$hash_proprietes_mail{"email.base-url"};

# construction du message html a partir du fichier sur le disque
my $message="";
my $email_html_file="$FindBin::Bin/resources/emailConfirmationAbonnement.html";
open(FIC_HTML, $email_html_file) || die "Impossible d'ouvrir le fichier $email_html_file";
while(<FIC_HTML>) {
  $message .= $_;
}
close(FIC_HTML);

sub traiteMail($$);

my $ownmodule="confirmAbonnementAbonnes2016";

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
my $stdoutRef2= "test";

my $returnValue = Appel_RMI_LISTE_ENVOI_ABONNEMENT(\$stdoutRef);
log_date(  "$ownmodule> DEBUG retour de Appel_RMI_LISTE_ENVOI_ABONNEMENT =  $stdoutRef" );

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

        log_date( "$ownmodule> INFO confirmation de abonnement en attente pour $element " );

        #david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883
        my ($mail, $hash) = split(/#;#/, $element);

        # envoi de mail et passage de l utilisateur en valide
        log_date ( "$ownmodule> INFO :  boucle $nb / $count : tentative d'envoi de mail et passage de l utilisateur en abonne de hash $hash et de mail $mail " );

        # envoi mail
        log_date ( "$ownmodule> DEBUG : boucle $nb / $count : tentative d'envoi de mail..." );
        my $returnValueError=traiteMail($mail, $hash);
        log_date ( "$ownmodule> DEBUG : traiteMail a retourne '$returnValueError' " );

        if ( "$returnValueError" eq "1" ) {
            # sauvegarde des erreurs
            log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant l'envoi du mail de confirmation d'abonnement de utilisateur de hash $hash et de mail $mail" );
            log_date ( "$ownmodule> ERREUR : on arrete le traitement avec cet utilisateur" );


        } else
        {
            log_date ( "$ownmodule> DEBUG : envoi OK du mail de confirmation d'abonnement de utilisateur de hash $hash et de mail $mail" );



            # envoi notif OK a sword
            log_date ( "$ownmodule> DEBUG : boucle $nb / $count : tentative de confirmation d'envoi via l'api SWORD..." );

          $returnValue = Appel_RMI_CONFIRMATION_ABONNEMENT_ENVOYE(\$stdoutRef2, $hash);
          if ( "$returnValue" ne "0" ) {
                log_date ( "$ownmodule> ERREUR : une erreur est survenue pendant la confirmation du bon envoi du mail via l'API:  mail : '$mail' , hash = '$hash',  retourné : '$stdoutRef2', code d erreur : '$returnValue'" );
          } else {
                log_date ( "$ownmodule> DEBUG : notification de l'API OK lors de la confirmation d'abonnement de utilisateur de hash '$hash' et de mail '$mail' : retourné : '$stdoutRef2'" );


                log_date ("$ownmodule> INFO : tout s'est bien passe pour l utilisateur de hash $hash et de mail $mail ");


          }

        }

        log_date ("$ownmodule>DEBUG fin de l element $nb / $count ");



    }

}
log_date(  "$ownmodule>DEBUG fin script $ownmodule " );












sub traiteMail ($$){
my ($mail,$hash) = @_;


        # Construction du mail
        # Envoi du mail
        # Déacement vers le second rértoire

                print "Mail de confirmation abonnement a emettre pour l'adresse $mail \n";

                # from ==> ok
                # construction du sujet ==> $subject
                # construction du message
                # construction du lien
                #  my $lien="<a href='$linkMessage$_'>Lien d'abonnement</a>";
                # ODE modif pour les clients ne gerant pas le html
                # Envoi du mail
                my $link = $base_link.$hash;
                (my $messageFinal = $message) =~ s/{\{link\}}/$link/g;
                $messageFinal =~ s/{\{base-url\}}/$base_url/g;
                $messageFinal =~ s/{\{hash\}}/$hash/g;

                &EnvoyerMailMime($from,
                                $mail,
                                $subject,
                                $messageFinal);
                # move ("$repSource/$_","$repDestination/$_");

}
