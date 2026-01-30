package com.example.myoficina.Repository;

import com.example.myoficina.Model.ItemOrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface ItemOrdemServicoRepository extends JpaRepository<ItemOrdemServico, Long> {}
