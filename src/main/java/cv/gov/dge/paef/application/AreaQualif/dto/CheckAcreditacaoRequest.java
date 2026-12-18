package cv.gov.dge.paef.application.AreaQualif.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record CheckAcreditacaoRequest(
        @JsonProperty("codigoQualif")
        @NotBlank(message = "O código da qualificação é obrigatório")
        String codigoQualif
) {}
