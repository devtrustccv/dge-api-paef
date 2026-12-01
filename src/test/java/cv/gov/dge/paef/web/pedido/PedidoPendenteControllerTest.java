package cv.gov.dge.paef.web.pedido;

import cv.gov.dge.paef.application.pedido.service.PedidoPendenteService;
import cv.gov.dge.paef.interfaces.dto.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PedidoPendenteControllerTest {
    @Test
    void deletesByIdAndNifAndReturnsEnvelope() throws Exception {
        var service = mock(PedidoPendenteService.class);
        var nif = new BigDecimal("123456789");
        when(service.eliminar(42, nif)).thenReturn(ApiResponse.ok("Pedido pendente eliminado com sucesso", null));
        var mvc = MockMvcBuilders.standaloneSetup(new PedidoPendenteController(service)).build();

        mvc.perform(delete("/pedidos-pendentes/42").param("nif_entidade", nif.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.success").value(true));
        mvc.perform(delete("/pedidos-pendentes/42")).andExpect(status().isBadRequest());
        mvc.perform(delete("/pedidos-pendentes/abc").param("nif_entidade", nif.toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/pedidos-pendentes/42").param("nif_entidade", "abc"))
                .andExpect(status().isBadRequest());
        verify(service).eliminar(42, nif);
        verifyNoMoreInteractions(service);
    }

    @Test
    void returnsFailureEnvelopeWhenRequestCannotBeDeleted() throws Exception {
        var service = mock(PedidoPendenteService.class);
        var nif = new BigDecimal("123456789");
        when(service.eliminar(42, nif)).thenReturn(ApiResponse.fail("Pedido pendente não encontrado para a entidade informada", null));
        var mvc = MockMvcBuilders.standaloneSetup(new PedidoPendenteController(service)).build();

        mvc.perform(delete("/pedidos-pendentes/42").param("nif_entidade", nif.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.success").value(false));
    }

    @Test
    void requiresNifAndReturnsPendingListEnvelope() throws Exception {
        var service = mock(PedidoPendenteService.class);
        var nif = new BigDecimal("123456789");
        when(service.listar(nif)).thenReturn(ApiResponse.ok("Lista carregada com sucesso", List.of()));
        var mvc = MockMvcBuilders.standaloneSetup(new PedidoPendenteController(service)).build();
        mvc.perform(get("/pedidos-pendentes").param("nif_entidade", nif.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.success").value(true))
                .andExpect(jsonPath("$.data.data").isEmpty());
        mvc.perform(get("/pedidos-pendentes")).andExpect(status().isBadRequest());
        mvc.perform(get("/pedidos-pendentes").param("nif_entidade", "abc"))
                .andExpect(status().isBadRequest());
        verify(service).listar(nif);
        verifyNoMoreInteractions(service);
    }
}
