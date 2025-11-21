package fr.gouv.lf.www.security.captcha;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.util.ArrayList;
import java.util.List;

public class HttpServletResponseTestWrapper extends HttpServletResponseWrapper {

  public HttpServletResponseTestWrapper(HttpServletResponse response) {
    super(response);
  }

  List<Cookie> addedCookies = new ArrayList<>();

  @Override
    public void addCookie(Cookie cookie) {
        super.addCookie(cookie);
        addedCookies.add(cookie);
    }

  public List<Cookie> getCookies(){
    return addedCookies;
  }

}
