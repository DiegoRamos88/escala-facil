package br.com.escalafacil.plantao;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class PlantaoTest {
    private final Instant inicio = Instant.parse("2026-12-10T11:00:00Z");
    private final Instant fim = inicio.plusSeconds(43200);
    private Plantao novo() { return new Plantao(1, inicio, fim); }
    @Test void confirmaAtribuido() {
        var p = novo(); p.confirmar(1);
        assertEquals(Plantao.Situacao.CONFIRMADO, p.estado().situacao());
    }
    @Test void rejeitaOutroCuidador() {
        assertThrows(SecurityException.class, () -> novo().confirmar(2));
    }
    @Test void recusaExigeMotivo() {
        var p = novo();
        assertThrows(IllegalArgumentException.class, () -> p.recusar(1, " "));
        p.recusar(1, "Indisponibilidade");
        assertEquals(Plantao.Situacao.RECUSADO, p.estado().situacao());
        assertEquals("Indisponibilidade", p.estado().motivo());
    }
    @Test void alteracaoExigeNovaConfirmacao() {
        var p = novo(); p.confirmar(1); var anterior = p.estado();
        p.alterar(2, inicio, fim);
        assertEquals(Plantao.Situacao.PENDENTE, p.estado().situacao());
        assertEquals(Plantao.Situacao.CONFIRMADO, anterior.situacao());
        assertThrows(SecurityException.class, () -> p.confirmar(1));
    }
    @Test void detectaSobreposicaoMasAceitaAdjacencia() {
        var p = novo();
        assertTrue(p.sobrepoe(new Plantao(1, inicio.plusSeconds(1), fim.plusSeconds(1))));
        assertFalse(p.sobrepoe(new Plantao(1, fim, fim.plusSeconds(3600))));
        assertFalse(p.sobrepoe(new Plantao(2, inicio, fim)));
    }
}
