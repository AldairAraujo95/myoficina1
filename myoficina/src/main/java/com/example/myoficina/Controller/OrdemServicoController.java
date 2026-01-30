package com.example.myoficina.Controller;

import com.example.myoficina.Model.OrdemServico;
import com.example.myoficina.Model.ItemOrdemServico;
import com.example.myoficina.Service.OrdemServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/os")
@CrossOrigin("*")
public class OrdemServicoController {
    private final OrdemServicoService ordemServicoService;

    @Autowired
    public OrdemServicoController(OrdemServicoService ordemServicoService) {
        this.ordemServicoService = ordemServicoService;
    }

    // POST /api/os - abrir nova OS
    @PostMapping
    public ResponseEntity<OrdemServico> criarOS(@RequestBody Map<String, Object> payload) {
        Long clienteId = Long.valueOf(payload.get("clienteId").toString());
        Long carroId = Long.valueOf(payload.get("carroId").toString());
        Long funcionarioId = Long.valueOf(payload.get("funcionarioId").toString());
        BigDecimal valorDesconto = payload.get("valorDesconto") != null ? new BigDecimal(payload.get("valorDesconto").toString()) : BigDecimal.ZERO;
        OrdemServico os = ordemServicoService.criarOS(clienteId, carroId, funcionarioId, valorDesconto);
        return ResponseEntity.status(201).body(os);
    }

    // POST /api/os/{id}/finalizar
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<OrdemServico> finalizarOS(@PathVariable Long id) {
        OrdemServico os = ordemServicoService.finalizarOS(id);
        return ResponseEntity.ok(os);
    }

    // POST /api/os/{id}/itens - adicionar item
    @PostMapping("/{id}/itens")
    public ResponseEntity<OrdemServico> adicionarItem(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Long pecaId = payload.get("pecaId") != null ? Long.valueOf(payload.get("pecaId").toString()) : null;
        Long servicoId = payload.get("servicoId") != null ? Long.valueOf(payload.get("servicoId").toString()) : null;
        Integer quantidade = Integer.valueOf(payload.get("quantidade").toString());
        BigDecimal valorUnitario = new BigDecimal(payload.get("valorUnitario").toString());
        OrdemServico os = ordemServicoService.adicionarItem(id, pecaId, servicoId, quantidade, valorUnitario);
        return ResponseEntity.ok(os);
    }
}
