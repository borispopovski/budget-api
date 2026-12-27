package mk.mdt.budgetapi.service;


import mk.mdt.budgetapi.dto.InvoiceRequest;
import mk.mdt.budgetapi.dto.InvoiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface InvoiceService {
    Optional<InvoiceResponse> findById(Long id);

    List<InvoiceResponse> findAll();

    Page<InvoiceResponse> findPage(String search, Pageable pageable);

    InvoiceResponse create(InvoiceRequest invoiceRequest);

    Optional<InvoiceResponse> update(Long id, InvoiceRequest invoiceRequest);

    Optional<InvoiceResponse> deleteById(Long id);

}
