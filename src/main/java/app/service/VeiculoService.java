package app.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.entity.Veiculo;
import app.exceptions.RecursoNaoEncontradoException;
import app.exceptions.NegocioException;
import app.repository.VeiculoRepository;

@Service
public class VeiculoService {

	private static final int CAPACIDADE_MAXIMA = 3;

	@Autowired
	private VeiculoRepository veiculoRepository;

	@Autowired
	private List<NotificacaoService> notificacao;

	public List<Veiculo> findAll() {
		return veiculoRepository.findAll();
	}

	public Veiculo findById(Long id) {
		Optional<Veiculo> opt = veiculoRepository.findById(id);
		if (opt.isPresent()) {
			return opt.get();
		}
		throw new RecursoNaoEncontradoException("Veículo não encontrado");
	}

	public List<Veiculo> findAtivos() {
		return veiculoRepository.findByAtivo(true);
	}

	public List<Veiculo> findByPlaca(String placa) {
		placa = normalizarPlaca(placa);
		List<Veiculo> lista = veiculoRepository.findByPlaca(placa);
		if (lista == null || lista.isEmpty()) {
			throw new RecursoNaoEncontradoException("Placa não encontrada");
		}
		return lista;
	}

	public Veiculo registrarEntrada(Veiculo veiculo) {
		String placa = normalizarPlaca(veiculo.getPlaca());

		
		validar(placa);

		// Persistência
		Veiculo novo = new Veiculo();
		novo.setPlaca(placa);
		novo.setModelo(veiculo.getModelo());
		novo.setCor(veiculo.getCor());
		novo.setDataEntrada(LocalDateTime.now());
		novo.setDataSaida(null);
		novo.setValorPago(null);
		novo.setAtivo(true);

		Veiculo salvo = veiculoRepository.save(novo);

		// Notificação
		if (notificacao != null) {
			for (NotificacaoService n : notificacao) {
				try {
					String msg = "Veiculo placa " + salvo.getPlaca() + " estacionado com sucesso "
							+ salvo.getDataEntrada();
					n.mensagem(msg);
				} catch (Exception e) {
					System.out.println("Falha ao enviar a mensagem: " + e);
				}
			}
		}

		return salvo;
	}

	public Veiculo registrarSaida(Long id) {
		Veiculo v = findById(id);
		if (!v.isAtivo()) {
			throw new NegocioException("Veículo já saiu");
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

	// MÉTODO DE VALIDAÇÃO
	private void validar(String placa) {
		// Placa obrigatória
		if (placa == null || placa.isBlank()) {
			throw new NegocioException("Placa é obrigatória");
		}

		// Impede entrada duplicada para a mesma placa ativa
		List<Veiculo> encontrados = veiculoRepository.findByPlaca(placa);
		if (encontrados != null) {
			for (Veiculo v : encontrados) {
				if (v != null && v.isAtivo()) {
					throw new NegocioException("Veículo já está estacionado");
				}
			}
		}

		// Verifica capacidade máxima (3 ativos)
		int ativos = veiculoRepository.findByAtivo(true).size();
		if (ativos >= CAPACIDADE_MAXIMA) {
			throw new NegocioException("Capacidade máxima atingida (3 veículos ativos).");
		}
	}
	
	
	/*
	 * public Veiculo update(Veiculo veiculo) { Veiculo existente =
	 * findById(veiculo.getId());
	 * 
	 * if (veiculo.getPlaca() != null && !veiculo.getPlaca().isBlank()) {
	 * existente.setPlaca(normalizarPlaca(veiculo.getPlaca())); }
	 * existente.setModelo(veiculo.getModelo()); existente.setCor(veiculo.getCor());
	 * 
	 * return veiculoRepository.save(existente); }
	 */
	
	
	}
