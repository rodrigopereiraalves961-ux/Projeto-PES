package pt.ul.fc.doctor;

/** Verifica se o Java que está a correr a harness é da versão mínima exigida. */
public final class JavaVersionCheck implements Check {

  /** Versão mínima do Java, igual a {@code maven.compiler.release} no pom. */
  static final int MINIMUM = 21;

  private final int feature;

  /** Verifica o Java que está a correr. */
  public JavaVersionCheck() {
    this(Runtime.version().feature());
  }

  /**
   * Verifica uma versão dada (útil para testes).
   *
   * @param feature versão principal do Java, por exemplo 21
   */
  JavaVersionCheck(int feature) {
    this.feature = feature;
  }

  @Override
  public CheckResult run() {
    if (feature >= MINIMUM) {
      return new CheckResult("java", CheckStatus.OK, "Java " + feature, "");
    }
    return new CheckResult("java", CheckStatus.FAIL,
        "Java " + feature + " (é preciso " + MINIMUM + " ou superior)",
        "Instale o JDK " + MINIMUM + ", por exemplo Eclipse Temurin: https://adoptium.net");
  }
}
