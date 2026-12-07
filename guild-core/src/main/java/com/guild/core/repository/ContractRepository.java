package com.guild.core.repository;

import com.guild.core.model.Contract;
import java.util.List;
import java.util.Optional;

public interface ContractRepository {
    Contract save(Contract contract);
    Optional<Contract> findById(Long id);
    List<Contract> findAll();
    List<Contract> findByHeroId(Long heroId);
}
