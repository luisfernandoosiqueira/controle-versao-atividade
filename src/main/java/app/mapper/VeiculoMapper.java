package app.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import app.entity.Veiculo; 
import app.dto.VeiculoRequestDTO;
import app.dto.VeiculoResponseDTO;

@Component
public class VeiculoMapper {

    public Veiculo toEntity(VeiculoRequestDTO dto) {
        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(dto.placa());
        veiculo.setModelo(dto.modelo());
        veiculo.setCor(dto.cor());
        veiculo.setDataEntrada(LocalDateTime.now());
        return veiculo;
    }

    public VeiculoResponseDTO toResponseDTO(Veiculo veiculo) {
        return new VeiculoResponseDTO(
                veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getDataEntrada(),
                veiculo.getDataSaida()
        );
    }
}
