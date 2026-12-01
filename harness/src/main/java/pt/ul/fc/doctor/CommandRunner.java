package pt.ul.fc.doctor;

import java.util.List;
import java.util.Optional;

/** Corre um programa externo. Existe como interface para os testes não dependerem do sistema. */
public interface CommandRunner {

  /**
   * Corre um comando e devolve a primeira linha do que ele escreveu.
   *
   * @param command programa e argumentos, por exemplo {@code ["git", "--version"]}
   * @return primeira linha do output, ou vazio se o programa não existir ou falhar
   */
  Optional<String> firstLine(List<String> command);
}
