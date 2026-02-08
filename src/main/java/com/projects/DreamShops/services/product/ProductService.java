package com.projects.DreamShops.services.product;

import com.projects.DreamShops.dtos.ImageDto;
import com.projects.DreamShops.dtos.ProductDto;
import com.projects.DreamShops.exceptions.AlreadyExistsException;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Category;
import com.projects.DreamShops.models.Image;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.repositories.CategoryRepository;
import com.projects.DreamShops.repositories.ImageRepository;
import com.projects.DreamShops.repositories.ProductRepository;
import com.projects.DreamShops.request.AddProductRequest;
import com.projects.DreamShops.request.ProductUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.rmi.AlreadyBoundException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class  ProductService implements ProductServiceInterface {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ImageRepository imageRepository;
    private final ModelMapper modelMapper;


    @Override
    public Product addProduct(AddProductRequest request) {
        //check if the category is found in the database
        //If yes, then set it as a new product category
        //If no, then save it as a new category first
        //then save it as a new product category.

        Category category = Optional.ofNullable(categoryRepository.findByName(request.getCategory().getName()))
                .orElseGet(()-> {
                    Category newCategory = new Category(request.getCategory().getName());
                    return categoryRepository.save(newCategory);
                });

        if(productExists(request.getName(), request.getBrand())){
            throw new AlreadyExistsException(request.getBrand() + ", " + request.getName() + " already exists, you may update this product instead");
        }

        request.setCategory(category);

        return productRepository.save(createProduct(request, category));
    }

    //helper method for the method 'addProduct'
    private Product createProduct(AddProductRequest request, Category category){
        return new Product(
                request.getName(),
                request.getBrand(),
                request.getPrice(),
                request.getInventory(),
                request.getDescription(),
                category
                );
    }


    //helper method for the method 'addProduct'
    private boolean productExists(String name, String brand){
        return productRepository.existsByNameAndBrand(name, brand);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product not found"));
    }

    @Override
    public void deleteProductById(Long id) {
        productRepository.findById(id).ifPresentOrElse(productRepository::delete,
                ()-> {throw new ResourceNotFoundException("Product not found!");});
    }

    @Override
    public Product updateProduct(ProductUpdateRequest request, Long productId) {

        return productRepository.findById(productId)
                .map(existingProduct -> updateExistingProduct(existingProduct, request))
                .map(productRepository :: save)
                .orElseThrow(()-> new ResourceNotFoundException("Product not found!"));

    }

    private Product updateExistingProduct(Product existingProduct, ProductUpdateRequest request){
        existingProduct.setName(request.getName());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setInventory(request.getInventory());
        existingProduct.setDescription(request.getDescription());

        Category category = categoryRepository.findByName(request.getCategory().getName());

        existingProduct.setCategory(category);

        return existingProduct;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryName(category);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    @Override
    public List<Product> getProductsByName(String productName) {
        return productRepository.findByName(productName);
    }

    @Override
    public List<Product> getProductsByCategoryAndBrand(String category, String brand) {
        return productRepository.findByCategoryNameAndBrand(category, brand);
    }

    @Override
    public List<Product> getProductsByBrandAndName(String brand, String name) {
        return productRepository.findByBrandAndName(brand, name);
    }

    @Override
    public Long countProductsByBrandAndName(String brand, String name) {
        return productRepository.countByBrandAndName(brand, name);
    }


    @Override
    public ProductDto convertToDto(Product product){
        ProductDto productDto = modelMapper.map(product, ProductDto.class);
        List<Image> imageList = imageRepository.findByProductId(product.getId());
        List<ImageDto> imageDtoList = imageList.stream()
                .map(image -> modelMapper.map(image, ImageDto.class))
                .toList();
        productDto.setImageDtoList(imageDtoList);
        return productDto;
    }

    @Override
    public List<ProductDto> getConvertedProducts(List<Product> productList){
        return productList.stream()
                .map(this :: convertToDto)
                .toList();
    }
}
