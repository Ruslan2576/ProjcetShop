package com.example.shopproject.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class GoodsDTO {
    private String title;
    private String description;
    private BigDecimal price;
    private Long categoryId;
    private List<MultipartFile> photos;
}
