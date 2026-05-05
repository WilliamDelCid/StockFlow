package com.stockflow.inventory.service;

import com.stockflow.inventory.dto.ProductDTO;
import com.stockflow.inventory.exception.ProductNotFoundException;
import com.stockflow.inventory.model.Product;
import com.stockflow.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;


    public Page<ProductDTO> getAll(int page, int size, String category) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        Page<Product> products;
        if (StringUtils.hasText(category)) {
            log.debug("Listando productos filtrados por categoría: {}", category);
            products = productRepository.findByCategoryIgnoreCase(category, pageable);
        } else {
            log.debug("Listando todos los productos — página={}, tamaño={}", page, size);
            products = productRepository.findAll(pageable);
        }

        return products.map(ProductDTO::fromEntity);
    }


    public ProductDTO getById(Long id) {
        log.debug("Buscando producto con ID={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductDTO.fromEntity(product);
    }

    public Product findEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
