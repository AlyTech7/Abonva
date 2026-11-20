package com.abonva.api.config;

import com.abonva.api.domain.Category;
import com.abonva.api.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class CategorySeeder implements CommandLineRunner {

	private final CategoryRepository categories;

	public CategorySeeder(CategoryRepository categories) {
		this.categories = categories;
	}

	@Override
	@Transactional
	public void run(String... args) {
		upsert("Streaming", "#FF4D4D");
		upsert("Música", "#B6FF3B");
		upsert("Cloud", "#5AD1FF");
		upsert("Salud", "#FFB020");
		upsert("Productividad", "#E8EEF6");
		upsert("Hogar", "#8B9BB0");
	}

	private void upsert(String name, String color) {
		categories.findByNameIgnoreCase(name).orElseGet(() -> {
			Category c = new Category();
			c.setName(name);
			c.setColor(color);
			return categories.save(c);
		});
	}
}
