
use strict;
use warnings;
use File::Find;
use File::Copy;
require("/DILA/mail/script_abonnement/Utilitaires.pl");



my %hash_proprietes_mail = Load_Properties("/DILA/mail/script_abonnement/properties/legifranceEmail.properties");
my %hash_proprietes_mail2 = Load_Properties("/DILA/mail/script_abonnement/properties/legifrance.properties");

my $from ="renouvellement\@legifrance.gouv.fr";

my $repAbonnes=$hash_proprietes_mail2{"liste.abonnes"};

my $delay=120; # 4 mois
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
                  # unlink "$repAbonnes/$_";
                        print "L'utilisateur $_ a ete deleter\n";
                }
                else {
                        print "L'utilisateur n'est pas a supprimer $_\n";
                }
        }
        else {
                print "Pas de traitement de $File::Find::name\n"
        }

}
