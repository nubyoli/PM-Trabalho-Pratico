package br.pucminas.hospital.exception;

public class ProfissionalIncompativelException extends IllegalStateException {
    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }
}
