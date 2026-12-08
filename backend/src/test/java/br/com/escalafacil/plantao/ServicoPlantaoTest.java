package br.com.escalafacil.plantao;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServicoPlantaoTest {
    private final Instant instante = Instant.parse("2026-12-07T12:00:00Z");
    private final ServicoPlantao.Persistencia persistencia = mock(ServicoPlantao.Persistencia.class);
    private final ServicoPlantao servico = new ServicoPlantao(persistencia, Clock.fixed(instante, ZoneOffset.UTC));

    @Test void contratanteNaoPodeResponder() {
        var autor = new ServicoPlantao.Autor(1, 10, ServicoPlantao.Perfil.CONTRATANTE);
        assertThrows(SecurityException.class, () -> servico.responder(autor, 20, true, null));
        verifyNoInteractions(persistencia);
    }

    @Test void confirmacaoRegistraEstadosAnteriorENovo() {
        var plantao = new Plantao(1, instante, instante.plusSeconds(43200));
        var anterior = plantao.estado();
        when(persistencia.buscarParaAtualizacao(10, 20)).thenReturn(plantao);
        servico.responder(new ServicoPlantao.Autor(1, 10, ServicoPlantao.Perfil.CUIDADOR), 20, true, null);
        verify(persistencia).salvar(10, 20, plantao.estado());
        verify(persistencia).registrar(new ServicoPlantao.Evento(10, 20, 1, instante,
                "CONFIRMACAO", anterior, plantao.estado()));
        assertEquals(Plantao.Situacao.CONFIRMADO, plantao.estado().situacao());
    }
}
