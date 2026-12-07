package com.guild.core.repository.inmemory;

import com.guild.core.model.Contract;
import com.guild.core.repository.ContractRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryContractRepository implements ContractRepository {
    private final Map<Long, Contract> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Contract save(Contract contract) {
        if (contract.getId() == null) {
            contract.setId(idGenerator.getAndIncrement());
        }
        storage.put(contract.getId(), contract);
        return contract;
    }

    @Override
    public Optional<Contract> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Contract> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Contract> findByHeroId(Long heroId) {
        return storage.values().stream()
                .filter(c -> Objects.equals(c.getHeroId(), heroId))
                .collect(Collectors.toList());
    }
}
