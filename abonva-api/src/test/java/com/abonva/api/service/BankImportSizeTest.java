package com.abonva.api.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
class BankImportSizeTest {

	@Autowired BankImportService bankImportService;

	@Test
	void rejectsOversizedCsv() {
		String huge = "x".repeat(250_000);
		assertThrows(ResponseStatusException.class, () -> bankImportService.preview(huge));
	}
}
