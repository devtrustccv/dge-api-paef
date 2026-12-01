package cv.gov.dge.paef.infrastructure.repository;

import cv.gov.dge.paef.infrastructure.TPedidoPendenteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PedidoPendenteRepository extends JpaRepository<TPedidoPendenteEntity, Integer> {
    List<TPedidoPendenteEntity> findByIdEntidadeAndDmEstadoOrderByDataPedidoDescIdDesc(
            String idEntidade, String dmEstado);

    @Modifying
    @Query("delete from TPedidoPendenteEntity p where p.id = :id and p.idEntidade = :idEntidade and p.dmEstado = 'PENDENTE'")
    int eliminarPendente(@Param("id") Integer id, @Param("idEntidade") String idEntidade);
}
