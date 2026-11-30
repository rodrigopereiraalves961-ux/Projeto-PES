package pt.ul.fc.doctor;

import java.util.List;
import java.util.Optional;

/** Verifica se um programa externo está instalado, correndo-o com um argumento de versão. */
public final class ToolCheck implements Check {

  private final String name;
  private final List<String> command;
  private final boolean required;
  private final String hint;
  private final CommandRunner runner;

  /**
   * Cria a verificação.
   *
   * @param name nome curto, por exemplo {@code git}
   * @param command comando que mostra a versão, por exemplo {@code ["git", "--version"]}
   * @param required se a falta do programa é uma falha ({@code true}) ou só um aviso
   * @param hint como instalar o programa
   * @param runner quem corre o comando
   */
  public ToolCheck(String name, List<String> command, boolean required, String hint,
      CommandRunner runner) {
    this.name = name;
    this.command = List.copyOf(command);
    this.required = required;
    this.hint = hint;
    this.runner = runner;
  }

  @Override
  public CheckResult run() {
    Optional<String> version = runner.firstLine(command);
    if (version.isPresent()) {
      return new CheckResult(name, CheckStatus.OK, version.get(), "");
    }
    CheckStatus status = required ? CheckStatus.FAIL : CheckStatus.WARN;
    return new CheckResult(name, status, "não encontrado", hint);
  }
}
