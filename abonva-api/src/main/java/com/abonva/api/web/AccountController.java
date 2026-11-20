package com.abonva.api.web;

import com.abonva.api.security.AbonvaUserPrincipal;
import com.abonva.api.service.AccountService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@GetMapping("/export")
	public ResponseEntity<byte[]> export(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		byte[] body = accountService.exportAllJson(principal.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"abonva-account-export.json\"")
				.contentType(MediaType.APPLICATION_JSON)
				.body(body);
	}

	@DeleteMapping
	public ResponseEntity<Void> delete(@AuthenticationPrincipal AbonvaUserPrincipal principal) {
		accountService.deleteAccount(principal.getId());
		return ResponseEntity.noContent().build();
	}
}
