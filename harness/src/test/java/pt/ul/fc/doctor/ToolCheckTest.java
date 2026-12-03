package pt.ul.fc.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ToolCheckTest {

  private static final CommandRunner FOUND = command -> Optional.of("git version 2.43.0");
  private static final CommandRunner MISSING = command -> Optional.empty();

  @Test
  void installedToolIsOkWithVersion() {
    ToolCheck check = new ToolCheck("git", List.of("git", "--version"), true, "dica", FOUND);

    CheckResult result = check.run();

    assertEquals(CheckStatus.OK, result.status());
    assertEquals("git version 2.43.0", result.message());
    assertEquals("", result.hint());
  }

  @Test
  void missingRequiredToolFails() {
    CheckResult result = new ToolCheck("git", List.of("git"), true, "dica", MISSING).run();

    assertEquals(CheckStatus.FAIL, result.status());
    assertEquals("dica", result.hint());
  }

  @Test
  void missingOptionalToolWarns() {
    CheckResult result = new ToolCheck("docker", List.of("docker"), false, "dica", MISSING).run();

    assertEquals(CheckStatus.WARN, result.status());
  }

  @Test
  void runsTheGivenCommand() {
    List<List<String>> received = new ArrayList<>();
    CommandRunner recorder = command -> {
      received.add(command);
      return Optional.empty();
    };

    new ToolCheck("mvn", List.of("mvn", "-v"), true, "dica", recorder).run();

    assertEquals(List.of(List.of("mvn", "-v")), received);
  }
}
