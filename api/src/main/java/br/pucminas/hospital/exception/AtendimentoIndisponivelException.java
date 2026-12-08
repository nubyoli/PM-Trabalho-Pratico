package br.pucminas.hospital.exception;

public class AtendimentoIndisponivelException extends IllegalStateException {
    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
