package fr.gouv.lf.www.consult.jorf.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;

public interface DownloadService {

  public ResponseEntity<StreamingResponseBody> downloadJOFile(String id);

  public ResponseEntity<StreamingResponseBody> downloadFile(String id);

  public String checkFileValidity(String id);

  public FileMetadata getFileMetadata(String id);
}
