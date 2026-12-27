package mk.mdt.budgetapi;

import mk.mdt.budgetapi.repository.ContractRepository;
import mk.mdt.budgetapi.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class BudgetapiApplicationTests {

	@Autowired
	private ContractRepository contractRepository;

	@Autowired
	private InvoiceRepository invoiceRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void paginatedListQueriesExecute() {
		assertNotNull(contractRepository.findByContractNameContainingIgnoreCase("", PageRequest.of(0, 10)));
		assertNotNull(invoiceRepository.search("", PageRequest.of(0, 10)));
		assertNotNull(invoiceRepository.search("2026", PageRequest.of(0, 10)));
	}
}
