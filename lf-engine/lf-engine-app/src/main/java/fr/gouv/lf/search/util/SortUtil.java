package fr.gouv.lf.search.util;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.NestedSortValue;
import co.elastic.clients.elasticsearch._types.SortOrder;

public class SortUtil {

  private SortUtil() {
  }

  private static class SortUtilHolder {
      private static final SortUtil INSTANCE = new SortUtil();

      private SortUtilHolder() {
      }
  }

  public static SortUtil getInstance() {
      return SortUtilHolder.INSTANCE;
  }

  public FieldSort.Builder getFieldSort(String field, SortOrder order) {
      return getFieldSort(field, order, false);
  }

  public FieldSort.Builder getFieldSort(String field, SortOrder order, boolean isNested) {
	  FieldSort.Builder sort = new FieldSort.Builder();
      if (order != null) {
        sort.order(order);
      }

      if (field.contains(".") && isNested) {
        String[] path = field.split("\\.");

        sort.nested(buildNestedSort(path, 0).build());
      } else {
        sort.field(field);
      }

      return sort;
  }

  private NestedSortValue.Builder buildNestedSort(String[] path, int iteration) {
	  NestedSortValue.Builder nsvb = new NestedSortValue.Builder();
	  nsvb.path(path[iteration]);

      if (iteration < path.length - 2) {
    	  nsvb.nested(buildNestedSort(path, iteration + 1).build());
      }

      return nsvb;
  }

}
