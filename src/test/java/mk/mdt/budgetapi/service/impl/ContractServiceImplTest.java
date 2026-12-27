package mk.mdt.budgetapi.service.impl;

import mk.mdt.budgetapi.dto.ContractRequest;
import mk.mdt.budgetapi.dto.ContractResponse;
import mk.mdt.budgetapi.entity.Contract;
import mk.mdt.budgetapi.exception.ContractHasInvoicesException;
import mk.mdt.budgetapi.mapper.ContractMapper;
import mk.mdt.budgetapi.repository.ContractRepository;
import mk.mdt.budgetapi.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ContractServiceImplTest {

    @Test
    void updateKeepsInvoicedAmountAndRecalculatesRemainingBalance() {
        ContractRepository contractRepository = mock(ContractRepository.class);
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        ContractMapper contractMapper = mock(ContractMapper.class);
        ContractServiceImpl service =
                new ContractServiceImpl(contractRepository, invoiceRepository, contractMapper);

        Contract contract = new Contract();
        contract.setId(8L);
        contract.setTotalAmount(new BigDecimal("1000"));
        contract.setRemainingAmount(new BigDecimal("600"));
        ContractRequest request = new ContractRequest(
                "Updated contract",
                new BigDecimal("1500"),
                2,
                2026,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 12, 31)
        );
        ContractResponse expected = new ContractResponse(
                8L,
                "Updated contract",
                new BigDecimal("1500"),
                new BigDecimal("1100"),
                2,
                2026,
                request.startDate(),
                request.endDate()
        );

        when(contractRepository.findWithLockById(8L)).thenReturn(Optional.of(contract));
        when(invoiceRepository.sumAmountByContractId(8L)).thenReturn(new BigDecimal("400"));
        when(contractRepository.save(contract)).thenReturn(contract);
        when(contractMapper.toContractResponse(contract)).thenReturn(expected);

        ContractResponse response = service.update(8L, request).orElseThrow();

        assertEquals(new BigDecimal("1500"), contract.getTotalAmount());
        assertEquals(new BigDecimal("1100"), contract.getRemainingAmount());
        assertEquals(expected, response);
    }

    @Test
    void deleteRejectsContractsWithInvoices() {
        ContractRepository contractRepository = mock(ContractRepository.class);
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        ContractMapper contractMapper = mock(ContractMapper.class);
        ContractServiceImpl service =
                new ContractServiceImpl(contractRepository, invoiceRepository, contractMapper);
        Contract contract = new Contract();
        contract.setId(8L);

        when(contractRepository.findWithLockById(8L)).thenReturn(Optional.of(contract));
        when(invoiceRepository.existsByContractId(8L)).thenReturn(true);

        assertThrows(ContractHasInvoicesException.class, () -> service.deleteById(8L));
        verify(contractRepository, never()).delete(contract);
    }
}
