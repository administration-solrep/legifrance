#!/usr/bin/perl

use strict;

#
#include <Uses> :)
#
use IPC::SysV qw(IPC_PRIVATE S_IRUSR S_IWUSR IPC_NOWAIT IPC_CREAT);
use IPC::Msg;
use Time::HiRes qw(usleep gettimeofday);
use threads ('yield');
use Net::SMTP;
use File::Find;
use File::Copy 'move';
use MIME::Lite;
use POSIX qw(strftime);
use Encode;
use Switch;
use Time::Local;
use Time::localtime;
use File::Path qw(make_path remove_tree);
use FindBin;

require("$FindBin::Bin/RMIAPI.pl");

#
# Gestion des parametres
#
# 20 est le bon nombre.
# 10 c'est plus long, 30 c'est pareil.
use constant NUMBER_OF_THREAD => 20;
use constant MAIL_FROM => 'legifrance@legifrance.gouv.fr';
use constant MSG_KEY_SEND => 0x62626262;
use constant MSG_KEY_RECV => 0x62626263;
use constant MAIL_TIMEOUT => 5;
use constant TIME_TO_WAIT_THREADS => 10;

sub my_log;

my_log "Demarrage du programme principal";

#
# Init tu calcul du temps de traitement
#
my $time = time;

### init properties et variables de properties
my %hash_proprietes_mail = Load_Properties("$FindBin::Bin/resources/legifranceEmail.properties");
my $mail_server=$hash_proprietes_mail{"email.smtp.adress"};
my_log "utilisation du serveur SMTP $mail_server";


#
# Fichier sommaires
#
my $sommaire_pattern_txt = shift;
die "Le fichier Sommaire TEXT n'existe pas" if (! -f $sommaire_pattern_txt);



#
# Fabrication du mail
#
my $datas = "";
my $subject = "";
open(FIC, $sommaire_pattern_txt) || die "Impossible d'ouvrir le fichier $sommaire_pattern_txt";
while(<FIC>) {
  $subject = "[LEGIFRANCE] $_" if (/^JORF/);
  $datas .= $_;
}
close(FIC);
my $footer_file="$FindBin::Bin/resources/footerSommaire.txt";
open(FIC_FOOTER, $footer_file) || die "Impossible d'ouvrir le fichier $footer_file";
while(<FIC_FOOTER>) {
  $datas .= $_;
}
close(FIC_FOOTER);
my $base_url=$hash_proprietes_mail{"email.base-url"};
$datas =~ s/{\{base-url\}}/$base_url/g;

# Extraction du numéro du JO. Depuis un string type '...JORF n°0160 du 30 juin 2020...'
$datas =~ /JORF [^0-9]{1,4}([0-9]{4})\s+du\s+[0-9a-z]{1,4}\s+[^ ]+\s+([0-9]{4})/;
my $joNum = $2.$1;
my_log "Numéro du JO trouvé : $joNum";

chomp($subject);
die "Impossible de recuperer le sujet du mail" if ($subject !~ /^\[LEGIFRANCE\]/);
my_log "Sujet: $subject";

# Passage du mail en majuscule
$subject =~ s/é/e/;
$subject =~ s/û/u/;
$subject =~ s/ 1 / 01 /;
$subject =~ s/ 2 / 02 /;
$subject =~ s/ 3 / 03 /;
$subject =~ s/ 4 / 04 /;
$subject =~ s/ 5 / 05 /;
$subject =~ s/ 6 / 06 /;
$subject =~ s/ 7 / 07 /;
$subject =~ s/ 8 / 08 /;
$subject =~ s/ 9 / 09 /;
$subject = uc $subject;

my_log "Sujet en majuscule: $subject";

# Remplacement du caractere posant probleme pour le numero
$subject =~ s/°/o /;

#my $tmpsubject = "";

#if ($subject =~ m/(\[.*\].*JORF).*(\d\d\d\d)\sdu.*/i) {
#        $tmpsubject = $1." No ".$2." DU ".Get_Upper_French_Date();
#        $subject=$tmpsubject;
#}

printf("\nSujet du mail = ".$subject."\n");

