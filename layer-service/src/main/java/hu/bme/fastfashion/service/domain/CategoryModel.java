package hu.bme.fastfashion.service.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CategoryModel {
    private String code;
    private String label;
    private List<Option> subcategories;
}
