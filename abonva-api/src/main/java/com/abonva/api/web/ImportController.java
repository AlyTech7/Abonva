package com.abonva.api.web;

import com.abonva.api.dto.SubscriptionDtos.SubscriptionResponse;
import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.BankImportService;
import com.abonva.api.service.BankImportService.DetectedRecurring;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/import")
public class ImportController {

	private final BankImportService bankImportService;

	public ImportController(BankImportService bankImportService) {
		this.bankImportService = bankImportService;
	}

	@PostMapping("/bank-csv/preview")
	public List<DetectedRecurring> preview(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@RequestBody Map<String, String> body) {
		return bankImportService.preview(body.getOrDefault("csv", ""));
	}

	@PostMapping("/bank-csv")
	public List<SubscriptionResponse> importCsv(
			@AuthenticationPrincipal AbonvaUserPrincipal principal,
			@RequestBody Map<String, String> body,
			@RequestParam(defaultValue = "false") boolean dryRun) {
		return bankImportService.importRecurring(principal.getId(), body.getOrDefault("csv", ""), dryRun);
	}
}
