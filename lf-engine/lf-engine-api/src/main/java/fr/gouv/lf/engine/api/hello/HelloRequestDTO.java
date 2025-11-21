package fr.gouv.lf.engine.api.hello;

import java.io.Serializable;

public class HelloRequestDTO implements Serializable {


  private static final long serialVersionUID = 1L;

  private String prefix;
  private String suffix;
  private String name;


  public HelloRequestDTO() {
    super();
  }


  public HelloRequestDTO(String prefix, String name, String suffix) {
    super();
    this.prefix = prefix;
    this.suffix = suffix;
    this.name = name;
  }


  public String getPrefix() {
    return prefix;
  }


  public void setPrefix(String prefix) {
    this.prefix = prefix;
  }


  public String getSuffix() {
    return suffix;
  }


  public void setSuffix(String suffix) {
    this.suffix = suffix;
  }


  public String getName() {
    return name;
  }


  public void setName(String name) {
    this.name = name;
  }




}
