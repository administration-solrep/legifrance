package fr.gouv.lf.engine.service;

import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.notification.Notification;

@Service
public class NotificationService extends ElasticService {

  public String addNotification(Notification notification) {
      return serviceGeneral.index(EsIndexEnum.DATA_NEXT_NOTIFICATION, notification).id();
  }

}