my $msg;

$msg = MIME::Lite->new(
                From    => MAIL_FROM,
                To      => 'MAIL_TO_PATTERN',
                Subject  => $subject,
                Type    => 'multipart/mixed'
        );
$msg->attach(
      Type  => 'text/plain; charset=UTF-8',
      Data  => "$datas"
  );


$msg = $msg->as_string;

my_log "Entete + corps du mail:";
my_log "==============================\n";
print "$msg\n\n";
my_log "==============================";

my $rep_abonnes_notification=$hash_proprietes_mail{"liste.abonnes.notification"};
if ( !-d $rep_abonnes_notification ) {
    make_path $rep_abonnes_notification;
}


#recupération repertoire abonnés
my $rep_abonnes=$hash_proprietes_mail{"liste.abonnes"};
my_log "Repertoire contenant la liste des abonnes: $rep_abonnes";
if (-e $rep_abonnes)
{
  my_log "Directory $rep_abonnes already exists.";
}
else
{
  make_path "$rep_abonnes" or die "Error creating directory: $rep_abonnes";
}


my_log "before generate files in abonnes rep: ";

# generate files in  abonnes rep
my $outputGen;
my_log "call: /usr/bin/perl $FindBin::Bin/generateAbonnesWorkAbonnes2016.pl $rep_abonnes $joNum";
$outputGen = `/usr/bin/perl $FindBin::Bin/generateAbonnesWorkAbonnes2016.pl $rep_abonnes $joNum`;

print "$outputGen";
my_log "after generate files in abonnes rep: ";

my_log "Repertorie contenant la liste des abonnes: $rep_abonnes";
#
# On cree les mailbox et on les detruit pour ne pas conserver
# des anciennes mailbox non vide
#
my_log "Creation des deux mailbox";
my $msg_send = mailbox_create(MSG_KEY_SEND) || die "Impossible de creer mailbox d'envoi.";
my $msg_recv = mailbox_create(MSG_KEY_RECV) || die "Impossible de creer mailbox de retour.";
my_log "Suppression des deux mailbox";
$msg_send->remove;
$msg_recv->remove;

my_log "(RE)Creation des deux mailbox";
my $msg_recv = mailbox_create(MSG_KEY_SEND) || die "Impossible de creer mailbox d'envoi.";
my $msg_send = mailbox_create(MSG_KEY_RECV) || die "Impossible de creer mailbox de retour.";

#
# Creation de N threads
#
my_log sprintf("Creation des %d threads", NUMBER_OF_THREAD);
foreach(1..NUMBER_OF_THREAD) {
  threads->create('thread', $msg_send, $msg_recv, $msg);
}

#
# On parcour le repertoire abonnes pour envoyer les mails
#

my_log "Parcours du repertoire abonnes ($rep_abonnes)";
find(\&mail_envoi, $rep_abonnes);

# Attente queue vide (Process termine)
my_log "Attente mailbox non vide";
while ($msg_send->stat->qnum > 0) {
  my_log "La mailbox n'est pas encore vide";
  usleep(100000);
}
my_log "La mailbox est desormai vide";
#
# On ferme la mailbox qui n'a plus raison d'etre car vide.
# Par la meme occasion on indique aux threads que c'est termine
#
my_log "Suppression de la mailbox vide";
$msg_send->remove;

# On temporise le temps que tout le monde termine
my_log sprintf("Attente de %d secondes", TIME_TO_WAIT_THREADS);
sleep(TIME_TO_WAIT_THREADS);

#
# Read mail error
# On utilise la 2nd mailbox pour reupeer les mails non envoyes.
my_log "Debut lecture retour threads";
my $str;
my $ret;
my $count = 0;
while (($ret = $msg_recv->rcv($str, 1024, 0, IPC_NOWAIT)) > 0) {
  my_log "Reception d'un message de retour: ret=$ret, str=$str (ret==1 -> erreur envoi, ret==2 -> nombre de mails envoyes)";
  # A gerer plus en detail
  my_log "Mail non envoye: $str" if ($ret == 1);
  $count += $str if ($ret == 2);
}
# On ferme la second mailbox
my_log "Suppression de la seconde mailbox";
$msg_recv->remove;

