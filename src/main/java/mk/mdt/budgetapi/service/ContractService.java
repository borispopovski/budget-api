package mk.mdt.budgetapi.service;


import mk.mdt.budgetapi.dto.ContractRequest;
import mk.mdt.budgetapi.dto.ContractResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ContractService {
    Optional<ContractResponse> findById(Long id);

    List<ContractResponse> findAll();

    Page<ContractResponse> findPage(String search, Pageable pageable);

    ContractResponse create(ContractRequest contractRequest);

    Optional<ContractResponse> update(Long id, ContractRequest contractRequest);

    Optional<ContractResponse> deleteById(Long id);
}
