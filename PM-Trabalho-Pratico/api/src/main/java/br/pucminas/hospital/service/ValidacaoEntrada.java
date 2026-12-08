package br.pucminas.hospital.service;
public final class ValidacaoEntrada {
 private static final jakarta.validation.ValidatorFactory FACTORY=jakarta.validation.Validation.buildDefaultValidatorFactory();
 private ValidacaoEntrada(){}
 public static void validar(Object objeto){var erros=FACTORY.getValidator().validate(objeto);if(!erros.isEmpty()) throw new IllegalArgumentException(erros.stream().map(jakarta.validation.ConstraintViolation::getMessage).sorted().collect(java.util.stream.Collectors.joining("; ")));}
}
