package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.service.ClothingService;
import hu.bme.fastfashion.api.dto.ClothingItemCreateDto;
import hu.bme.fastfashion.api.dto.ClothingItemDto;
import hu.bme.fastfashion.api.dto.ClothingItemUpdateDto;
import hu.bme.fastfashion.api.dto.ClothingTrendResponseDto;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import hu.bme.fastfashion.service.domain.ClothingItemModel;
import hu.bme.fastfashion.service.domain.ClothingTrendModel;
import hu.bme.fastfashion.service.exception.ClothingItemNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/clothes")
@RequiredArgsConstructor
public class ClothingController {

    private final ClothingService clothingService;
    private final ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClothingItemDto create(
            @RequestBody ClothingItemCreateDto request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        ClothingItemModel item = modelMapper.map(request, ClothingItemModel.class);
        ClothingItemModel createdItem = clothingService.createClothingItem(item, principal.getUuid());
        return modelMapper.map(createdItem, ClothingItemDto.class);
    }

    @GetMapping
    public List<ClothingItemDto> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subcategory,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String style,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String pattern,
            @RequestParam(required = false) Boolean isTrendy,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<ClothingItemModel> foundItems = clothingService.searchClothes(
                category,
                subcategory,
                color,
                brand,
                style,
                material,
                pattern,
                isTrendy,
                sortBy,
                sortOrder,
                principal.getUuid()
        );
        return foundItems.stream()
                .map(item -> modelMapper.map(item, ClothingItemDto.class))
                .toList();
    }

    @GetMapping("/{uuid}")
    public ClothingItemDto getById(
            @PathVariable String uuid,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        try {
            ClothingItemModel item = clothingService.getClothingItem(uuid, principal.getUuid());
            return modelMapper.map(item, ClothingItemDto.class);
        } catch (ClothingItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Clothing item not found", e);
        }
    }

    @PutMapping("/{uuid}")
    public ClothingItemDto update(
            @PathVariable String uuid,
            @RequestBody ClothingItemUpdateDto request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        ClothingItemModel item = modelMapper.map(request, ClothingItemModel.class);
        ClothingItemModel updatedItem = clothingService.updateClothingItem(uuid, item, principal.getUuid());
        return modelMapper.map(updatedItem, ClothingItemDto.class);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable String uuid,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        clothingService.deleteClothingItem(uuid, principal.getUuid());
    }

    @GetMapping("/trends/compare")
    public List<ClothingTrendResponseDto> compareWardrobe(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<ClothingTrendModel> trend = clothingService.compareWardrobeWithCurrentTrend(principal.getUuid());
        return trend.stream()
                .map(item -> modelMapper.map(item, ClothingTrendResponseDto.class))
                .toList();
    }

}
