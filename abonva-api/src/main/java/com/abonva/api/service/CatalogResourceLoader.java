package com.abonva.api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class CatalogResourceLoader {

	private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

	public <T> List<T> loadList(String classpathLocation, TypeReference<List<T>> type) {
		try (InputStream in = new ClassPathResource(classpathLocation).getInputStream()) {
			return objectMapper.readValue(in, type);
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo cargar catálogo: " + classpathLocation, e);
		}
	}
}
