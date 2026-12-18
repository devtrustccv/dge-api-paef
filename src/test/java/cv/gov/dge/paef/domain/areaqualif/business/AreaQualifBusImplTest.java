package cv.gov.dge.paef.domain.areaqualif.business;

import cv.gov.dge.paef.application.AreaQualif.dto.AreaQualifDTO;
import cv.gov.dge.paef.infrastructure.AreaQualifEntity;
import cv.gov.dge.paef.infrastructure.FormacaoEntity;
import cv.gov.dge.paef.infrastructure.repository.AreaQualifRepository;
import cv.gov.dge.paef.infrastructure.repository.FormacaoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AreaQualifBusImplTest {
    private final AreaQualifRepository repo = mock(AreaQualifRepository.class);
    private final FormacaoRepository formacoes = mock(FormacaoRepository.class);
    private final AreaQualifBusImpl bus = new AreaQualifBusImpl(repo, formacoes);

    private AreaQualifDTO dto(String versao, String tipo) {
        AreaQualifDTO dto = new AreaQualifDTO();
        dto.setCodigoQualif("COD-" + versao);
        dto.setVersao(versao);
        dto.setSelfId("self-1");
        dto.setTipoIntegraca(tipo);
        dto.setDenominacaoQualif("Qualificacao " + versao);
        return dto;
    }

    private AreaQualifDTO preparar() {
        AreaQualifDTO antiga = dto("V1", "REVOGADO");
        AreaQualifEntity entity = AreaQualifEntity.builder().id("antiga")
                .selfIdCnq("self-1").estado("A").build();
        when(repo.findBySiglaCodigoAndVersao("COD-V1", "V1")).thenReturn(Optional.of(entity));
        FormacaoEntity formacao = new FormacaoEntity();
        formacao.setIdAlvara("alvara");
        formacao.setDmEstado("A");
        when(formacoes.findByIdQualificacao("antiga")).thenReturn(List.of(formacao));
        when(repo.save(any())).thenAnswer(inv -> {
            AreaQualifEntity q = inv.getArgument(0);
            if (q.getId() == null) q.setId("nova");
            return q;
        });
        return antiga;
    }

    @Test
    void criaVersaoPublicadaEFormacaoAtiva() {
        var antiga = preparar();
        var result = bus.revokeAndReplace(antiga, List.of(antiga, dto("V2", "PUBLICADO")));
        assertEquals(1, result.acreditacoesAtivasCriadas());
        assertEquals(0, result.acreditacoesPendentesCriadas());
        ArgumentCaptor<FormacaoEntity> captor = ArgumentCaptor.forClass(FormacaoEntity.class);
        verify(formacoes, times(2)).save(captor.capture());
        var nova = captor.getAllValues().get(1);
        assertEquals("A", nova.getDmEstado());
        assertEquals("nova", nova.getIdQualificacao());
        assertEquals("alvara", nova.getIdAlvara());
    }

    @Test
    void reutilizaQualificacaoSemDuplicarFormacaoExistente() {
        var antiga = preparar();
        var nova = AreaQualifEntity.builder().id("existente").siglaCodigo("COD-V2")
                .versao("V2").selfIdCnq("self-1").estado("A").build();
        when(repo.findBySelfIdCnqAndVersao("self-1", "V2")).thenReturn(Optional.of(nova));
        when(formacoes.existsByIdAlvaraAndIdQualificacao("alvara", "existente")).thenReturn(true);
        var result = bus.revokeAndReplace(antiga, List.of(antiga));
        assertEquals(0, result.acreditacoesAtivasCriadas());
        verify(formacoes, times(1)).save(any());
        verify(repo, times(1)).save(any());
    }

    @Test
    void mantemSubstituicoesExplicitasPendentes() {
        var antiga = preparar();
        antiga.setNovasQualificacoes(List.of(dto("V2", "PUBLICADO")));
        var result = bus.revokeAndReplace(antiga, List.of(antiga));
        assertEquals(1, result.acreditacoesPendentesCriadas());
        assertEquals(0, result.acreditacoesAtivasCriadas());
        ArgumentCaptor<FormacaoEntity> captor = ArgumentCaptor.forClass(FormacaoEntity.class);
        verify(formacoes, times(2)).save(captor.capture());
        assertEquals("PENDENTE", captor.getAllValues().get(1).getDmEstado());
    }

    @Test
    void naoCriaSucessoraSemDadosPublicados() {
        var antiga = preparar();
        var result = bus.revokeAndReplace(antiga, List.of(antiga));
        assertEquals(0, result.acreditacoesAtivasCriadas());
        verify(repo, times(1)).save(any());
        verify(formacoes, times(1)).save(any());
    }

    @Test
    void ignoraProximaVersaoRevogada() {
        var antiga = preparar();
        var result = bus.revokeAndReplace(antiga, List.of(antiga, dto("V2", "REVOGADO")));
        assertEquals(0, result.acreditacoesAtivasCriadas());
        assertEquals(1, result.acreditacoesInativadas());
        verify(formacoes, times(1)).save(any());
        verify(repo, never()).findBySelfIdCnqAndVersao(any(), any());
    }
}
