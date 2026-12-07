package web.taskflow.comentario.dto;

import java.time.LocalDateTime;

public record ComentarioSearchRequest(
    LocalDateTime dataHoraRegistroInicial,
    LocalDateTime dataHoraRegistroFinal,
    Long codigoFuncionario,
    String nomeFuncionario
) {
    public boolean isEmpty() {
        return dataHoraRegistroInicial == null
            && dataHoraRegistroFinal == null
            && codigoFuncionario == null
            && (nomeFuncionario == null || nomeFuncionario.isBlank());
    }

    /** Indica se a data/hora inicial do filtro é posterior à data/hora final. */
    public boolean possuiPeriodoInvalido() {
        return dataHoraRegistroInicial != null
            && dataHoraRegistroFinal != null
            && dataHoraRegistroInicial.isAfter(dataHoraRegistroFinal);
    }
}