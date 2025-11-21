package fr.gouv.lf.pipeline.injector.model.delta_mode;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.w3c.dom.Document;

import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementEnum;

public class XmlDatas {
  /**
   * Document XML parsé
   */
  private Document document;

  /**
   * Chemin absolu vers le fichier
   */
  private Path filepath;

  /**
   * Nom du fichier
   */
  private String filename;

  /**
   * Chemin vers la resource (chemin relatif)
   */
  private Path resourcePath;

  /**
   * Chemin d'origine vers la resource
   */
  private Path originResourcePath;

  /**
   * id du document lu
   */
  private String id;

  /**
   * cid du document lu
   */
  private String cid;

  /**
   * cid du texte (si le document lu est associé à un texte)
   */
  private String textCid;

  /**
   * id du texte (si le document lu est associé à un texte)
   */
  private String textId;

  /**
   * fonds du document lu
   */
  private FondsEnum fonds;

  /**
   * type de l'élément lu
   */
  private TypeElementEnum type;

  /**
   * liste des conteneurs attachés à l'élément lu
   */
  private Set<String> containersId;

  /**
   * liste des identifiants des textes attachés à l'élément lu
   */
  private Set<String> textIdentifiers;

  /**
   * liste des identifiant pré-calculés, relatif à l'élément lu
   */
  protected Set<String> computedIdentifiers;

  private boolean isJoceContainer;

  /**
   * Etat du document (vigueur,...)
   */
  private String state;

  /**
   * Contenu du fichier (ligne par ligne)
   */
  private List<String> fileContent;

  /**
   * Date de début de validité de l'élément
   */
  private Date dateDebut;

  /**
   * Date de fin de validité de l'élément
   */
  private Date dateFin;

  /**
   * Constructeur
   */
  public XmlDatas() {
      // NOP
  }

  public String getFilename() {
      return filename;
  }

  public void setFilename(String filename) {
      this.filename = filename;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public FondsEnum getFonds() {
      return fonds;
  }

  public void setFonds(FondsEnum fonds) {
      this.fonds = fonds;
  }

  public TypeElementEnum getType() {
      return type;
  }

  public void setType(TypeElementEnum type) {
      this.type = type;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public Set<String> getContainersId() {
      return containersId;
  }

  public void setContainersId(Set<String> containersId) {
      this.containersId = containersId;
  }

  public Set<String> getTextIdentifiers() {
      return textIdentifiers;
  }

  public void setTextIdentifiers(Set<String> textIdentifiers) {
      this.textIdentifiers = textIdentifiers;
  }

  public String getTextId() {
      return textId;
  }

  public void setTextId(String textId) {
      this.textId = textId;
  }

  public Set<String> getComputedIdentifiers() {
      return computedIdentifiers;
  }

  public void setComputedIdentifiers(Set<String> computedIdentifiers) {
      this.computedIdentifiers = computedIdentifiers;
  }

  public Path getResourcePath() {
      return resourcePath;
  }

  public void setResourcePath(Path resourcePath) {
      this.resourcePath = resourcePath;
  }

  public Path getFilepath() {
      return filepath;
  }

  public void setFilepath(Path filepath) {
      this.filepath = filepath;
  }

  public Document getDocument() {
      return document;
  }

  public void setDocument(Document document) {
      this.document = document;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  /**
   * @return the originResourcePath
   */
  public Path getOriginResourcePath() {
      return originResourcePath;
  }

  /**
   * @param originResourcePath
   *           the originResourcePath to set
   */
  public void setOriginResourcePath(Path originResourcePath) {
      this.originResourcePath = originResourcePath;
  }

  /**
   * @return the isJoceContainer
   */
  public boolean isJoceContainer() {
      return isJoceContainer;
  }

  /**
   * @param isJoceContainer
   *           the isJoceContainer to set
   */
  public void setJoceContainer(boolean isJoceContainer) {
      this.isJoceContainer = isJoceContainer;
  }

  /**
   * @return the state
   */
  public String getState() {
      return state;
  }

  /**
   * @param state
   *           the state to set
   */
  public void setState(String state) {
      this.state = state;
  }

  /**
   * @return the fileContent
   */
  public List<String> getFileContent() {
      return fileContent;
  }

  /**
   * @param fileContent
   *           the fileContent to set
   */
  public void setFileContent(List<String> fileContent) {
      this.fileContent = fileContent;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }
}
