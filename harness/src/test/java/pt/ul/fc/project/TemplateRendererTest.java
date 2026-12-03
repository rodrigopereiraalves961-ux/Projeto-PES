package pt.ul.fc.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class TemplateRendererTest {

  private final TemplateRenderer renderer =
      new TemplateRenderer(Map.of("name", "demo", "group", "pt.ul.fc"));

  @Test
  void replacesAllPlaceholders() {
    assertEquals("demo em pt.ul.fc (demo)", renderer.render("{{name}} em {{group}} ({{name}})"));
  }

  @Test
  void leavesGithubActionsExpressionsUntouched() {
    String yaml = "group: ci-${{ github.ref }}";

    assertEquals(yaml, renderer.render(yaml));
  }

  @Test
  void valuesWithSpecialCharactersAreInsertedLiterally() {
    TemplateRenderer special = new TemplateRenderer(Map.of("x", "$1 \\ fim"));

    assertEquals("[$1 \\ fim]", special.render("[{{x}}]"));
  }

  @Test
  void unknownPlaceholderFails() {
    assertThrows(IllegalArgumentException.class, () -> renderer.render("{{desconhecido}}"));
  }
}
