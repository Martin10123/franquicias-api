package com.pruebatecnica.franchiseapi.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import com.pruebatecnica.franchiseapi.domain.exception.DuplicateFranchiseNameException;
import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.domain.model.Product;

import reactor.test.StepVerifier;

@SpringBootTest
@Testcontainers
class FranchiseStoreTest {

	@Container
	static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:7"));

	@DynamicPropertySource
	static void mongoProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.mongodb.uri", FranchiseStoreTest::mongoUri);
	}

	private static String mongoUri() {
		String raw = MONGO.getConnectionString();
		int query = raw.indexOf('?');
		if (query < 0) {
			return raw + "/franchises";
		}
		return raw.substring(0, query) + "/franchises" + raw.substring(query);
	}

	@Autowired
	private FranchiseStore store;

	@Test
	void savesAndLoadsTheFranchiseTree() {
		Product product = Product.create("Cafe", 3);
		Branch branch = Branch.create("Centro").addProduct(product);
		Franchise franchise = Franchise.create("Andina").addBranch(branch);

		StepVerifier.create(store.save(franchise).then(store.findById(franchise.id())))
				.assertNext(loaded -> {
					assertEquals("Andina", loaded.name());
					assertEquals("Centro", loaded.findBranch(branch.id()).name());
					assertEquals(3, loaded.findProduct(branch.id(), product.id()).stock());
				})
				.verifyComplete();
	}

	@Test
	void missingFranchiseCompletesEmpty() {
		StepVerifier.create(store.findById("missing")).verifyComplete();
	}

	@Test
	void rejectsADuplicateName() {
		Franchise first = Franchise.create("Unica");
		Franchise second = Franchise.create("Unica");

		StepVerifier.create(store.save(first).then(store.save(second)))
				.expectError(DuplicateFranchiseNameException.class)
				.verify();

		StepVerifier.create(store.existsByName("Unica"))
				.expectNext(true)
				.verifyComplete();
	}

}
