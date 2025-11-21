package fr.gouv.lf.www.form.bocc;

import fr.gouv.lf.www.form.SearchForm;

public abstract class SearchBoccForm extends SearchForm{

  private static final long serialVersionUID = 1L;

  @Override
  public boolean hasNoSortingOptions() {
    return Boolean.FALSE;
  }

  /**
   *
   * @return
   */
  public abstract boolean isSearchForMainBocc();

  /**
   *
   * @return
   */
  public abstract boolean isSearchForTextsBocc();
}
