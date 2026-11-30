package pt.ul.fc.doctor;

import java.util.List;

/** Lista das verificações feitas pelo {@code harness doctor}. */
public final class Checks {

  private Checks() {}

  /**
   * Verificações por defeito.
   *
   * @param runner quem corre os programas externos
   * @return verificações, pela ordem em que são mostradas
   */
  public static List<Check> defaults(CommandRunner runner) {
    return List.of(
        new JavaVersionCheck(),
        new ToolCheck("mvn", List.of("mvn", "-v"), true,
            "Instale o Maven 3.9: https://maven.apache.org/install.html", runner),
        new ToolCheck("git", List.of("git", "--version"), true,
            "Instale o Git: https://git-scm.com/downloads", runner),
        new ToolCheck("docker", List.of("docker", "--version"), false,
            "Instale o Docker para usar 'make docker': https://docs.docker.com/get-docker/", runner),
        new ToolCheck("make", List.of("make", "--version"), false,
            "Instale o make para usar os atalhos do Makefile (ex.: apt install make)", runner));
  }
}
