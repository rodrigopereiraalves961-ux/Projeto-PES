package pt.ul.fc.doctor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.jspecify.annotations.Nullable;

/** Implementação real de {@link CommandRunner}, com {@link ProcessBuilder}. */
public final class ProcessCommandRunner implements CommandRunner {

  /** Tempo máximo à espera de cada programa, para o diagnóstico nunca ficar pendurado. */
  private static final long TIMEOUT_SECONDS = 10;

  @Override
  public Optional<String> firstLine(List<String> command) {
    Path output = null;
    try {
      // A saída vai para um ficheiro temporário: assim o timeout funciona mesmo que o
      // programa escreva muito ou nunca feche a saída. O stderr é ignorado porque pode ter
      // avisos que não são a versão (por exemplo "Picked up JAVA_TOOL_OPTIONS").
      output = Files.createTempFile("harness-doctor", ".txt");
      Process process = new ProcessBuilder(command)
          .redirectOutput(output.toFile())
          .redirectError(ProcessBuilder.Redirect.DISCARD)
          .start();
      if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        return Optional.empty();
      }
      if (process.exitValue() != 0) {
        return Optional.empty();
      }
      return Files.readAllLines(output, StandardCharsets.UTF_8).stream()
          .map(String::strip)
          .filter(line -> !line.isEmpty())
          .findFirst();
    } catch (IOException e) {
      return Optional.empty();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return Optional.empty();
    } finally {
      deleteQuietly(output);
    }
  }

  private static void deleteQuietly(@Nullable Path file) {
    if (file == null) {
      return;
    }
    try {
      Files.deleteIfExists(file);
    } catch (IOException e) {
      // Um ficheiro temporário que fica para trás não é motivo para falhar o diagnóstico.
    }
  }
}
