package pt.ul.fc.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import pt.ul.fc.project.ProjectGenerator;

class NewCommandTest {

  @TempDir
  Path tmp;

  private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
  private PrintStream out;
  private PrintStream err;
  private NewCommand command;

  @BeforeEach
  void setUp() {
    out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
    err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
    command = new NewCommand(new ProjectGenerator(), tmp);
  }

  private String err() {
    return errBytes.toString(StandardCharsets.UTF_8);
  }

  @Test
  void createsProjectWithDefaultGroup() throws IOException {
    int code = command.run(List.of("demo"), out, err);

    assertEquals(ExitCode.OK, code);
    assertTrue(outBytes.toString(StandardCharsets.UTF_8).contains("Projeto criado"));
    String pom = Files.readString(tmp.resolve("demo/pom.xml"));
    assertTrue(pom.contains("<groupId>" + NewCommand.DEFAULT_GROUP + "</groupId>"));
  }

  @Test
  void createsProjectWithGivenGroup() {
    int code = command.run(List.of("demo", "--group", "pt.ul.fc"), out, err);

    assertEquals(ExitCode.OK, code);
    assertTrue(Files.exists(tmp.resolve("demo/src/main/java/pt/ul/fc/demo/App.java")));
  }

  @Test
  void missingNameIsUsageError() {
    assertEquals(ExitCode.USAGE, command.run(List.of(), out, err));
    assertTrue(err().contains("Utilização: harness new"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"--xpto", "--group"})
  void unexpectedOptionIsUsageError(String option) {
    assertEquals(ExitCode.USAGE, command.run(List.of("demo", option), out, err));
    assertTrue(err().contains("Argumento inesperado"));
  }

  @Test
  void secondNameIsUsageError() {
    assertEquals(ExitCode.USAGE, command.run(List.of("a", "b"), out, err));
  }

  @Test
  void invalidNameIsUsageError() {
    assertEquals(ExitCode.USAGE, command.run(List.of("../fora"), out, err));
    assertTrue(err().contains("Nome inválido"));
  }

  @Test
  void existingFolderIsFailure() throws IOException {
    Files.createDirectory(tmp.resolve("demo"));

    assertEquals(ExitCode.FAILURE, command.run(List.of("demo"), out, err));
    assertTrue(err().contains("A pasta já existe"));
  }

  @Test
  void ioErrorIsFailure() throws IOException {
    Path file = tmp.resolve("ficheiro");
    Files.writeString(file, "não é uma pasta");
    NewCommand broken = new NewCommand(new ProjectGenerator(), file);

    assertEquals(ExitCode.FAILURE, broken.run(List.of("demo"), out, err));
    assertTrue(err().contains("Erro ao criar o projeto"));
  }

  @Test
  void hasNameAndDescription() {
    assertEquals("new", command.name());
    assertTrue(command.description().contains("projeto"));
  }
}