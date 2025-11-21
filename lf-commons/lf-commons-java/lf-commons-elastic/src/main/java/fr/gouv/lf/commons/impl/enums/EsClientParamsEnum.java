package fr.gouv.lf.commons.impl.enums;

public enum EsClientParamsEnum {

  MAX_CONNECT_NUM("max_connect_num"),
  MAX_CONNECT_PER_ROUTE("max_connect_per_route"),
  CLIENT_NB_THREADS("client_nb_threads"),
  CONNECT_TIMEOUT("connect_timeout"),
  SOCKET_TIMEOUT("socket_timeout");

  private String name;

  public String getName() {
    return name;
  }

  private EsClientParamsEnum(String name) {
    this.name = name;
  }
}
