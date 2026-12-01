package cv.gov.dge.paef.application.AreaQualif.dto;

public record RevogacaoResult(
        boolean qualificacaoRevogada,
        int acreditacoesInativadas,
        int acreditacoesPendentesCriadas,
        int acreditacoesAtivasCriadas
) {
    public RevogacaoResult(boolean revogada, int inativadas, int pendentes) {
        this(revogada, inativadas, pendentes, 0);
    }
}
