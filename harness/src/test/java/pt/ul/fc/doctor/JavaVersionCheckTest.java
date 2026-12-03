package pt.ul.fc.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JavaVersionCheckTest {

  @Test
  void minimumVersionIsOk() {
    CheckResult result = new JavaVersionCheck(21).run();

    assertEquals(CheckStatus.OK, result.status());
    assertEquals("Java 21", result.message());
    assertEquals("", result.hint());
  }

  @Test
  void olderVersionFailsWithHint() {
    CheckResult result = new JavaVersionCheck(17).run();

    assertEquals(CheckStatus.FAIL, result.status());
    assertTrue(result.message().contains("17"));
    assertTrue(result.hint().contains("JDK 21"));
  }

  @Test
  void currentJavaIsOk() {
    assertEquals(CheckStatus.OK, new JavaVersionCheck().run().status());
  }
}
