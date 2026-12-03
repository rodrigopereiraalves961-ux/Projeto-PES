package pt.ul.fc.doctor;

/** Resultado possível de uma verificação. */
public enum CheckStatus {

  /** Tudo certo. */
  OK,

  /** Falta algo opcional: algumas funcionalidades não vão funcionar. */
  WARN,

  /** Falta algo obrigatório: o ambiente não está pronto. */
  FAIL
}
