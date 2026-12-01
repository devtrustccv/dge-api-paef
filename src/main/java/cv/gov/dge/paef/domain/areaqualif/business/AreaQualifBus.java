package cv.gov.dge.paef.domain.areaqualif.business;

import cv.gov.dge.paef.application.AreaQualif.dto.AreaQualifDTO;
import cv.gov.dge.paef.application.AreaQualif.dto.RevogacaoResult;
import cv.gov.dge.paef.application.AreaQualif.service.AreaQualifService;
import cv.gov.dge.paef.domain.areaqualif.model.AreaQualif;
import cv.gov.dge.paef.infrastructure.AreaQualifEntity;
import cv.gov.dge.paef.infrastructure.FormacaoEntity;
import cv.gov.dge.paef.infrastructure.mapper.AreaQualifMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public interface AreaQualifBus {
    AreaQualifEntity save(AreaQualifEntity entity);
    boolean existsById(String id);
    boolean existsBySiglaCodigo(String sigla);
    AreaQualifEntity findOrCreateFamily(String codigoFamilia, String denominacaoFamilia);
    AreaQualifEntity createFamily(String codigoFamilia, String denominacaoFamilia);
    boolean existsQualification(String codigoQualif, String versao);
    AreaQualifEntity revoke(AreaQualifDTO dto);
    boolean findExisting(String codigoQualif, String versao);
    AreaQualifEntity markAsRvcc(AreaQualifDTO dto);
    Optional<AreaQualifEntity> findBySiglaCodigoAndVersao(String siglaCodigo, String versao);
    RevogacaoResult revokeAndReplace(AreaQualifDTO dto);
    RevogacaoResult revokeAndReplace(AreaQualifDTO dto, List<AreaQualifDTO> lote);
    AreaQualifEntity findOrCreateQualification(AreaQualifDTO dto);
    AreaQualifEntity findById(String id);
}
