package pt.ul.fc.project;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Substitui marcadores {@code {{nome}}} por valores.
 *
 * <p>Só reconhece nomes sem espaços (letras e algarismos), para não tocar em expressões como
 * {@code ${{ github.ref }}} dos workflows do GitHub Actions.
 */
public final class TemplateRenderer {

  private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([A-Za-z][A-Za-z0-9]*)}}");

  private final Map<String, String> values;

  /**
   * Cria um renderer com os valores a usar.
   *
   * @param values valores por nome de marcador
   */
  public TemplateRenderer(Map<String, String> values) {
    this.values = Map.copyOf(values);
  }

  /**
   * Substitui todos os marcadores do texto.
   *
   * @param template texto com marcadores
   * @return texto com os marcadores substituídos
   * @throws IllegalArgumentException se houver um marcador sem valor
   */
  public String render(String template) {
    Matcher matcher = PLACEHOLDER.matcher(template);
    StringBuilder result = new StringBuilder();
    while (matcher.find()) {
      String key = matcher.group(1);
      String value = values.get(key);
      if (value == null) {
        throw new IllegalArgumentException("Marcador sem valor: {{" + key + "}}");
      }
      matcher.appendReplacement(result, Matcher.quoteReplacement(value));
    }
    matcher.appendTail(result);
    return result.toString();
  }
}
