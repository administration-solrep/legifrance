package fr.gouv.lf.engine.util;

import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.DateTime;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.Optional;

public class ElasticsearchFieldsConversionsUtils {

  public static Optional<Date> getDateFromDocumentFieldIfPresent(JsonData field) {
    Date readDate = null;
    if (field != null) {
      Object valueObject = field.to(Object.class);
      if (valueObject != null) {
        switch (valueObject) {
          case ArrayList<?> objects when !objects.isEmpty() -> {
            Object first = objects.getFirst();
            if (first instanceof Long value) {
              readDate = new Date(value);
            } else if (first instanceof DateTime dateTime) {
              readDate = Date.from(dateTime.toInstant());
            } else if (first instanceof String s) {
              readDate = LegifranceDateUtils.asDate(s, "yyyy-MM-dd'T'HH:mm:ss.SSSX");
            }
          }
          case Long value -> readDate = new Date(value);
          case DateTime dateTime -> readDate = Date.from(dateTime.toInstant());
          case String s -> readDate = LegifranceDateUtils.asDate(s, "yyyy-MM-dd'T'HH:mm:ss.SSSX");
          default -> {
          }
        }
      }
    }
    return Optional.ofNullable(readDate);
  }

  public static Optional<Date> getDateFromValueIfPresent(Object valueObject) {
    Date readDate = null;
    switch (valueObject) {
      case ArrayList<?> objects -> readDate = Date.from(((DateTime) objects.getFirst()).toInstant());
      case Long value -> readDate = new Date(value);
      case Date date -> readDate = date;
      case String s -> readDate = LegifranceDateUtils.asDate(s, "yyyy-MM-dd'T'HH:mm:ss.SSSX");
      case null, default -> {}
    }
    return Optional.ofNullable(readDate);
  }

}
