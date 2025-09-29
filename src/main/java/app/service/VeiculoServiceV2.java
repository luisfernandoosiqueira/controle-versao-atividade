package app.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dto.VeiculoRequestDTO;
import app.dto.VeiculoResponseDTO;
import app.entity.Veiculo;
import app.exceptions.NegocioException;
import app.exceptions.RecursoNaoEncontradoException;
import app.mapper.VeiculoMapper;
import app.repository.VeiculoRepository;

@Service
public class VeiculoServiceV2 {

    private static final int CAPACIDADE_MAXIMA = 3;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private VeiculoMapper mapper;

    // ====== service recebe/retorna DTO ======

    public VeiculoResponseDTO registrarEntrada(VeiculoRequestDTO dto) {
        Veiculo entrada = this.mapper.toEntity(dto);

        String placa = normalizarPlaca(entrada.getPlaca());
        validarEntrada(placa);

        Veiculo novo = new Veiculo();
        novo.setPlaca(placa);
        novo.setModelo(entrada.getModelo());
        novo.setCor(entrada.getCor());
        novo.setDataEntrada(LocalDateTime.now());
        novo.setDataSaida(null);
        novo.setValorPago(null);
        novo.setAtivo(true);

        Veiculo salvo = veiculoRepository.save(novo);
        return this.mapper.toResponseDTO(salvo);
    }

    public VeiculoResponseDTO registrarSaida(Long id) {
        Veiculo v = veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado"));

        if (!v.isAtivo()) {
            throw new NegocioException("Veículo já saiu");
        }

        LocalDateTime agora = LocalDateTime.now();
        double valor = calcularValor(v.getDataEntrada(), agora);

        v.setDataSaida(agora);
        v.setValorPago(valor);
        v.setAtivo(false);

        Veiculo atualizado = veiculoRepository.save(v);
        return this.mapper.toResponseDTO(atualizado);
    }

    public List<VeiculoResponseDTO> findAll() {
        return veiculoRepository.findAll()
                .stream()
                .map(v -> this.mapper.toResponseDTO(v))
                .toList();
    }

    public List<VeiculoResponseDTO> findAtivos() {
        return veiculoRepository.findByAtivo(true)
                .stream()
                .map(v -> this.mapper.toResponseDTO(v))
                .toList();
    }

    public List<VeiculoResponseDTO> findByPlaca(String placa) {
        String p = normalizarPlaca(placa);
        List<Veiculo> lista = veiculoRepository.findByPlaca(p);
        if (lista == null || lista.isEmpty()) {
            throw new RecursoNaoEncontradoException("Placa não encontrada");
        }
        return lista.stream()
                .map(v -> this.mapper.toResponseDTO(v))
                .toList();
    }

    // ===== utilitários e validações =====

    private void validarEntrada(String placa) {
        if (placa == null || placa.isBlank()) {
            throw new NegocioException("Placa é obrigatória");
        }
        List<Veiculo> encontrados = veiculoRepository.findByPlaca(placa);
        if (encontrados != null) {
            for (Veiculo v : encontrados) {
                if (v != null && v.isAtivo()) {
                    throw new NegocioException("Veículo já está estacionado");
                }
            }
        }
        int ativos = veiculoRepository.findByAtivo(true).size();
        if (ativos >= CAPACIDADE_MAXIMA) {
            throw new NegocioException("Capacidade máxima atingida (3 veículos ativos).");
        }
    }

    private static String normalizarPlaca(String placa) {
        if (placa == null) return null;
        return placa.trim().toUpperCase();
    }

    private static double calcularValor(LocalDateTime entrada, LocalDateTime saida) {
        long minutos = Math.max(0, Duration.between(entrada, saida).toMinutes());
        if (minutos <= 30) return 5.00;
        long extras = minutos - 30;
        return 5.00 + (0.25 * extras);
    }

    public int getCapacidadeAtual() {
        return veiculoRepository.findByAtivo(true).size();
    }

    public int getCapacidadeMaxima() {
        return CAPACIDADE_MAXIMA;
    }
}
