package fr.gouv.lf.engine.exception.notification;

public class NotificationFactoryException extends RuntimeException {

  private static final long serialVersionUID = 1535591965586759467L;

  public static final String FIELD_ABSENT =
        "Le document ne contient pas le champ %s";
  public static final String FIELD_VALUE_UNKNOWN = "La valeur %s de %s est inconnue";
  public static final String FIELD_EMPTY = "Un champ de la notification est vide";
  public static final String NOTIFICATION_TYPE_UNKNOWN =
        "Le type de notification %s n'est pas géré";

  public NotificationFactoryException(String message) {
      super(message);
  }

}
