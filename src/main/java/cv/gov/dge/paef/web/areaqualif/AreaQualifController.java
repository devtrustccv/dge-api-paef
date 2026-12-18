package cv.gov.dge.paef.web.areaqualif;

import cv.gov.dge.paef.application.AreaQualif.service.AreaQualifService;
import cv.gov.dge.paef.domain.areaqualif.model.AreaQualif;
import cv.gov.dge.paef.domain.areaqualif.business.AreaQualifBus;
import cv.gov.dge.paef.application.AreaQualif.dto.AreaQualifDTO;
import cv.gov.dge.paef.application.AreaQualif.dto.CheckAcreditacaoRequest;
import cv.gov.dge.paef.application.AreaQualif.dto.CheckAcreditacaoResponse;
import cv.gov.dge.paef.interfaces.dto.ApiResponse;
import cv.gov.dge.paef.interfaces.dto.EnvelopeData;
import cv.gov.dge.paef.interfaces.dto.OptionDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/qualificacoes")
@RequiredArgsConstructor
public class AreaQualifController {

    private final AreaQualifService service;

    @GetMapping("/familias/{idFamilia}/qualificacoes")
    public ResponseEntity<EnvelopeData<List<OptionDTO>>> qualificacoesByFamilia(
            @PathVariable String idFamilia
    ) {
        return ResponseEntity.ok(new EnvelopeData<>(service.listQualificacoesByFamilia(idFamilia)));
    }

    @PostMapping("/save")
    public ResponseEntity<ApiResponse<?>> create(
            @Valid @RequestBody EnvelopeData<List<AreaQualifDTO>> datas
    ) {
        try {
            var result = service.processQualificacoes(datas.getData());
            return ResponseEntity.ok(
                    ApiResponse.ok("Qualificações processadas com sucesso", result)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.fail(
                            "Erro ao consumir o endpoint: " + e.getMessage(), datas));
        }
    }

    @PostMapping("/checkAcreditacao")
    public ResponseEntity<ApiResponse<CheckAcreditacaoResponse>> checkAcreditacao(
            @Valid @RequestBody CheckAcreditacaoRequest request
    ) {
        var resultado = service.checkAcreditacao(request.codigoQualif());
        return ResponseEntity.ok(ApiResponse.ok("Qualificação processada com sucesso", resultado));
    }
}
