package com.valo.api.web;

import com.valo.api.security.ValoUserPrincipal;
import com.valo.api.service.ExportService;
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
	public ResponseEntity<byte[]> csv(@AuthenticationPrincipal ValoUserPrincipal principal) {
		byte[] body = exportService.exportCsv(principal.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"valo-subscriptions.csv\"")
				.contentType(new MediaType("text", "csv"))
				.body(body);
	}

	@GetMapping("/report.txt")
	public ResponseEntity<byte[]> report(@AuthenticationPrincipal ValoUserPrincipal principal) {
		byte[] body = exportService.exportReport(principal.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"valo-report.txt\"")
				.contentType(MediaType.TEXT_PLAIN)
				.body(body);
	}
}
