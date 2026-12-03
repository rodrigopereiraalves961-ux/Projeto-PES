package pt.ul.fc.cli;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.List;
import pt.ul.fc.project.ProjectGenerator;
import pt.ul.fc.project.ProjectSpec;

/** Comando {@code new}: cria um projeto novo a partir do template. */
public final class NewCommand implements Contract {

  /** O groupId usado quando não é indicado nenhum. */
  static final String DEFAULT_GROUP = "com.example";

  private static final String USAGE = "Utilização: harness new <nome> [--group <groupId>]";

  private final ProjectGenerator generator;
  private final Path workingDir;

  /**
   * Cria o comando.
   *
   * @param generator gerador de projetos
   * @param workingDir pasta onde os projetos são criados
   */
  public NewCommand(ProjectGenerator generator, Path workingDir) {
    this.generator = generator;
    this.workingDir = workingDir;
  }

  @Override
  public String name() {
    return "new";
  }

  @Override
  public String description() {
    return "Cria um projeto Java novo com qualidade, Docker e CI configurados";
  }

  @Override
  public int run(List<String> args, PrintStream out, PrintStream err) {
    String name = null;
    String group = DEFAULT_GROUP;
    for (int i = 0; i < args.size(); i++) {
      String arg = args.get(i);
      if ("--group".equals(arg) && i + 1 < args.size()) {
        group = args.get(++i);
      } else if (name == null && !arg.startsWith("-")) {
        name = arg;
      } else {
        err.println("Argumento inesperado: " + arg);
        err.println(USAGE);
        return ExitCode.USAGE;
      }
    }
    if (name == null) {
      err.println(USAGE);
      return ExitCode.USAGE;
    }

    ProjectSpec spec;
    try {
      spec = new ProjectSpec(name, group);
    } catch (IllegalArgumentException e) {
      err.println(e.getMessage());
      return ExitCode.USAGE;
    }

    try {
      Path root = generator.generate(spec, workingDir);
      out.println("Projeto criado em " + root);
      out.println();
      out.println("Próximos passos:");
      out.println("  cd " + spec.name());
      out.println("  git init");
      out.println("  make verify");
      return ExitCode.OK;
    } catch (FileAlreadyExistsException e) {
      err.println("A pasta já existe: " + e.getFile());
      return ExitCode.FAILURE;
    } catch (IOException e) {
      err.println("Erro ao criar o projeto: " + e.getMessage());
      return ExitCode.FAILURE;
    }
  }
}
