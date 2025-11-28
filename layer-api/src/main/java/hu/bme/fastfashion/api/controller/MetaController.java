package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.api.dto.CategoryDto;
import hu.bme.fastfashion.api.dto.OptionDto;
import hu.bme.fastfashion.service.MetaService;
import hu.bme.fastfashion.service.domain.CategoryModel;
import hu.bme.fastfashion.service.domain.Option;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/meta")
@RequiredArgsConstructor
public class MetaController {

    private final MetaService metaService;
    private final ModelMapper modelMapper;

    @GetMapping("/colors")
    public List<OptionDto> getColors() {
        List<Option> colors = metaService.getColors();
        return colors.stream()
                .map(c -> modelMapper.map(c, OptionDto.class))
                .toList();
    }

    @GetMapping("/styles")
    public List<OptionDto> getStyles() {
        List<Option> styles = metaService.getStyles();
        return styles.stream()
                .map(s -> modelMapper.map(s, OptionDto.class))
                .toList();
    }

    @GetMapping("/categories")
    public List<CategoryDto> getCategories() {
        List<CategoryModel> categories = metaService.getCategories();
        return categories.stream()
                .map(c -> modelMapper.map(c, CategoryDto.class))
                .toList();
    }

}
