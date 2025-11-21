package fr.gouv.lf.www.security.captcha;

import static org.junit.Assert.*;

import org.junit.Test;

public class TokenUtilsTest {

  @Test
  public void testGetToken() {
    String token0 = TokenUtils.getToken(0);
    assertEquals(0, token0.length());
    assertEquals("", token0);

    String token25 = TokenUtils.getToken(25);
    assertEquals(25, token25.length());
    assertNotEquals("", token25);

    String token25_2 = TokenUtils.getToken(25);
    assertEquals(25, token25_2.length());
    assertNotEquals(token25, token25_2);
  }

}
