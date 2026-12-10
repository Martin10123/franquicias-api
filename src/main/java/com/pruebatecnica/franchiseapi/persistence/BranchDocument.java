package com.pruebatecnica.franchiseapi.persistence;

import java.util.List;

public record BranchDocument(String id, String name, List<ProductDocument> products) {
}
