package pt.ul.fc.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProjectGeneratorTest {

  @TempDir
  Path tmp;

  private final ProjectSpec spec = new ProjectSpec("meu-projeto", "pt.ul.fc");

  @Test
  void generatesEveryFileOfTheRealTemplate() throws IOException {
    Path root = new ProjectGenerator().generate(spec, tmp);

    assertEquals(tmp.resolve("meu-projeto").toAbsolutePath(), root);
    for (String file : new String[] {
        "pom.xml", "Dockerfile", ".dockerignore", ".gitignore", ".github/workflows/ci.yml",
        "Makefile", "AGENTS.md", "README.md", ".pre-commit-config.yaml",
        "src/main/java/pt/ul/fc/meuprojeto/App.java",
        "src/test/java/pt/ul/fc/meuprojeto/AppTest.java"}) {
      assertTrue(Files.isRegularFile(root.resolve(file)), "falta " + file);
    }
  }

  @Test
  void substitutesPlaceholdersInContent() throws IOException {
    Path root = new ProjectGenerator().generate(spec, tmp);

    String pom = Files.readString(root.resolve("pom.xml"));
    assertTrue(pom.contains("<artifactId>meu-projeto</artifactId>"));
    assertTrue(pom.contains("<mainClass>pt.ul.fc.meuprojeto.App</mainClass>"));
    assertTrue(pom.contains("AnnotatedPackages=pt.ul.fc.meuprojeto</arg>"));
    assertTrue(pom.contains("<id>checkerframework</id>"));
    String app = Files.readString(root.resolve("src/main/java/pt/ul/fc/meuprojeto/App.java"));
    assertTrue(app.startsWith("package pt.ul.fc.meuprojeto;"));
    String ci = Files.readString(root.resolve(".github/workflows/ci.yml"));
    assertTrue(ci.contains("${{ github.ref }}"));
    assertFalse(ci.contains("{{projectName}}"));
  }

  @Test
  void generatedProjectConfiguresPreCommitHooks() throws IOException {
    Path root = new ProjectGenerator().generate(spec, tmp);

    String config = Files.readString(root.resolve(".pre-commit-config.yaml"));
    for (String hook : new String[] {"check-yaml", "end-of-file-fixer", "trailing-whitespace"}) {
      assertTrue(config.contains("- id: " + hook), "falta o hook " + hook);
    }
  }

  @Test
  void refusesToOverwriteExistingFolder() throws IOException {
    Files.createDirectory(tmp.resolve("meu-projeto"));

    assertThrows(FileAlreadyExistsException.class,
        () -> new ProjectGenerator().generate(spec, tmp));
  }

  @Test
  void missingTemplateFails() throws IOException {
    try (URLClassLoader empty = new URLClassLoader(new URL[0], null)) {
      ProjectGenerator generator = new ProjectGenerator(empty);

      assertThrows(IOException.class, () -> generator.generate(spec, tmp));
    }
  }

  @Test
  void invalidIndexLineFails() throws IOException {
    ProjectGenerator generator = generatorWithIndex("só-uma-coluna\n");

    assertThrows(IOException.class, () -> generator.generate(spec, tmp));
  }

  @Test
  void targetOutsideProjectFails() throws IOException {
    ProjectGenerator generator = generatorWithIndex("f.tmpl ../fora.txt\n");

    assertThrows(IOException.class, () -> generator.generate(spec, tmp));
  }

  /** Gerador com um template mínimo criado numa pasta temporária. */
  private ProjectGenerator generatorWithIndex(String index) throws IOException {
    Path templates = tmp.resolve("classpath").resolve(ProjectGenerator.TEMPLATE_ROOT);
    Files.createDirectories(templates);
    Files.writeString(templates.resolve("files.txt"), index, StandardCharsets.UTF_8);
    Files.writeString(templates.resolve("f.tmpl"), "x", StandardCharsets.UTF_8);
    URL url = tmp.resolve("classpath").toUri().toURL();
    return new ProjectGenerator(new URLClassLoader(new URL[] {url}, null));
  }
}
