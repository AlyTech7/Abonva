package com.abonva.api.web;

import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

	private final ExportService exportService;

	public ExportController(ExportService exportService) {
		this.exportService = exportService;
	}

	@GetMapping("/subscriptions.csv")
	public ResponseEntity<byte[]> csv(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		byte[] body = exportService.exportCsv(principal.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"abonva-subscriptions.csv\"")
				.contentType(new MediaType("text", "csv"))
				.body(body);
	}

	@GetMapping("/report.txt")
	public ResponseEntity<byte[]> report(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		byte[] body = exportService.exportReport(principal.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"abonva-report.txt\"")
				.contentType(MediaType.TEXT_PLAIN)
				.body(body);
	}
}
