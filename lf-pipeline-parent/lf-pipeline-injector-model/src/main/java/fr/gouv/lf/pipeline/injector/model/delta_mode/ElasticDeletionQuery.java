package fr.gouv.lf.pipeline.injector.model.delta_mode;

import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.pipeline.injector.enums.ElasticDeletionQueryType;

public class ElasticDeletionQuery {

  private EsIndexEnum index;
  private ElasticDeletionQueryType deletionType;
  private String identifier;
  private String parentIdentifier;
  private String query;

  /**
   * Constructeur par défaut
   */
  public ElasticDeletionQuery() {

  }

  /**
   * @return the index
   */
  public EsIndexEnum getIndex() {
      return index;
  }

  /**
   * @param index
   *           the index to set
   */
  public void setIndex(EsIndexEnum index) {
      this.index = index;
  }

  /**
   * @return the deletion type
   */
  public ElasticDeletionQueryType getDeletionType() {
      return deletionType;
  }

  /**
   * @param deletionType
   *           the deletion type
   */
  public void setDeletionType(ElasticDeletionQueryType deletionType) {
      this.deletionType = deletionType;
  }

  /**
   * @return the identifier
   */
  public String getIdentifier() {
      return identifier;
  }

  /**
   * @param identifier
   *           the identifier to set
   */
  public void setIdentifier(String identifier) {
      this.identifier = identifier;
  }

  /**
   * @return the parentIdentifier
   */
  public String getParentIdentifier() {
      return parentIdentifier;
  }

  /**
   * @param parentIdentifier
   *           the parentIdentifier to set
   */
  public void setParentIdentifier(String parentIdentifier) {
      this.parentIdentifier = parentIdentifier;
  }

  /**
   * @return the query
   */
  public String getQuery() {
      return query;
  }

  /**
   * @param query
   *           the query to set
   */
  public void setQuery(String query) {
      this.query = query;
  }
}
