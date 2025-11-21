/**
 *
 */
package fr.gouv.lf.engine.api.model.response.consult;

import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 *
 */
public class EsSections implements Collection<EsSection> {
  private static final String EMPTY_PARAPH = "<p></p>";
  private final List<EsSection> elasticSections = new ArrayList<>();

  public EsSections(List<String> ids, List<String> titles, List<Long> orders,
                    List<String> cids, List<String> states) {
    super();
    checkPathValidity(ids, titles, orders, cids, states, null, null);
    Iterator<String> iteratorIds = ids.iterator();
    Iterator<String> iteratorTitles = titles.iterator();
    Iterator<Long> iteratorOrders = orders.iterator();
    Iterator<String> iteratorCids = cids.iterator();
    Iterator<String> iteratorStates = states.iterator();

    EsSection tmpSection;
    // Le dernier id correspond à un article alors que les titres ne correspondent qu'à des
    // sections
    while (iteratorTitles.hasNext()) {
      tmpSection = new EsSection();
      tmpSection.setId(iteratorIds.next());
      tmpSection.setTitle(iteratorTitles.next());
      tmpSection.setOrder(iteratorOrders.next().intValue());
      tmpSection.setCid(iteratorCids.next());
      tmpSection.setState(iteratorStates.next());
      elasticSections.add(tmpSection);
    }
  }

  public EsSections(List<String> ids, List<String> titles, List<Long> orders,
                    List<String> cids, List<String> states, List<String> renvoi, List<String> renvoiNum,
                    List<Date> datesDebut, List<Date> datesFin, List<String> notaHtml, List<String> notaSectionAafficher) {
    super();
    checkPathValidity(ids, titles, orders, cids, states, renvoi, renvoiNum);
    Iterator<String> iteratorIds = ids.iterator();
    Iterator<String> iteratorTitles = titles.iterator();
    Iterator<Long> iteratorOrders = orders.iterator();
    Iterator<String> iteratorCids = cids.iterator();
    Iterator<String> iteratorStates = states.iterator();
    Iterator<String> iteratorRenvoi = renvoi.iterator();
    Iterator<String> iteratorRenvoiNum = renvoiNum.iterator();
    Iterator<Date> iteratorDateDebut = datesDebut.iterator();
    Iterator<Date> iteratorDateFin = datesFin.iterator();
    Iterator<String> iteratorNotaHtml = notaHtml.iterator();

    EsSection tmpSection;
    // Le dernier id correspond à un article alors que les titres ne correspondent qu'à des
    // sections
    while (iteratorTitles.hasNext()) {
      tmpSection = new EsSection();
      tmpSection.setId(iteratorIds.next());
      tmpSection.setTitle(iteratorTitles.next());
      tmpSection.setOrder(iteratorOrders.next().intValue());
      tmpSection.setCid(iteratorCids.next());
      tmpSection.setState(iteratorStates.next());
      tmpSection.setRenvoi(iteratorRenvoi.next());
      tmpSection.setRenvoiNum(iteratorRenvoiNum.next());

      tmpSection.setDateDebut(iteratorDateDebut.next());
      tmpSection.setDateFin(iteratorDateFin.next());

      String sectionNotaHtml = iteratorNotaHtml.next();
      if (StringUtils.isNotBlank(sectionNotaHtml)) {
        tmpSection.setNotaHtml(sectionNotaHtml.replaceAll(EMPTY_PARAPH, ""));

        if (sectionNotaHtml.startsWith("NOTA : ")) {
          tmpSection.setNotaHtml(tmpSection.getNotaHtml().replaceFirst("NOTA : ", ""));
        }
      }

      for (int i=0; i<notaSectionAafficher.size() ;i++) {
        notaSectionAafficher.set(i, notaSectionAafficher.get(i).replaceAll(EMPTY_PARAPH, ""));
        if (notaSectionAafficher.get(i).startsWith("NOTA : ")) {
          notaSectionAafficher.set(i, notaSectionAafficher.get(i).replaceFirst("NOTA : ", ""));
        }
      }tmpSection.setNotaSectionsAafficher(notaSectionAafficher);

      elasticSections.add(tmpSection);
    }
  }

  private void checkPathValidity(List<String> pathParts, List<String> pathTitles,
                                 List<Long> pathOrders, List<String> pathCids, List<String> pathStates, List<String> pathRenvoi, List<String> pathRenvoiNum) {
    if (pathParts.isEmpty()) {
      throw new IllegalArgumentException(
        "path n'a pas le format attendu. Il doit au moint contenir l'id de l'article");
    }
    if (pathTitles.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathTitle n'ont pas le format attendus. Ils ne doivent différer que d'un élément : l'article");
    }
    if (pathOrders.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathOrder n'ont pas le format attendus.Ils ne doivent différer que d'un élément : l'article");
    }
    if (pathCids.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathCid n'ont pas le format attendus.Ils ne doivent différer que d'un élément : l'article");
    }
    if (pathStates.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathState n'ont pas le format attendus.Ils ne doivent différer que d'un élément : l'article");
    }
    if (pathRenvoi!=null && pathRenvoi.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathRenvoi n'ont pas le format attendus.Ils ne doivent différer que d'un élément : l'article");
    }
    if (pathRenvoiNum!=null && pathRenvoiNum.size() != pathParts.size() - 1) {
      throw new IllegalArgumentException(
        "path et pathRenvoiNum n'ont pas le format attendus.Ils ne doivent différer que d'un élément : l'article");
    }
  }

  @Override
  public boolean add(EsSection e) {
    return elasticSections.add(e);
  }

  @Override
  public boolean addAll(Collection<? extends EsSection> c) {
    return elasticSections.addAll(c);
  }

  @Override
  public void clear() {
    elasticSections.clear();
  }

  @Override
  public boolean contains(Object o) {
    return elasticSections.contains(o);
  }

  @Override
  public boolean containsAll(Collection<?> c) {
    return elasticSections.containsAll(c);
  }

  @Override
  public boolean isEmpty() {
    return elasticSections.isEmpty();
  }

  @Override
  public Iterator<EsSection> iterator() {
    return elasticSections.iterator();
  }

  @Override
  public boolean remove(Object o) {
    return elasticSections.remove(o);
  }

  @Override
  public boolean removeAll(Collection<?> c) {
    return elasticSections.removeAll(c);
  }

  @Override
  public boolean retainAll(Collection<?> c) {
    return elasticSections.retainAll(c);
  }

  @Override
  public int size() {
    return elasticSections.size();
  }

  @Override
  public Object[] toArray() {
    return elasticSections.toArray();
  }

  @Override
  public <T> T[] toArray(T[] a) {
    return elasticSections.toArray(a);
  }

}
