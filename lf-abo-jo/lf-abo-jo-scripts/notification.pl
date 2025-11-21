#!/usr/bin/perl

use strict;

use FindBin;
use Time::HiRes qw(usleep gettimeofday);
use threads ('yield');

require("$FindBin::Bin/RMIAPI.pl");

sub my_log;

my $sommaire_pattern_txt = shift;

my %hash_proprietes_mail = Load_Properties("$FindBin::Bin/resources/legifranceEmail.properties");
my $rep_notif=$hash_proprietes_mail{"liste.abonnes.notification"};
my_log "utilisation du repertoire de notification $rep_notif";

my $datas = "";
open(FIC, $sommaire_pattern_txt) || die "Impossible d'ouvrir le fichier $sommaire_pattern_txt";
while(<FIC>) {
  $datas .= $_;
}
close(FIC);

# Extraction du numéro du JO. Depuis un string type '...JORF n°0160 du 12 juillet 1998...'
$datas =~ /JORF [^0-9]{1,4}([0-9]{4})\s+du\s+[0-9a-z]{1,4}\s+[^ ]+\s+([0-9]{4})/;
my $joNum = $2.$1;
my_log "Numéro du JO trouvé : $joNum";

my_log "notification SOMMAIRE_ENVOYE début";
my $stdoutRef= "";
my $retCode = Appel_RMI_SOMMAIRE_ENVOYE_DOSSIER(\$stdoutRef, $joNum, $rep_notif);
my_log "notification SOMMAIRE_ENVOYE fin";
exit($retCode);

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
