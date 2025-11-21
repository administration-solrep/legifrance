/**
 *
 */
package fr.gouv.lf.www.consult.jorf.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.www.consult.jorf.repository.DownloadRepository;

@Service
@PropertySource(value = "classpath:/application.properties")
public class DownloadServiceImpl implements DownloadService {


  @Autowired
  private DownloadRepository dlRepo;

  @Override
  public ResponseEntity<StreamingResponseBody> downloadJOFile(String id) {
      return dlRepo.downloadJOFile(id);
  }

  @Override
  public ResponseEntity<StreamingResponseBody> downloadFile(String id) {
      return dlRepo.downloadFile(id);
  }

  @Override
  public String checkFileValidity(String id) {
      return dlRepo.checkFileValidity(id);
  }

  @Override
  public FileMetadata getFileMetadata(String id) {
      return dlRepo.getFileMetadata(id);
  }
}
