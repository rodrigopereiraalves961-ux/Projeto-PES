package pt.ul.fc.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CheckResultTest {

  @Test
  void keepsTheGivenValues() {
    CheckResult result = new CheckResult("git", CheckStatus.WARN, "não encontrado", "instale");

    assertEquals("git", result.name());
    assertEquals(CheckStatus.WARN, result.status());
    assertEquals("não encontrado", result.message());
    assertEquals("instale", result.hint());
  }

  @Test
  @SuppressWarnings({"NullAway", "nullness"})
  void rejectsNulls() {
    assertThrows(NullPointerException.class, () -> new CheckResult(null, CheckStatus.OK, "m", ""));
    assertThrows(NullPointerException.class, () -> new CheckResult("x", null, "m", ""));
    assertThrows(NullPointerException.class, () -> new CheckResult("x", CheckStatus.OK, null, ""));
    assertThrows(NullPointerException.class, () -> new CheckResult("x", CheckStatus.OK, "m", null));
  }
}
