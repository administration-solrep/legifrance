package fr.gouv.lf.commons.impl.model.index;

import java.util.Date;

import fr.gouv.lf.commons.es.intf.IIdentifiable;

public class IndexMetadata implements IIdentifiable {

  private String id;
  private String description;
  private Date creationDate;
  private Date lastInsertionDate;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getDescription() {
      return description;
  }

  public void setDescription(String description) {
      this.description = description;
  }

  public Date getCreationDate() {
      return creationDate;
  }

  public void setCreationDate(Date creationDate) {
      this.creationDate = creationDate;
  }

  public Date getLastInsertionDate() {
      return lastInsertionDate;
  }

  public void setLastInsertionDate(Date lastInsertionDate) {
      this.lastInsertionDate = lastInsertionDate;
  }

}
