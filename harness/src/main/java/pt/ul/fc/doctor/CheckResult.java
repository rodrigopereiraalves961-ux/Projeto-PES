package pt.ul.fc.doctor;

import java.util.Objects;

/**
 * Resultado de uma verificação do ambiente.
 *
 * @param name nome curto da verificação, por exemplo {@code java}
 * @param status estado da verificação
 * @param message o que foi encontrado
 * @param hint como resolver o problema; vazio quando o estado é {@link CheckStatus#OK}
 */
public record CheckResult(String name, CheckStatus status, String message, String hint) {

  /**
   * Valida que os campos obrigatórios existem.
   *
   * @throws NullPointerException se algum campo for {@code null}
   */
  public CheckResult {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(status, "status");
    Objects.requireNonNull(message, "message");
    Objects.requireNonNull(hint, "hint");
  }
}
