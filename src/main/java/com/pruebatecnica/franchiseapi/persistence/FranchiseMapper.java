package com.pruebatecnica.franchiseapi.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import com.pruebatecnica.franchiseapi.domain.model.Branch;
import com.pruebatecnica.franchiseapi.domain.model.Franchise;
import com.pruebatecnica.franchiseapi.domain.model.Product;

@Component
public class FranchiseMapper {

	public FranchiseDocument toDocument(Franchise franchise) {
		List<BranchDocument> branches = franchise.branches().stream().map(this::toDocument).toList();
		return new FranchiseDocument(franchise.id(), franchise.name(), branches);
	}

	public Franchise toDomain(FranchiseDocument document) {
		List<Branch> branches = document.branches() == null
				? List.of()
				: document.branches().stream().map(this::toDomain).toList();
		return new Franchise(document.id(), document.name(), branches);
	}

	private BranchDocument toDocument(Branch branch) {
		List<ProductDocument> products = branch.products().stream().map(this::toDocument).toList();
		return new BranchDocument(branch.id(), branch.name(), products);
	}

	private Branch toDomain(BranchDocument document) {
		List<Product> products = document.products() == null
				? List.of()
				: document.products().stream().map(this::toDomain).toList();
		return new Branch(document.id(), document.name(), products);
	}

	private ProductDocument toDocument(Product product) {
		return new ProductDocument(product.id(), product.name(), product.stock());
	}

	private Product toDomain(ProductDocument document) {
		return new Product(document.id(), document.name(), document.stock());
	}

}
