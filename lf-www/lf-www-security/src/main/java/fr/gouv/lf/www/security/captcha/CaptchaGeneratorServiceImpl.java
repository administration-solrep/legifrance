package fr.gouv.lf.www.security.captcha;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class CaptchaGeneratorServiceImpl implements CaptchaGeneratorService{

  private static final SecureRandom RANDOM = new SecureRandom();

  private static final List<String> numberToString = new ArrayList<>();

  @PostConstruct
  public void init() {
    numberToString.add("zéro");
    numberToString.add("un");
    numberToString.add("deux");
    numberToString.add("trois");
    numberToString.add("quatre");
    numberToString.add("cinq");
    numberToString.add("six");
    numberToString.add("sept");
    numberToString.add("huit");
    numberToString.add("neuf");
    numberToString.add("dix");
    numberToString.add("onze");
    numberToString.add("douze");
    numberToString.add("treize");
    numberToString.add("quatorze");
    numberToString.add("quinze");
    numberToString.add("seize");
    numberToString.add("dix-sept");
    numberToString.add("dix-huit");
  }

  @Override
  public CaptchaModel generateRandomCaptcha() {

    // on génére aléatoirement et equiprobablement le type, qui peut être
    // 1 - l'inconnu est le premier terme
    // 2 - l'inconnu est le second terme et le résultat est écrit en lettre
    // 3 - l'inconnu est la somme
    int type = getRandom(1, 4);

    // génération de l'équation
    int x = getRandom(1, 10);
    int y = getRandom(1, 10);
    int z = x + y;

    String strX = String.valueOf(x);
    String strY = String.valueOf(y);
    String strZ = String.valueOf(z);

    // on créé le captcha à partir des valeurs générées aléatoirement
    switch(type) {
      case(1):
        return new CaptchaModel(new CaptchaChallenge("?", strY, strZ), new CaptchaAnswer(strX));
      case(2):
        return new CaptchaModel(new CaptchaChallenge(strX, "?", numberToString.get(z)), new CaptchaAnswer(strY));
      default:
        return new CaptchaModel(new CaptchaChallenge(strX, strY, "?"), new CaptchaAnswer(strZ));
    }
  }

  /**
   * Retourne un entier aléatoire.
   *
   * @param min Valeur minimum incluse
   * @param max Valeur maximum excluse
   * @return Entier aléatoire
   */
  private int getRandom(int min, int max) {
    return RANDOM.nextInt(max - min) + min;
  }

}
