package com.projects.DreamShops.services.product;

import com.projects.DreamShops.dtos.ProductDto;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.request.AddProductRequest;
import com.projects.DreamShops.request.ProductUpdateRequest;


import java.util.List;

public interface ProductServiceInterface {

    Product addProduct(AddProductRequest request);
    Product getProductById(Long id);
    void deleteProductById(Long id);
    Product updateProduct(ProductUpdateRequest request, Long productId);

    List<Product> getAllProducts();
    List<Product> getProductsByCategory(String category);
    List<Product> getProductsByBrand(String brand);
    List<Product> getProductsByName(String productName);
    List<Product> getProductsByCategoryAndBrand(String category, String brand);
    List<Product> getProductsByBrandAndName(String brand, String name);

    Long countProductsByBrandAndName(String brand, String name);

    ProductDto convertToDto(Product product);

    List<ProductDto> getConvertedProducts(List<Product> productList);
}
