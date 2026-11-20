package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BankImportServiceTest {

	@Autowired BankImportService bankImportService;

	@Test
	void detectsRecurringMerchantsFromCsv() {
		String csv = """
				Date,Description,Amount
				2026-01-01,SPOTIFY AB,-10.99
				2026-02-01,SPOTIFY AB,-10.99
				2026-03-01,SPOTIFY AB,-10.99
				2026-01-15,Cafe Central,-3.50
				""";
		List<BankImportService.DetectedRecurring> found = bankImportService.preview(csv);
		assertEquals(1, found.size());
		assertTrue(found.getFirst().merchant().toUpperCase().contains("SPOTIFY"));
		assertEquals(3, found.getFirst().occurrences());
	}
}