# Affichage stats finales
my_log sprintf("%d mails ont ete envoye en %d secondes", $count, time - $time);
exit(0);

#
# Fonction pour logger
#
sub my_log {
  my $str = "";
  foreach (@_) {
    $str .= $_;
  }
  my $seconds;
  my $microseconds;
  my $thread = threads->tid;
  ($seconds, $microseconds) = gettimeofday;
  # print strftime("%Y-%m-%d %H:%M:%S:$microseconds", localtime($seconds))." [$thread] $str\n";
  print Get_Time_ForLog($microseconds)." [$thread] $str\n";
}

#
# Fonction appellee par find a chaque fois qu'un fichier (mail) est trouve.
#
sub mail_envoi {
  my_log "Debut mail_envoi pour ($_)";
  return if (! -f);
  my_log "fichier ($_) existe";
  chomp;
  #500 ms / une demi second
  my $essais=3600; # 3600 essais, donc 30 minutes sans depilement de boites
  while ($msg_send->stat->qnum > 200) {
    my_log "La mailbox a au moins 200 messages en attente, on attend 500ms";
    usleep(500000);
    my_log "fin de l'attente";
  $essais--;
  if($essais == 0) {
    # on est arrive a la fin des 3600 essais, on sort a la bourrin
    my_log " trop de tentatives de vidage de file d'attente, on sort du script";
    exit(1);
  }
  }
  my_log "Envoi du mail ($_) dans la mailbox";
  $msg_send->snd(1, $_);

}

# Creation de la mailbox
sub mailbox_create {
  my $key = shift;
  my_log "Creation de la mailbox $key";
  my $msg = new IPC::Msg($key, S_IRUSR | S_IWUSR | IPC_CREAT) || return(0);
  return($msg);
}

# Debut d'un dialogue SMTP
sub smtp_start {
  my $mail = Net::SMTP->new($mail_server, Timeout => MAIL_TIMEOUT);
  my_log "Debut connexion au serveur mail";
  return($mail);
}

# Fin d'un dialogue SMTP
sub smtp_stop {
  my $mail = shift;
  my_log "Arret connexion au serveur mail";
  $mail->quit() if (defined $mail);
}

# Test d'un dialogue SMTP
# Attention cela reset le dialogue
# A NE PAS UTILISER PENDANT UN ENVOI
sub smtp_test
{
  my $mail = shift;
  my_log "Test connexion au serveur mail";
  return($mail->reset());
}

# Envoyer un mail en precisant l'integralite des data
sub smtp_send_all_in
{
  my $mail = shift;
  my $expediteur   = shift;
  my $destinataire = shift;
  my $data = shift;

  my_log "Envoi de mail vers $destinataire";

  $mail->mail($expediteur);
  $mail->to($destinataire);
  $mail->data;
  $mail->datasend("$data");
  return($mail->dataend);
};

