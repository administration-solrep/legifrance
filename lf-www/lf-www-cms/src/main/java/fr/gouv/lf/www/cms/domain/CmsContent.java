package fr.gouv.lf.www.cms.domain;

import java.nio.file.Path;

public class CmsContent {

  private String mimeType;
  private CmsContentType cmsContentType;
  private Path path;

  public String getMimeType() {
      return mimeType;
  }

  public void setMimeType(String mimeType) {
      this.mimeType = mimeType;
  }

  public CmsContentType getCmsContentType() {
      return cmsContentType;
  }

  public void setCmsContentType(CmsContentType cmsContentType) {
      this.cmsContentType = cmsContentType;
  }

  public Path getPath() {
      return path;
  }

  public void setPath(Path path) {
      this.path = path;
  }

}
