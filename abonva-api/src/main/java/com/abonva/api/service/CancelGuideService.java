package com.abonva.api.service;

import com.abonva.api.dto.ChargeDtos.CancelGuide;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CancelGuideService {

	private final CatalogResourceLoader loader;
	private List<CancelGuide> guides = List.of();

	public CancelGuideService(CatalogResourceLoader loader) {
		this.loader = loader;
	}

	@PostConstruct
	void load() {
		this.guides = List.copyOf(loader.loadList("catalog/cancel-guides.json", new TypeReference<>() {}));
	}

	public List<CancelGuide> all() {
		return guides;
	}

	public Optional<CancelGuide> findForSubscriptionName(String name) {
		if (name == null || name.isBlank()) {
			return Optional.empty();
		}
		String lower = name.toLowerCase(Locale.ROOT);
		return guides.stream()
				.filter(g -> lower.contains(g.service().toLowerCase(Locale.ROOT))
						|| g.service().toLowerCase(Locale.ROOT).contains(lower))
				.findFirst();
	}
}
