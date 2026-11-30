package pt.ul.fc.doctor;

/** Uma verificação do ambiente, por exemplo "o Java é a versão 21 ou superior?". */
public interface Check {

  /**
   * Executa a verificação.
   *
   * @return resultado da verificação
   */
  CheckResult run();
}
