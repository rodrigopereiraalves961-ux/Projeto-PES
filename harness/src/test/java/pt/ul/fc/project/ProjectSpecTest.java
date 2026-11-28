package pt.ul.fc.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ProjectSpecTest {

  @Test
  void derivesPackageWithoutHyphens() {
    ProjectSpec spec = new ProjectSpec("meu-projeto", "pt.ul.fc");

    assertEquals("pt.ul.fc.meuprojeto", spec.packageName());
    assertEquals("pt/ul/fc/meuprojeto", spec.packagePath());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"../fora", "Maiusculas", "1comeca-por-numero", "com espaco", "a/b"})
  void rejectsInvalidNames(String name) {
    assertThrows(IllegalArgumentException.class, () -> new ProjectSpec(name, "pt.ul.fc"));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"pt..fc", ".pt", "pt.", "pt.1fc", "pt-ul", "PT.UL"})
  void rejectsInvalidGroupIds(String groupId) {
    assertThrows(IllegalArgumentException.class, () -> new ProjectSpec("app", groupId));
  }
}
