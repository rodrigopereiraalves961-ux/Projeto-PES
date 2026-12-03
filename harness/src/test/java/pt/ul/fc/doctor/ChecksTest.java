package pt.ul.fc.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ChecksTest {

  @Test
  void defaultsCheckJavaMavenGitDockerAndMake() {
    List<String> names = Checks.defaults(command -> Optional.of("v1")).stream()
        .map(check -> check.run().name())
        .toList();

    assertEquals(List.of("java", "mvn", "git", "docker", "make"), names);
  }

  @Test
  void onlyDockerAndMakeAreOptional() {
    List<CheckStatus> statuses = Checks.defaults(command -> Optional.empty()).stream()
        .skip(1)
        .map(check -> check.run().status())
        .toList();

    assertEquals(
        List.of(CheckStatus.FAIL, CheckStatus.FAIL, CheckStatus.WARN, CheckStatus.WARN), statuses);
  }
}
