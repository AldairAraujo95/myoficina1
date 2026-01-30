package com.example.myoficina.Service;

import com.example.myoficina.Model.*;
import com.example.myoficina.Model.enums.StatusOrdemServico;
import com.example.myoficina.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrdemServicoService {
    private final OrdemServicoRepository ordemServicoRepository;
    private final ItemOrdemServicoRepository itemOrdemServicoRepository;
    private final PecaService pecaService;
    private final ClienteRepository clienteRepository;
    private final CarroRepository carroRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ServicoRepository servicoRepository;

    @Autowired
    public OrdemServicoService(OrdemServicoRepository ordemServicoRepository,
                              ItemOrdemServicoRepository itemOrdemServicoRepository,
                              PecaService pecaService,
                              ClienteRepository clienteRepository,
                              CarroRepository carroRepository,
                              FuncionarioRepository funcionarioRepository,
                              ServicoRepository servicoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.itemOrdemServicoRepository = itemOrdemServicoRepository;
        this.pecaService = pecaService;
        this.clienteRepository = clienteRepository;
        this.carroRepository = carroRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.servicoRepository = servicoRepository;
    }

    public List<OrdemServico> listarTodos() {
        return ordemServicoRepository.findAll();
    }

    public Optional<OrdemServico> buscarPorId(Long id) {
        return ordemServicoRepository.findById(id);
    }

    @Transactional
    public OrdemServico criarOS(Long clienteId, Long carroId, Long funcionarioId, BigDecimal valorDesconto) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        Carro carro = carroRepository.findById(carroId)
                .orElseThrow(() -> new RuntimeException("Carro não encontrado"));
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));
        OrdemServico os = new OrdemServico();
        os.setCliente(cliente);
        os.setCarro(carro);
        os.setFuncionario(funcionario);
        os.setStatus(StatusOrdemServico.ABERTA);
        os.setValorDesconto(valorDesconto != null ? valorDesconto : BigDecimal.ZERO);
        os.setValorTotal(BigDecimal.ZERO);
        os.setItens(new java.util.ArrayList<>());
        os.setDataAbertura(java.time.LocalDateTime.now());
        return ordemServicoRepository.save(os);
    }

    @Transactional
    public OrdemServico adicionarItem(Long osId, Long pecaId, Long servicoId, Integer quantidade, BigDecimal valorUnitario) {
        OrdemServico os = ordemServicoRepository.findById(osId)
                .orElseThrow(() -> new RuntimeException("Ordem de Serviço não encontrada"));
        ItemOrdemServico item = new ItemOrdemServico();
        item.setOrdemServico(os);
        item.setQuantidade(quantidade);
        item.setValorUnitario(valorUnitario);
        item.setSubtotal(valorUnitario.multiply(BigDecimal.valueOf(quantidade)));
        if (pecaId != null) {
            Peca peca = pecaService.buscarPorId(pecaId)
                    .orElseThrow(() -> new RuntimeException("Peça não encontrada"));
            item.setPeca(peca);
        }
        if (servicoId != null) {
            Servico servico = servicoRepository.findById(servicoId)
                    .orElseThrow(() -> new RuntimeException("Serviço não encontrado"));
            item.setServico(servico);
        }
        itemOrdemServicoRepository.save(item);
        os.getItens().add(item);
        recalcularTotal(os);
        return ordemServicoRepository.save(os);
    }

    @Transactional
    public OrdemServico finalizarOS(Long osId) {
        OrdemServico os = ordemServicoRepository.findById(osId)
                .orElseThrow(() -> new RuntimeException("Ordem de Serviço não encontrada"));
        if (os.getStatus() != StatusOrdemServico.ABERTA) {
            throw new RuntimeException("Apenas OS com status ABERTA podem ser finalizadas.");
        }
        // Baixar estoque das peças usadas
        for (ItemOrdemServico item : os.getItens()) {
            if (item.getPeca() != null) {
                pecaService.baixarEstoque(item.getPeca().getId(), item.getQuantidade());
            }
        }
        os.setStatus(StatusOrdemServico.FINALIZADA);
        return ordemServicoRepository.save(os);
    }

    private void recalcularTotal(OrdemServico os) {
        BigDecimal subtotal = os.getItens().stream()
                .map(ItemOrdemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal desconto = os.getValorDesconto() != null ? os.getValorDesconto() : BigDecimal.ZERO;
        os.setValorTotal(subtotal.subtract(desconto));
    }
}
