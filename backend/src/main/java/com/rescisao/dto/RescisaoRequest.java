package com.rescisao.dto;

import com.rescisao.model.TipoAviso;
import com.rescisao.model.TipoRescisao;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RescisaoRequest {

    @NotNull(message = "Tipo de rescisão é obrigatório")
    private TipoRescisao tipoRescisao;

    @NotNull(message = "Tipo de aviso é obrigatório")
    private TipoAviso tipoAviso;

    @NotNull(message = "Data de admissão é obrigatória")
    @Past(message = "Data de admissão deve ser no passado")
    private LocalDate dataAdmissao;

    @NotNull(message = "Data de demissão é obrigatória")
    private LocalDate dataDemissao;

    @NotNull(message = "Salário é obrigatório")
    @DecimalMin(value = "0.01", message = "Salário deve ser maior que zero")
    private Double salarioBruto;

    /** Dias de férias vencidas não usufruídas (0 a 30) */
    @Min(0) @Max(30)
    private int feriasvencidas = 0;

    /** Saldo positivo de banco de horas em horas */
    @Min(0)
    private double bancoHoras = 0;

    /** Horas extras ainda não pagas */
    @Min(0)
    private double horasExtras = 0;
}
