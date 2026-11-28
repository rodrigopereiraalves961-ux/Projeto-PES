package pt.ul.fc.project;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gera um projeto novo a partir do template incluído no jar. */
public final class ProjectGenerator {

  /** Pasta do template dentro do classpath. */
  static final String TEMPLATE_ROOT = "templates/java-maven/";

  /**
   * Índice do template: cada linha tem "recurso destino". Dentro de um jar não é possível
   * listar uma pasta de recursos de forma fiável, por isso a lista é explícita.
   */
  static final String INDEX = TEMPLATE_ROOT + "files.txt";

  private final ClassLoader loader;

  /** Usa o template incluído no jar da harness. */
  public ProjectGenerator() {
    this(ProjectGenerator.class.getClassLoader());
  }

  /**
   * Usa os recursos de outro class loader (útil para testes).
   *
   * @param loader class loader de onde ler o template
   */
  ProjectGenerator(ClassLoader loader) {
    this.loader = loader;
  }

  /**
   * Cria o projeto numa pasta nova com o nome do projeto.
   *
   * @param spec dados do projeto
   * @param parent pasta onde criar o projeto
   * @return pasta do projeto criado
   * @throws FileAlreadyExistsException se a pasta do projeto já existir
   * @throws IOException se não for possível ler o template ou escrever os ficheiros
   */
  public Path generate(ProjectSpec spec, Path parent) throws IOException {
    Path root = parent.resolve(spec.name()).toAbsolutePath().normalize();
    if (Files.exists(root)) {
      throw new FileAlreadyExistsException(root.toString(), null, "a pasta já existe");
    }
    TemplateRenderer renderer = new TemplateRenderer(Map.of(
        "projectName", spec.name(),
        "groupId", spec.groupId(),
        "package", spec.packageName(),
        "packagePath", spec.packagePath()));

    for (String[] entry : readIndex()) {
      Path target = root.resolve(renderer.render(entry[1])).normalize();
      Path folder = target.getParent();
      // Defesa extra: mesmo com um índice mal escrito, nunca se escreve fora do projeto.
      if (folder == null || !folder.startsWith(root) || target.equals(root)) {
        throw new IOException("Destino fora do projeto: " + entry[1]);
      }
      String content = renderer.render(read(TEMPLATE_ROOT + entry[0]));
      Files.createDirectories(folder);
      Files.writeString(target, content, StandardCharsets.UTF_8);
    }
    return root;
  }

  private List<String[]> readIndex() throws IOException {
    List<String[]> entries = new ArrayList<>();
    for (String line : read(INDEX).split("\\R")) {
      String trimmed = line.strip();
      if (trimmed.isEmpty() || trimmed.startsWith("#")) {
        continue;
      }
      String[] parts = trimmed.split("\\s+");
      if (parts.length != 2) {
        throw new IOException("Linha inválida no índice do template: " + line);
      }
      entries.add(parts);
    }
    return entries;
  }

  private String read(String resource) throws IOException {
    try (InputStream in = loader.getResourceAsStream(resource)) {
      if (in == null) {
        throw new IOException("Recurso do template não encontrado: " + resource);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
