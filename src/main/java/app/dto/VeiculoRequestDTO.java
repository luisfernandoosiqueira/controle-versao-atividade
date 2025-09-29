package app.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record VeiculoRequestDTO(

        @NotBlank(message = "A placa é obrigatória")
        @Size(min = 7, max = 7, message = "A placa deve conter exatamente 7 caracteres")
        String placa,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(min = 2, max = 50, message = "O modelo deve ter entre 2 e 50 caracteres")
        String modelo,

        @NotBlank(message = "A cor é obrigatória")
        String cor,

        @NotNull(message = "O ano do veículo é obrigatório")
        @Min(value = 1980, message = "Ano não pode ser menor que 1980")
        @Max(value = 2025, message = "Ano não pode ser maior que 2025")
        Integer ano,

        @DecimalMin(value = "0.0", inclusive = false, message = "O valor não pode ser zero ou negativo")
        @Digits(integer = 6, fraction = 2, message = "O valor deve ter no máximo 6 dígitos e 2 casas decimais")
        BigDecimal valorEstimado
        
) { }
