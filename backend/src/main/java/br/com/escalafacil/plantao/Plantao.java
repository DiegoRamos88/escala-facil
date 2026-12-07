package br.com.escalafacil.plantao;

import java.time.Instant;
import java.util.Objects;

public final class Plantao {
    public enum Situacao { PENDENTE, CONFIRMADO, RECUSADO }
    public record Estado(long cuidador, Instant inicio, Instant fim, Situacao situacao, String motivo) {}
    private Estado estado;
    public Plantao(long cuidador, Instant inicio, Instant fim) {
        validar(cuidador, inicio, fim);
        estado = new Estado(cuidador, inicio, fim, Situacao.PENDENTE, null);
    }
    public Estado estado() { return estado; }
    public void confirmar(long autor) {
        exigirPendente(autor);
        estado = new Estado(autor, estado.inicio(), estado.fim(), Situacao.CONFIRMADO, null);
    }
    public void recusar(long autor, String motivo) {
        exigirPendente(autor);
        if (motivo == null || motivo.isBlank() || motivo.length() > 500)
            throw new IllegalArgumentException("Informe um motivo de até 500 caracteres.");
        estado = new Estado(autor, estado.inicio(), estado.fim(), Situacao.RECUSADO, motivo.strip());
    }
    public void alterar(long cuidador, Instant inicio, Instant fim) {
        validar(cuidador, inicio, fim);
        if (cuidador != estado.cuidador() || !inicio.equals(estado.inicio()) || !fim.equals(estado.fim()))
            estado = new Estado(cuidador, inicio, fim, Situacao.PENDENTE, null);
    }
    public boolean sobrepoe(Plantao outro) {
        var e = outro.estado();
        return estado.cuidador() == e.cuidador() && estado.inicio().isBefore(e.fim())
            && e.inicio().isBefore(estado.fim());
    }
    private void exigirPendente(long autor) {
        if (autor != estado.cuidador()) throw new SecurityException("Plantão atribuído a outra pessoa.");
        if (estado.situacao() != Situacao.PENDENTE) throw new IllegalStateException("Plantão não está pendente.");
    }
    private static void validar(long cuidador, Instant inicio, Instant fim) {
        Objects.requireNonNull(inicio); Objects.requireNonNull(fim);
        if (cuidador <= 0 || !fim.isAfter(inicio)) throw new IllegalArgumentException("Dados de plantão inválidos.");
    }
}
