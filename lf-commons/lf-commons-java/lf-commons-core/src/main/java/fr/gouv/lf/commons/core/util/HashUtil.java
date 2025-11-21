package fr.gouv.lf.commons.core.util;

import java.util.Base64;

import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;

public class HashUtil {

  /**
   * Méthode permettant de hasher une string en prenant en compte un type de données (== nom du
   * champ / type de variable) afin d'éviter un peu plus les collusions. Le but de cette méthode
   * est de réduire le nombre de caractère d'une string et non pas de la <b>crypter</b> il n'y a
   * pas d'objectif de sécurisation ici
   *
   * @param type
   *           : nom du champ que l'on souhaite hasher (ex : nom du paramètre d'une url, nom de
   *           variable java...)
   * @param strToHash
   *           : le contenu que l'on souhaite hasher
   * @return
   */
  public static String hashString(String type, String strToHash) {

      // A l'heure actuelle il s'agit de la fonction de hashage la plus rapide et avec le moins de
      // collusion
      HashFunction hf = Hashing.murmur3_32();
      HashCode hc = hf.newHasher().putString(type, Charsets.UTF_8)
            .putString(strToHash, Charsets.UTF_8).hash();

      return Base64.getUrlEncoder().encodeToString(hc.asBytes());
  }

}
