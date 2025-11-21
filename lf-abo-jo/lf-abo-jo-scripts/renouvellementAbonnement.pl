
use strict;
use warnings;
use File::Find;
use File::Copy;
require("/DILA/mail/script_abonnement/Utilitaires.pl");



my %hash_proprietes_mail = Load_Properties("/DILA/mail/script_abonnement/properties/legifranceEmail.properties");
my %hash_proprietes_mail2 = Load_Properties("/DILA/mail/script_abonnement/properties/legifrance.properties");


my $from ="renouvellement\@legifrance.gouv.fr";

my $repAbonnes=$hash_proprietes_mail2{"liste.abonnes"};
my $subject=$hash_proprietes_mail{"email.title.renouvellement"};
my $message=$hash_proprietes_mail{"email.message.renouvellement"};
my $linkMessage=$hash_proprietes_mail{"email.backLink.renouvellement"};

my $delay=90; # 3 mois
my $dateButoir=(time - ($delay * 86400));

find(\&traiteMail,$repAbonnes);

sub traiteMail() {

        # Construction du mail
        # Envoi du mail
        # Déacement vers le second rértoire

        if (-f $_) {
    # on compare la date du fichier si elle date d'il y a plus de 3 mois
    my $modificationtime = (stat($_))[9];
    if( $modificationtime lt $dateButoir){
    # from ==> ok
                # construction du sujet ==> $subject
                # construction du message
                # construction du lien
                # ODE modif pour les clients ne gerant pas le html
                #my $lien="<a href='$linkMessage$_'>Lien de reabonnement</a>";
    my $lien="<a href='$linkMessage$_'>Lien de reabonnement : $linkMessage$_</a>";
                my $messageFinal=$message.$lien."\n";
                # Envoi du mail
                &EnvoyerMailMime($from,
                                $_,
                                $subject,
                                $messageFinal);
      print "L'utilisateur $_ a ete relance\n";

    }
    else {
      print "L'utilisateur n'est pas a relancer $_\n";
    }
        }
        else {
                print "Pas de traitement de $File::Find::name\n"
        }

}
