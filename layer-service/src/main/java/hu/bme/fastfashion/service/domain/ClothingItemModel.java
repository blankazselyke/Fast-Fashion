package hu.bme.fastfashion.service.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ClothingItemModel {
    private String uuid;
    private String category;
    private String subcategory;
    private String color;
    private String brand;
    private LocalDate purchaseDate;
    private String material;
    private String pattern;
    private String style;
    private String imageUuid;
    private Boolean trendy;
}
