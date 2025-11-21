package fr.gouv.lf.www.debug.dto;

import java.util.Date;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

public class ElasticInfoDTO {
  private String indexName;
  private long nbDoc;
  private String usage;
  private Date lastIndex;

  public String getIndexName() {
      return indexName;
  }

  public void setIndexName(String indexName) {
      this.indexName = indexName;
  }

  public long getNbDoc() {
      return nbDoc;
  }

  public void setNbDoc(long nbDoc) {
      this.nbDoc = nbDoc;
  }

  public String getUsage() {
      return usage;
  }

  public void setUsage(String usage) {
      this.usage = usage;
  }

  public Date getLastIndex() {
      return lastIndex;
  }

  public void setLastIndex(Date lastIndex) {
      this.lastIndex = lastIndex;
  }

  public String transformLastIndexDate() {
      return lastIndex == null ? "Pas d'information"
            : LegifranceDateUtils.getDate(lastIndex, "dd/MM/yyyy HH:mm");
  }
}
