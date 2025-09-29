package app.controller;

import app.entity.Veiculo;
import app.service.VeiculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/veiculos")
public class VeiculoController {

    @Autowired
    private VeiculoService veiculoService;

    
    @PostMapping("/entrada")
    public ResponseEntity<Veiculo> registrarEntrada(@RequestBody Veiculo veiculo) {
        Veiculo salvo = veiculoService.registrarEntrada(veiculo);
        return new ResponseEntity<>(salvo, HttpStatus.CREATED);
    }

    
    @PutMapping("/saida/{id}")
    public ResponseEntity<Veiculo> registrarSaida(@PathVariable Long id) {
        Veiculo atualizado = veiculoService.registrarSaida(id);
        return new ResponseEntity<>(atualizado, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<Veiculo>> listarTodos() {
        List<Veiculo> lista = veiculoService.findAll();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<Veiculo>> listarAtivos() {
        List<Veiculo> lista = veiculoService.findAtivos();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    @GetMapping("/{placa}")
    public ResponseEntity<List<Veiculo>> buscarPorPlaca(@PathVariable String placa) {
        List<Veiculo> lista = veiculoService.findByPlaca(placa);
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }
}
