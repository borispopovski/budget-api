package mk.mdt.budgetapi.service.impl;

import mk.mdt.budgetapi.dto.InvoiceRequest;
import mk.mdt.budgetapi.dto.InvoiceResponse;
import mk.mdt.budgetapi.entity.Contract;
import mk.mdt.budgetapi.entity.Invoice;
import mk.mdt.budgetapi.mapper.InvoiceMapper;
import mk.mdt.budgetapi.repository.ContractRepository;
import mk.mdt.budgetapi.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InvoiceServiceImplTest {

    @Test
    void updateMovesInvoiceAndRecalculatesBothContractBalances() {
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        InvoiceMapper invoiceMapper = mock(InvoiceMapper.class);
        ContractRepository contractRepository = mock(ContractRepository.class);
        InvoiceServiceImpl service =
                new InvoiceServiceImpl(invoiceRepository, invoiceMapper, contractRepository);

        Contract original = contract(10L, "1000");
        Contract destination = contract(20L, "500");
        Invoice invoice = new Invoice(5L, new BigDecimal("50"), LocalDate.of(2026, 1, 1), original);
        InvoiceRequest request = new InvoiceRequest(
                new BigDecimal("150"),
                LocalDate.of(2026, 2, 1),
                destination.getId()
        );
        InvoiceResponse expected = new InvoiceResponse(
                5L, request.amount(), request.date(), destination.getId(), "Destination"
        );

        when(invoiceRepository.findById(5L)).thenReturn(Optional.of(invoice));
        when(contractRepository.findWithLockById(10L)).thenReturn(Optional.of(original));
        when(contractRepository.findWithLockById(20L)).thenReturn(Optional.of(destination));
        when(invoiceRepository.sumAmountByContractId(20L))
                .thenReturn(new BigDecimal("100"), new BigDecimal("250"));
        when(invoiceRepository.sumAmountByContractId(10L)).thenReturn(new BigDecimal("100"));
        when(invoiceRepository.save(invoice)).thenReturn(invoice);
        when(invoiceMapper.toInvoiceResponse(invoice)).thenReturn(expected);

        InvoiceResponse response = service.update(5L, request).orElseThrow();

        assertEquals(destination, invoice.getContract());
        assertEquals(new BigDecimal("900"), original.getRemainingAmount());
        assertEquals(new BigDecimal("250"), destination.getRemainingAmount());
        assertEquals(expected, response);
        verify(contractRepository).findWithLockById(10L);
        verify(contractRepository).findWithLockById(20L);
    }

    private Contract contract(Long id, String total) {
        Contract contract = new Contract();
        contract.setId(id);
        contract.setContractName(id == 10L ? "Original" : "Destination");
        contract.setTotalAmount(new BigDecimal(total));
        contract.setRemainingAmount(new BigDecimal(total));
        return contract;
    }
}
