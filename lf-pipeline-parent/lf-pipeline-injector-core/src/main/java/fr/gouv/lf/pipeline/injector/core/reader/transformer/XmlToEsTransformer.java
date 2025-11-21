package fr.gouv.lf.pipeline.injector.core.reader.transformer;

public interface XmlToEsTransformer<X, E> {

  public abstract E transform(X xmlBean);

}
