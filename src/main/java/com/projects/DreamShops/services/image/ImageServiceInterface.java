package com.projects.DreamShops.services.image;

import com.projects.DreamShops.dtos.ImageDto;
import com.projects.DreamShops.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageServiceInterface {

    Image getImageById(Long imageId);
    void deleteImageById(Long imageId);
    List<ImageDto> saveImage(List<MultipartFile> fileList, Long productId);
    void updateImage(MultipartFile file, Long imageId);
}
