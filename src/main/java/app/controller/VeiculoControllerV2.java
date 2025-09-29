package app.controller;

import app.dto.VeiculoRequestDTO;
import app.dto.VeiculoResponseDTO;
import app.service.VeiculoService;
import app.service.VeiculoServiceV2;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v2/veiculos")
public class VeiculoControllerV2 {

    @Autowired
    private VeiculoServiceV2 veiculoService;

    @PostMapping("/entrada")
    public ResponseEntity<VeiculoResponseDTO> registrarEntrada(@RequestBody @Valid VeiculoRequestDTO dto) {
        VeiculoResponseDTO resp = veiculoService.registrarEntrada(dto);
        return new ResponseEntity<>(resp, HttpStatus.CREATED);
    }

    @PutMapping("/saida/{id}")
    public ResponseEntity<VeiculoResponseDTO> registrarSaida(@PathVariable Long id) {
        VeiculoResponseDTO resp = veiculoService.registrarSaida(id);
        return new ResponseEntity<>(resp, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<VeiculoResponseDTO>> listarTodos() {
        return new ResponseEntity<>(veiculoService.findAll(), HttpStatus.OK);
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<VeiculoResponseDTO>> listarAtivos() {
        return new ResponseEntity<>(veiculoService.findAtivos(), HttpStatus.OK);
    }

    @GetMapping("/{placa}")
    public ResponseEntity<List<VeiculoResponseDTO>> buscarPorPlaca(@PathVariable String placa) {
        return new ResponseEntity<>(veiculoService.findByPlaca(placa), HttpStatus.OK);
    }
}
