package br.com.escalafacil.plantao;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

/** Serviço de domínio; o adaptador deve consultar e persistir no mesmo contexto transacional. */
public class ServicoPlantao {
    public enum Perfil { CUIDADOR, CUIDADOR_RESPONSAVEL, CONTRATANTE }
    public record Autor(long id, long organizacao, Perfil perfil) {}
    public record Evento(long organizacao, long plantao, long autor, Instant instante,
                         String tipo, Plantao.Estado anterior, Plantao.Estado novo) {}
    public interface Persistencia {
        Plantao buscarParaAtualizacao(long organizacao, long plantao);
        void salvar(long organizacao, long id, Plantao.Estado estado);
        void registrar(Evento evento);
    }
    private final Persistencia persistencia;
    private final Clock relogio;
    public ServicoPlantao(Persistencia persistencia, Clock relogio) {
        this.persistencia = Objects.requireNonNull(persistencia);
        this.relogio = Objects.requireNonNull(relogio);
    }
    @Transactional
    public void responder(Autor autor, long id, boolean confirmar, String motivo) {
        if (autor.perfil() != Perfil.CUIDADOR && autor.perfil() != Perfil.CUIDADOR_RESPONSAVEL)
            throw new SecurityException("Perfil sem permissão de resposta.");
        var plantao = Objects.requireNonNull(persistencia.buscarParaAtualizacao(autor.organizacao(), id));
        var anterior = plantao.estado();
        if (confirmar) plantao.confirmar(autor.id()); else plantao.recusar(autor.id(), motivo);
        persistencia.salvar(autor.organizacao(), id, plantao.estado());
        persistencia.registrar(new Evento(autor.organizacao(), id, autor.id(), relogio.instant(),
                confirmar ? "CONFIRMACAO" : "RECUSA", anterior, plantao.estado()));
    }
}
