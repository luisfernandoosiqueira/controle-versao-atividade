package app.controller;

import app.entity.Veiculo;
import app.service.VeiculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/veiculos")
public class VeiculoController {

    @Autowired
    private VeiculoService veiculoService;

    @PostMapping("/entrada")
    public ResponseEntity<?> registrarEntrada(@RequestBody Veiculo veiculo) {
        try {
            Veiculo salvo = veiculoService.registrarEntrada(veiculo);
            return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @PutMapping("/saida/{id}")
    public ResponseEntity<?> registrarSaida(@PathVariable Long id) {
        try {
            Veiculo atualizado = veiculoService.registrarSaida(id);
            return ResponseEntity.ok(atualizado);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @GetMapping
    public List<Veiculo> listarTodos() {
        return veiculoService.findAll();
    }

    @GetMapping("/ativos")
    public List<Veiculo> listarAtivos() {
        return veiculoService.findAtivos();
    }

    @GetMapping("/{placa}")
    public ResponseEntity<?> buscarPorPlaca(@PathVariable String placa) {
        try {
            List<Veiculo> lista = veiculoService.findByPlaca(placa);
            return ResponseEntity.ok(lista);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
