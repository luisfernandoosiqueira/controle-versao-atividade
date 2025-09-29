package app.dto;

import java.time.LocalDateTime;

public record VeiculoResponseDTO(
        Long id,
        String placa,
        String modelo,
        LocalDateTime dataEntrada,
        LocalDateTime dataSaida
) { }
