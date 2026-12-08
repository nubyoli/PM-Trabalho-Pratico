package br.pucminas.hospital.exception;

public class QuartoSemVagasException extends IllegalStateException {
    public QuartoSemVagasException(Integer numero) {
        super("O quarto " + numero + " atingiu a capacidade máxima.");
    }
}
