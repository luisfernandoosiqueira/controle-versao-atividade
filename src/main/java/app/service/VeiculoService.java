package app.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.entity.Veiculo;
import app.repository.VeiculoRepository;

@Service
public class VeiculoService {

	private static final int CAPACIDADE_MAXIMA = 3;

	@Autowired
	private VeiculoRepository veiculoRepository;

	public List<Veiculo> findAll() {
		return veiculoRepository.findAll();
	}

	public Veiculo findById(Long id) {
		Optional<Veiculo> opt = veiculoRepository.findById(id);
		if (opt.isPresent()) {
			return opt.get();
		}
		throw new RuntimeException("Veículo não encontrado");
	}

	public List<Veiculo> findAtivos() {
		return veiculoRepository.findByAtivo(true);
	}

	public Veiculo findByPlaca(String placa) {
		placa = normalizarPlaca(placa);
		Optional<Veiculo> opt = veiculoRepository.findByPlaca(placa);
		if (opt.isPresent()) {
			return opt.get();
		}
		throw new RuntimeException("Placa não encontrada");
	}

	
	public Veiculo registrarEntrada(Veiculo veiculo) {
		String placa = normalizarPlaca(veiculo.getPlaca());
		if (placa == null || placa.isBlank()) {
			throw new RuntimeException("Placa é obrigatória");
		}

		// Impede entrada duplicada para mesma placa ativa
		Optional<Veiculo> existenteOpt = veiculoRepository.findByPlaca(placa);
		if (existenteOpt.isPresent()) {
			Veiculo existente = existenteOpt.get();
			if (existente.isAtivo()) {
				throw new RuntimeException("Veículo já está estacionado");
			}
		}

		// Verifica capacidade máxima (3 ativos)
		int ativos = veiculoRepository.findByAtivo(true).size();
		if (ativos >= CAPACIDADE_MAXIMA) {
			throw new RuntimeException("Capacidade máxima atingida (3 veículos ativos).");
		}

		Veiculo novo = new Veiculo();
		
		novo.setPlaca(placa);
		novo.setModelo(veiculo.getModelo());
		novo.setCor(veiculo.getCor());
		novo.setDataEntrada(LocalDateTime.now());
		novo.setDataSaida(null);
		novo.setValorPago(null);
		novo.setAtivo(true);

		return veiculoRepository.save(novo);
	}

	public Veiculo registrarSaida(Long id) {
		Veiculo v = findById(id);
		if (!v.isAtivo()) {
			throw new RuntimeException("Veículo já saiu");
		}

		LocalDateTime agora = LocalDateTime.now();
		double valor = calcularValor(v.getDataEntrada(), agora);

		v.setDataSaida(agora);
		v.setValorPago(valor);
		v.setAtivo(false);

		return veiculoRepository.save(v);
	}

	
	public void deleteById(Long id) {
		veiculoRepository.deleteById(id);
	}

	
    /*
	public Veiculo update(Veiculo veiculo) {
		
		Veiculo existente = findById(veiculo.getId());

		// Atualiza apenas dados de cadastro (não mexe em entrada/saída/valor/ativo
		if (veiculo.getPlaca() != null && !veiculo.getPlaca().isBlank()) {
			existente.setPlaca(normalizarPlaca(veiculo.getPlaca()));
		}
		existente.setModelo(veiculo.getModelo());
		existente.setCor(veiculo.getCor());

		return veiculoRepository.save(existente);
	}
	*/

	private static String normalizarPlaca(String placa) {
		if (placa == null)
			return null;
		return placa.trim().toUpperCase();
	}

	private static double calcularValor(LocalDateTime entrada, LocalDateTime saida) {
		long minutos = Math.max(0, Duration.between(entrada, saida).toMinutes());
		if (minutos <= 30) {
			return 5.00;
		}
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