#
# Thread qui envoi les mails
#
sub thread {
  my $msg_send = shift;
  my $msg_recv = shift;
  my $msg_string_orig = shift;
  my $mail;
  my $count = 0;
  my $bool;
  my $retry;
  my @errors;

  my_log "Thread cree";
  $mail = smtp_start;
  $bool = defined($mail);

  while ($bool) {
    my_log "Entrer dans la boucle...";
    my $str;
    my $ret;
    my $msg_string = $msg_string_orig;

    # On verifie que la queue est UP
    # Si elle n'est pas UP, c'est que le thread principal l'a detruite
    # Dans ce cas c'est le signal indiquant que c'est la fin du traitement
    # et donc que la queue est vide
    if (!ref($msg_send->stat)) {
      my_log "La mailbox 1 a ete supprimmee. Ceci marque la fin du thread";
      last;
    }

    # On receptionne un mail
    $ret = $msg_send->rcv($str, 1024, 1, IPC_NOWAIT);

    # Si on a rien recu (mailbox vide mais pas inexistante)
    # on fait une courte pause
    if ($ret == 0) {
      # my_log "Rien n'a ete recu dans la mailbox, on s'endort pour 10 ms";
      usleep(10000);
    } else {
      # Si on a recu un mail

      my ($mailaddr, $myhash) = split(/#;#/, $str);
      my_log "Un message a ete recu dans la mailbox, mail pour $mailaddr";

      my_log "Test de la connexion SMTP a massmail";

      # On test la connexion au serveur SMTP 5 fois maximum
      $retry = 5;
      while ($retry > 0) {
        last if (smtp_test($mail));
        $mail = smtp_start;
        my_log "Essai connexion SMTP $retry";
        $retry--;
      }

      # Si au bout de 5 essais ca ne passe pas on log l'erreur et on passe au suivant
      if ($retry == 0){
        my_log "Impossible de se connecter 5 fois";
        push(@errors, $mailaddr);
        next;
      }

      # On remplit le champ To: des entete des mail
      my_log "Mise a jour de l'entete du mail MAIL_TO_PATTERN --> $mailaddr";
      $msg_string =~ s/MAIL_TO_PATTERN/$mailaddr/;

      # On envoi le mail
      # On backup l'erreur s'il y en a une
      # On comptabilise les mails envoyes pour stats
      if (!smtp_send_all_in($mail, MAIL_FROM, $mailaddr, $msg_string)) {
        my_log "Envoi du mail --> NOK";
        push(@errors, $mailaddr);
      } else {
        my_log "Envoi du mail --> OK";
        move("$rep_abonnes/$str", "$rep_abonnes_notification/$str") or die "Je ne peux pas déplacer le fichier $str !";
        my_log "fichier déplacé vers le repertoire de notification : $rep_abonnes_notification/$str";

        $count ++;
      }
    }
  }

  my_log "Fin de la boucle principale, on passe en revue les erreurs";
  # On renvoi les erreurs au thread principal
  foreach (@errors) {
    my_log "Erreur envoyee ($_)";
    $msg_recv->snd(1, $_);
  }

  # On envoi au thread principal le nb de mail envoyes
  my_log "Nombre d'email envoye retourne au thread principal ($count)";
  $msg_recv->snd(2, $count);

  smtp_stop($mail);
  my_log "Fin du thread";
}



####################################
### Renvoi la date jour mois annee #
### en majuscule et en francais    #
####################################
sub Get_Upper_French_Date
{
  my $today = localtime;
  ### L'annee n'est pas codee correctement, il faut ajouter 1900
  my $year = $today->year + 1900;
  ### le mois est code sur [0..11]
  my $month = $today->mon + 1;
  my $day = $today->mday;
  my $french_month = "";

  switch($month) {
    case 1     { $french_month = "JANVIER"}
    case 2 { $french_month = "FEVRIER"}
    case 3 { $french_month = "MARS"}
    case 4 { $french_month = "AVRIL"}
    case 5 { $french_month = "MAI"}
    case 6 { $french_month = "JUIN"}
    case 7 { $french_month = "JUILLET"}
    case 8 { $french_month = "AOUT"}
    case 9 { $french_month = "SEPTEMBRE"}
    case 10 { $french_month = "OCTOBRE"}
    case 11 { $french_month = "NOVEMBRE"}
    case 12 { $french_month = "DECEMBRE"}
        else {}
  }

  my $date = sprintf("%02d ".$french_month." %04d", $day,$year);
  return $date;

}


##############################################################
### Répé l'heure/date courante pour l'horodatage des log #
##############################################################
### Return : la date au format                               #
###          '[YYYYMMDD-HH:MM:SS]'                           #
##############################################################
sub Get_Time_ForLog
{
  my $microsecond = shift;
  my $today = localtime;
  ### L'annén'est pas codécorrectement, il faut ajouter 1900
  my $year = $today->year + 1900;
  ### le mois est codéur [0..11]
  my $month = $today->mon + 1;
  my $date = sprintf("[%04d-%02d-%02d %02d:%02d:%02d:%06d]", $year,$month,$today->mday,$today->hour, $today->min, $today->sec, $microsecond);
  return $date;
}
