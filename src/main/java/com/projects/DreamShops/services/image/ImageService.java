package com.projects.DreamShops.services.image;

import com.projects.DreamShops.dtos.ImageDto;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Image;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.repositories.ImageRepository;
import com.projects.DreamShops.services.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageService implements ImageServiceInterface{

    private final ProductService productService;
    private final ImageRepository imageRepository;

    @Override
    public Image getImageById(Long imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(()-> new ResourceNotFoundException("Image not found."));
    }

    @Override
    public void deleteImageById(Long imageId) {
        imageRepository.findById(imageId)
                        .ifPresentOrElse(imageRepository :: delete,
                                ()-> new ResourceNotFoundException("Image not found."));

    }


    @Override
    public List<ImageDto> saveImage(List<MultipartFile> fileList, Long productId) {
        Product product = productService.getProductById(productId);
        List<ImageDto> imageDtoList = new ArrayList<>();

        for(MultipartFile file : fileList){
            try {
                Image image = new Image();
                image.setFileName(file.getOriginalFilename());
                image.setFileType(file.getContentType());
                image.setImage(file.getBytes());
                image.setProduct(product);

                String builderDownloadUrl = "api/v1/images/image/download/";
                String downloadUrl = builderDownloadUrl + image.getId();
                image.setDownloadUrl(downloadUrl);

                Image savedImage = imageRepository.save(image);
                savedImage.setDownloadUrl(builderDownloadUrl + savedImage.getId());
                imageRepository.save(savedImage);

                ImageDto imageDto = new ImageDto();
                imageDto.setId(savedImage.getId());
                imageDto.setFileName(savedImage.getFileName());
                imageDto.setDownloadUrl(savedImage.getDownloadUrl());
                imageDtoList.add(imageDto);

            } catch (IOException e){
                throw new RuntimeException(e.getMessage());
            }
        }
        return imageDtoList;

    }

    @Override
    public void updateImage(MultipartFile file, Long imageId) {

        Image image = getImageById(imageId);

        try {
            image.setFileName(file.getOriginalFilename());
            image.setImage(file.getBytes());
            imageRepository.save(image);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());

        }

    }
}
