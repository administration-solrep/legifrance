package fr.gouv.lf.www.consult.prevnext;

public class PrevNextButtonData {

    private String ancre;

    private boolean found;

    private boolean anchorFound;

    private String prev;

    private String next;

    private String requestUri;

    public String getAncre() {
        return ancre;
    }

    public void setAncre(String ancre) {
        this.ancre = ancre;
    }

    public boolean isFound() {
        return found;
    }

    public void setFound(boolean found) {
        this.found = found;
    }

    public boolean isAnchorFound() {
        return anchorFound;
    }

    public void setAnchorFound(boolean anchorFound) {
        this.anchorFound = anchorFound;
    }

    public String getPrev() {
        return prev;
    }

    public void setPrev(String prev) {
        this.prev = prev;
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }

    public String getRequestUri() {
        return requestUri;
    }

    public void setRequestUri(String requestUri) {
        this.requestUri = requestUri;
    }
}
