package cv.gov.dge.paef.application.pedido.service;

import cv.gov.dge.paef.infrastructure.repository.EntidadeRepository;
import cv.gov.dge.paef.infrastructure.repository.PedidoPendenteRepository;
import cv.gov.dge.paef.interfaces.dto.ApiResponse;
import cv.gov.dge.paef.interfaces.dto.Pedido.PedidoPendenteListItemDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PedidoPendenteService {
    private final EntidadeRepository entidades;
    private final PedidoPendenteRepository pedidos;

    public PedidoPendenteService(EntidadeRepository entidades, PedidoPendenteRepository pedidos) {
        this.entidades = entidades;
        this.pedidos = pedidos;
    }

    @Transactional
    public ApiResponse<Void> eliminar(Integer id, BigDecimal nifEntidade) {
        var entidade = entidades.findByNif(nifEntidade);
        if (entidade.isEmpty()) {
            return ApiResponse.fail("Entidade não encontrada para o NIF informado", null);
        }
        if (pedidos.eliminarPendente(id, entidade.get().getId()) == 0) {
            return ApiResponse.fail("Pedido pendente não encontrado para a entidade informada", null);
        }
        return ApiResponse.ok("Pedido pendente eliminado com sucesso", null);
    }

    public ApiResponse<List<PedidoPendenteListItemDTO>> listar(BigDecimal nifEntidade) {
        var entidade = entidades.findByNif(nifEntidade);
        if (entidade.isEmpty()) {
            return ApiResponse.fail("Entidade não encontrada para o NIF informado", null);
        }
        var data = pedidos.findByIdEntidadeAndDmEstadoOrderByDataPedidoDescIdDesc(
                        entidade.get().getId(), "PENDENTE")
                .stream().map(PedidoPendenteListItemDTO::from).toList();
        return ApiResponse.ok("Lista carregada com sucesso", data);
    }
}
