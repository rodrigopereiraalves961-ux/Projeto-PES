package pt.ul.fc.project;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Dados de um projeto novo, já validados.
 *
 * @param name nome do projeto (também é o nome da pasta e o artifactId)
 * @param groupId groupId do Maven, por exemplo {@code pt.ul.fc}
 */
public record ProjectSpec(String name, String groupId) {

  /** Minúsculas, algarismos e hífenes, começa por letra. Impede caminhos como "../x". */
  private static final Pattern NAME = Pattern.compile("[a-z][a-z0-9-]{0,49}");

  /** Segmentos separados por pontos, cada um contẽm um identificador Java válido em minúsculas. */
  private static final Pattern GROUP_ID = Pattern.compile("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)*");

  /**
   * Valida os dados.
   *
   * @throws IllegalArgumentException se o nome ou o groupId forem inválidos
   */
  public ProjectSpec {
    if (name == null || !NAME.matcher(name).matches()) {
      throw new IllegalArgumentException(
          "Nome inválido: '" + name + "'. Use minúsculas, algarismos e hífenes"
              + " (começando por letra, máx. 50).");
    }
    if (groupId == null || !GROUP_ID.matcher(groupId).matches()) {
      throw new IllegalArgumentException(
          "groupId inválido: '" + groupId + "'. Exemplo válido: pt.ul.fc");
    }
  }

  /**
   * Package Java do projeto: o groupId seguido do nome sem hífenes.
   *
   * @return package, por exemplo {@code pt.ul.fc.nomeprojeto}
   */
  public String packageName() {
    return groupId + "." + name.replace("-", "").toLowerCase(Locale.ROOT);
  }

  /**
   * Caminho correspondente ao package.
   *
   * @return caminho, por exemplo {@code pt/ul/fc/nomeprojeto}
   */
  public String packagePath() {
    return packageName().replace('.', '/');
  }
}
