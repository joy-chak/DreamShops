package com.projects.DreamShops.controllers;


import com.projects.DreamShops.dtos.ProductDto;
import com.projects.DreamShops.exceptions.AlreadyExistsException;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.request.AddProductRequest;
import com.projects.DreamShops.request.ProductUpdateRequest;
import com.projects.DreamShops.responses.ApiResponse;
import com.projects.DreamShops.services.product.ProductServiceInterface;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/products")
public class ProductController {

    private final ProductServiceInterface productService;

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllProducts(){
        try {
            List<Product> productList = productService.getAllProducts();
            List<ProductDto> convertedProducts = productService.getConvertedProducts(productList);

            return ResponseEntity.ok(new ApiResponse("Found!", convertedProducts));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Failed", INTERNAL_SERVER_ERROR));
        }
    }

    @GetMapping("/product/{productId}/product")
    public ResponseEntity<ApiResponse> getProductById(
            @PathVariable("productId") Long id) {
        try {
            Product product = productService.getProductById(id);
            var productDto = productService.convertToDto(product);

            return ResponseEntity.ok(new ApiResponse("Success!", productDto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addProduct(
            @RequestBody AddProductRequest product){

        try {
            Product newProduct = productService.addProduct(product);
            var productDto = productService.convertToDto(newProduct);

            return ResponseEntity.ok(new ApiResponse("Success!", productDto));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(CONFLICT)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("product/{productId}/update")
    public ResponseEntity<ApiResponse> updateProduct(
            @RequestBody ProductUpdateRequest request,
            @PathVariable Long productId) {


        try {
            Product product = productService.updateProduct(request, productId);
            var productDto = productService.convertToDto(product);

            return ResponseEntity.ok(new ApiResponse("Success", productDto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("product/{productId}/delete")
    public ResponseEntity<ApiResponse> deleteProduct(
            @PathVariable Long productId) {

        try {
            productService.deleteProductById(productId);
            return ResponseEntity.ok(new ApiResponse("Success", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }


    }

    @GetMapping("/products/by/brand-and-name")
    public ResponseEntity<ApiResponse> getProductByBrandAndName(
            @RequestParam String brand,
            @RequestParam String productName){
        try {
            List<Product> productList = productService.getProductsByBrandAndName(brand, productName);
            List<ProductDto> productDtoList = productService.getConvertedProducts(productList);

            if (productList.isEmpty()) {
                return ResponseEntity.status(NOT_FOUND)
                        .body(new ApiResponse("No product found", null));
            }
            return ResponseEntity.ok(new ApiResponse("Success!", productDtoList));
        }catch (Exception e){
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @GetMapping("/products/by/category-and-brand")
    public ResponseEntity<ApiResponse> getProductByCategoryAndBrand(
            @RequestParam String category,
            @RequestParam String brand) {

        try {
            List<Product> productList = productService.getProductsByCategoryAndBrand(category, brand);
            List<ProductDto> productDtoList = productService.getConvertedProducts(productList);

            if(productList.isEmpty())
                return ResponseEntity.status(NOT_FOUND)
                        .body(new ApiResponse("Product not found.", null));
            return ResponseEntity.ok(new ApiResponse("Success", productDtoList));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("products/{name}/products")
    public ResponseEntity<ApiResponse> getProductsByName(
            @PathVariable String name) {

        try {
            List<Product> productList = productService.getProductsByName(name);
            List<ProductDto> productDtoList = productService.getConvertedProducts(productList);

            if(productList.isEmpty())
                return ResponseEntity.status(NOT_FOUND)
                        .body(new ApiResponse("Product not found", null));
            return ResponseEntity.ok(new ApiResponse("Success", productDtoList));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }


    @GetMapping("products/by/brand")
    public ResponseEntity<ApiResponse> getProductsByBrand(
            @RequestParam String brand) {
        try {
            List<Product>  productList = productService.getProductsByBrand(brand);
            List<ProductDto> productDtoList = productService.getConvertedProducts(productList);

            if(productList.isEmpty())
                return ResponseEntity.status(NOT_FOUND)
                        .body(new ApiResponse("Product not found", null));
            return ResponseEntity.ok(new ApiResponse("Success", productDtoList));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }


    }

    @GetMapping("/products/{category}/all/products")
    public ResponseEntity<ApiResponse> getAllProductsByCategory(
            @PathVariable String category) {

        try {
            List<Product> productList = productService.getProductsByCategory(category);
            List<ProductDto> productDtoList = productService.getConvertedProducts(productList);

            if (productList.isEmpty())
                return ResponseEntity.status(NOT_FOUND)
                        .body(new ApiResponse("Product not found", null));
            return ResponseEntity.ok(new ApiResponse("Success", productDtoList));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @GetMapping("products/count/by/brand-and-name")
    public ResponseEntity<ApiResponse> countProductsByBrandAndName(
            @RequestParam String productName,
            @RequestParam String brand){
        try {
            var productCount = productService.countProductsByBrandAndName(productName, brand);
            return ResponseEntity.ok(new ApiResponse("Product count!", productCount));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
