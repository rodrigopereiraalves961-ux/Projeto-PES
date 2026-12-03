package pt.ul.fc.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.doctor.Check;
import pt.ul.fc.doctor.CheckResult;
import pt.ul.fc.doctor.CheckStatus;

class DoctorCommandTest {

  private static final Check OK = () -> new CheckResult("java", CheckStatus.OK, "Java 21", "");
  private static final Check WARN =
      () -> new CheckResult("docker", CheckStatus.WARN, "não encontrado", "instale o Docker");
  private static final Check FAIL =
      () -> new CheckResult("git", CheckStatus.FAIL, "não encontrado", "instale o Git");

  private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
  private PrintStream out;
  private PrintStream err;

  @BeforeEach
  void setUp() {
    out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
    err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
  }

  private String out() {
    return outBytes.toString(StandardCharsets.UTF_8);
  }

  @Test
  void warningsDoNotFail() {
    int code = new DoctorCommand(List.of(OK, WARN)).run(List.of(), out, err);

    assertEquals(ExitCode.OK, code);
    assertTrue(out().contains("[OK]"));
    assertTrue(out().contains("[AVISO]"));
    assertTrue(out().contains("-> instale o Docker"));
    assertTrue(out().contains("0 falha(s), 1 aviso(s)"));
  }

  @Test
  void anyFailureReturnsFailure() {
    int code = new DoctorCommand(List.of(OK, FAIL)).run(List.of(), out, err);

    assertEquals(ExitCode.FAILURE, code);
    assertTrue(out().contains("[FALHA]"));
    assertTrue(out().contains("1 falha(s), 0 aviso(s)"));
  }

  @Test
  void jsonOutputForAgents() {
    int code = new DoctorCommand(List.of(OK, FAIL)).run(List.of("--json"), out, err);

    assertEquals(ExitCode.FAILURE, code);
    assertEquals("{\"ok\":false,\"checks\":["
        + "{\"name\":\"java\",\"status\":\"OK\",\"message\":\"Java 21\",\"hint\":\"\"},"
        + "{\"name\":\"git\",\"status\":\"FAIL\",\"message\":\"não encontrado\","
        + "\"hint\":\"instale o Git\"}]}" + System.lineSeparator(), out());
  }

  @Test
  void unknownArgumentIsUsageError() {
    int code = new DoctorCommand(List.of(OK)).run(List.of("--xpto"), out, err);

    assertEquals(ExitCode.USAGE, code);
    assertTrue(errBytes.toString(StandardCharsets.UTF_8).contains("Utilização: harness doctor"));
  }

  @Test
  void quoteEscapesSpecialCharacters() {
    assertEquals("\"a\\\"b\\\\c\\nd\\re\\tf\\u0001\"",
        DoctorCommand.quote("a\"b\\c\nd\re\tf\u0001"));
  }

  @Test
  void hasNameAndDescription() {
    DoctorCommand command = new DoctorCommand(List.of());

    assertEquals("doctor", command.name());
    assertTrue(command.description().contains("--json"));
  }
}
