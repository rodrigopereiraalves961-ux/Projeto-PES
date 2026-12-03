package pt.ul.fc.cli;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.doctor.Check;
import pt.ul.fc.doctor.CheckResult;
import pt.ul.fc.doctor.CheckStatus;

/** Comando {@code doctor}: verifica se o ambiente tem tudo o que a harness precisa. */
public final class DoctorCommand implements Contract {

  private static final String USAGE = "Utilização: harness doctor [--json]";

  private final List<Check> checks;

  /**
   * Cria o comando.
   *
   * @param checks verificações a fazer, pela ordem em que são mostradas
   */
  public DoctorCommand(List<Check> checks) {
    this.checks = List.copyOf(checks);
  }

  @Override
  public String name() {
    return "doctor";
  }

  @Override
  public String description() {
    return "Verifica o ambiente (Java, Maven, Git, Docker); --json para agentes";
  }

  @Override
  public int run(List<String> args, PrintStream out, PrintStream err) {
    boolean json = false;
    for (String arg : args) {
      if ("--json".equals(arg)) {
        json = true;
      } else {
        err.println("Argumento inesperado: " + arg);
        err.println(USAGE);
        return ExitCode.USAGE;
      }
    }

    List<CheckResult> results = new ArrayList<>();
    for (Check check : checks) {
      results.add(check.run());
    }
    boolean ok = results.stream().noneMatch(r -> r.status() == CheckStatus.FAIL);

    if (json) {
      out.println(toJson(ok, results));
    } else {
      printText(results, out);
    }
    return ok ? ExitCode.OK : ExitCode.FAILURE;
  }

  private static void printText(List<CheckResult> results, PrintStream out) {
    out.println("Diagnóstico do ambiente:");
    int failures = 0;
    int warnings = 0;
    for (CheckResult r : results) {
      out.printf("  %-7s %-7s %s%n", label(r.status()), r.name(), r.message());
      if (!r.hint().isEmpty()) {
        out.printf("  %-7s %-7s -> %s%n", "", "", r.hint());
      }
      if (r.status() == CheckStatus.FAIL) {
        failures++;
      } else if (r.status() == CheckStatus.WARN) {
        warnings++;
      }
    }
    out.println();
    out.printf("Resultado: %d falha(s), %d aviso(s)%n", failures, warnings);
  }

  private static String label(CheckStatus status) {
    return switch (status) {
      case OK -> "[OK]";
      case WARN -> "[AVISO]";
      case FAIL -> "[FALHA]";
    };
  }

  /** Escreve o resultado em JSON, sem bibliotecas externas. */
  static String toJson(boolean ok, List<CheckResult> results) {
    StringBuilder json = new StringBuilder();
    json.append("{\"ok\":").append(ok).append(",\"checks\":[");
    for (int i = 0; i < results.size(); i++) {
      CheckResult r = results.get(i);
      if (i > 0) {
        json.append(',');
      }
      json.append("{\"name\":").append(quote(r.name()))
          .append(",\"status\":").append(quote(r.status().name()))
          .append(",\"message\":").append(quote(r.message()))
          .append(",\"hint\":").append(quote(r.hint()))
          .append('}');
    }
    return json.append("]}").toString();
  }

  /** Põe um texto entre aspas, escapando os caracteres especiais do JSON. */
  static String quote(String text) {
    StringBuilder quoted = new StringBuilder("\"");
    for (char c : text.toCharArray()) {
      switch (c) {
        case '"' -> quoted.append("\\\"");
        case '\\' -> quoted.append("\\\\");
        case '\n' -> quoted.append("\\n");
        case '\r' -> quoted.append("\\r");
        case '\t' -> quoted.append("\\t");
        default -> {
          if (c < 0x20) {
            quoted.append(String.format("\\u%04x", (int) c));
          } else {
            quoted.append(c);
          }
        }
      }
    }
    return quoted.append('"').toString();
  }
}
