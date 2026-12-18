package cv.gov.dge.paef.application.AreaQualif.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CheckAcreditacaoResponse(
        @JsonProperty("possuiAcreditacao") boolean possuiAcreditacao,
        @JsonProperty("quantAcreditacao") long quantAcreditacao
) {}
