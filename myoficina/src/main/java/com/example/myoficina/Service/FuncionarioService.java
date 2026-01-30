package com.example.myoficina.Service;

import com.example.myoficina.Model.Funcionario;
import com.example.myoficina.Model.OrdemServico;
import com.example.myoficina.Repository.FuncionarioRepository;
import com.example.myoficina.Repository.OrdemServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class FuncionarioService {
    private final FuncionarioRepository funcionarioRepository;
    private final OrdemServicoRepository ordemServicoRepository;

    @Autowired
    public FuncionarioService(FuncionarioRepository funcionarioRepository, OrdemServicoRepository ordemServicoRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.ordemServicoRepository = ordemServicoRepository;
    }

    public List<Funcionario> listarTodos() {
        return funcionarioRepository.findAll();
    }

    public Optional<Funcionario> buscarPorId(Long id) {
        return funcionarioRepository.findById(id);
    }

    public Funcionario salvar(Funcionario funcionario) {
        return funcionarioRepository.save(funcionario);
    }

    public void deletar(Long id) {
        funcionarioRepository.deleteById(id);
    }

    // Cálculo de comissão baseado nas OS finalizadas
    public BigDecimal calcularComissao(Long funcionarioId) {
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));
        List<OrdemServico> osFinalizadas = ordemServicoRepository.findAll().stream()
                .filter(os -> os.getFuncionario().getId().equals(funcionarioId) && os.getStatus().name().equals("FINALIZADA"))
                .toList();
        BigDecimal totalServicos = osFinalizadas.stream()
                .map(OrdemServico::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalServicos.multiply(funcionario.getComissao().divide(BigDecimal.valueOf(100)));
    }
}
