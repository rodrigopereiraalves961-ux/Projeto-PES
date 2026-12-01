package pt.ul.fc;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import pt.ul.fc.cli.Cli;
import pt.ul.fc.cli.ExitCode;
import pt.ul.fc.cli.NewCommand;
import pt.ul.fc.project.ProjectGenerator;
import pt.ul.fc.cli.DoctorCommand;
import pt.ul.fc.doctor.Checks;
import pt.ul.fc.doctor.ProcessCommandRunner;

/** Ponto de entrada da harness. */
public final class App {

  private App() {}

  /**
   * Executa a harness com os argumentos dados.
   *
   * @param args argumentos da linha de comandos
   * @param out saída normal
   * @param err saída de erros
   * @return código de saída
   */
  static int run(String[] args, PrintStream out, PrintStream err) {
      Cli cli = new Cli(List.of(
        new NewCommand(new ProjectGenerator(), Path.of("")),
        new DoctorCommand(Checks.defaults(new ProcessCommandRunner()))));
      return cli.run(List.of(args), out, err);
  }

  /**
   * Corre a harness.
   *
   * @param args argumentos da linha de comandos
   */
  public static void main(String[] args) {
    int code = run(args, System.out, System.err);
    if (code != ExitCode.OK) {
      System.exit(code);
    }
  }
}