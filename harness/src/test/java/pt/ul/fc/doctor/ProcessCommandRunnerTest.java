package pt.ul.fc.doctor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Corre programas reais: usa o próprio java, que existe sempre onde os testes correm. */
class ProcessCommandRunnerTest {

  private final String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
  private final ProcessCommandRunner runner = new ProcessCommandRunner();

  @Test
  void returnsFirstLineOfExistingProgram() {
    String line = runner.firstLine(List.of(java, "--version")).orElseThrow();

    assertTrue(line.contains(String.valueOf(Runtime.version().feature())), line);
  }

  @Test
  void missingProgramIsEmpty() {
    assertTrue(runner.firstLine(List.of("programa-que-nao-existe-xyz")).isEmpty());
  }

  @Test
  void failingProgramIsEmpty() {
    assertEquals(Optional.empty(), runner.firstLine(List.of(java, "--opcao-invalida")));
  }
}
