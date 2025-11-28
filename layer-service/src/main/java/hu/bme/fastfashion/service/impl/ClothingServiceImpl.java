package hu.bme.fastfashion.service.impl;

import hu.bme.fastfashion.data.entity.ClothingItem;
import hu.bme.fastfashion.data.entity.Trend;
import hu.bme.fastfashion.data.entity.User;
import hu.bme.fastfashion.data.entity.enums.Color;
import hu.bme.fastfashion.data.entity.enums.MainCategory;
import hu.bme.fastfashion.data.entity.enums.Style;
import hu.bme.fastfashion.data.entity.enums.SubCategory;
import hu.bme.fastfashion.data.repository.ClothingItemRepository;
import hu.bme.fastfashion.data.repository.TrendRepository;
import hu.bme.fastfashion.data.repository.UserRepository;
import hu.bme.fastfashion.service.ClothingService;
import hu.bme.fastfashion.service.TrendService;
import hu.bme.fastfashion.service.domain.ClothingItemModel;
import hu.bme.fastfashion.service.domain.ClothingTrendModel;
import hu.bme.fastfashion.service.exception.ClothingItemNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClothingServiceImpl implements ClothingService {

    private final ClothingItemRepository clothingItemRepository;
    private final UserRepository userRepository;
    private final TrendRepository trendRepository;
    private final TrendService trendGeneratorService;
    private final ModelMapper modelMapper;

    private User getUserByUuid(String uuid) {
        return userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }


    @Override
    @Transactional
    public ClothingItemModel createClothingItem(ClothingItemModel item, String userUuid) {
        User user = getUserByUuid(userUuid);

        MainCategory category = MainCategory.valueOf(item.getCategory().toUpperCase());
        SubCategory subCategory = SubCategory.valueOf(item.getSubcategory().toUpperCase());
        Color color = Color.valueOf(item.getColor().toUpperCase());
        Style style = Style.valueOf(item.getStyle().toUpperCase());

        // ellenőrzés: az alkategória tényleg a kategóriához tartozik-e
        if (subCategory.getMainCategory() != category) {
            throw new IllegalArgumentException("Subcategory " + subCategory +
                    " does not belong to main category " + category);
        }

        ClothingItem clothingEntity = new ClothingItem();
        clothingEntity.setUser(user);
        clothingEntity.setCategory(category);
        clothingEntity.setSubcategory(subCategory);
        clothingEntity.setColor(color);
        clothingEntity.setBrand(item.getBrand());
        clothingEntity.setPurchaseDate(item.getPurchaseDate());
        clothingEntity.setMaterial(item.getMaterial());
        clothingEntity.setPattern(item.getPattern());
        clothingEntity.setStyle(style);
        clothingEntity.setImageUuid(item.getImageUuid());
        clothingEntity.setTrendy(false);

        ClothingItem saved = clothingItemRepository.save(clothingEntity);
        return modelMapper.map(saved, ClothingItemModel.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClothingItemModel> getAllClothes(String userUuid) {
        return clothingItemRepository.findByUserUuid(userUuid)
                .stream()
                .map(e -> modelMapper.map(e, ClothingItemModel.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClothingItemModel getClothingItem(String clothingUuid, String userUuid) {
        ClothingItem item = clothingItemRepository.findByUuid(clothingUuid)
                .orElseThrow(() -> new ClothingItemNotFoundException("Clothing item not found"));
        if (!item.getUser().getUuid().equals(userUuid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return modelMapper.map(item, ClothingItemModel.class);
    }

    @Override
    @Transactional
    public ClothingItemModel updateClothingItem(String clothingUuid, ClothingItemModel request, String userUuid) {
        ClothingItem item = clothingItemRepository.findByUuid(clothingUuid)
                .orElseThrow(() -> new IllegalArgumentException("Clothing item not found"));

        if (!item.getUser().getUuid().equals(userUuid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        if (request.getCategory() != null) {
            MainCategory category = MainCategory.valueOf(request.getCategory().toUpperCase());
            item.setCategory(category);
            if (request.getSubcategory() != null) {
                SubCategory subCategory = SubCategory.valueOf(request.getSubcategory().toUpperCase());
                if (subCategory.getMainCategory() != category) {
                    throw new IllegalArgumentException("Subcategory " + subCategory +
                            " does not belong to main category " + category);
                }
                item.setSubcategory(subCategory);
            }
        } else if (request.getSubcategory() != null) {
            SubCategory subCategory = SubCategory.valueOf(request.getSubcategory().toUpperCase());
            if (subCategory.getMainCategory() != item.getCategory()) {
                throw new IllegalArgumentException("Subcategory " + subCategory +
                        " does not belong to main category " + item.getCategory());
            }
            item.setSubcategory(subCategory);
        }

        if (request.getColor() != null) {
            Color color = Color.valueOf(request.getColor().toUpperCase());
            item.setColor(color);
        }

        if (request.getBrand() != null) {
            item.setBrand(request.getBrand());
        }
        if (request.getPurchaseDate() != null) {
            item.setPurchaseDate(request.getPurchaseDate());
        }
        if (request.getMaterial() != null) {
            item.setMaterial(request.getMaterial());
        }
        if (request.getPattern() != null) {
            item.setPattern(request.getPattern());
        }
        if (request.getStyle() != null) {
            Style style = Style.valueOf(request.getStyle().toUpperCase());
            item.setStyle(style);
        }
        if (request.getImageUuid() != null) {
            item.setImageUuid(request.getImageUuid());
        }
        if (request.getTrendy() != null) {
            item.setTrendy(request.getTrendy());
        }

        ClothingItem saved = clothingItemRepository.save(item);
        return modelMapper.map(saved, ClothingItemModel.class);
    }

    @Override
    @Transactional
    public void deleteClothingItem(String clothingUuid, String userUuid) {
        ClothingItem item = clothingItemRepository.findByUuid(clothingUuid)
                .orElseThrow(() -> new ClothingItemNotFoundException("Clothing item not found"));

        if (!item.getUser().getUuid().equals(userUuid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        clothingItemRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClothingItemModel> searchClothes(String category,
                                                 String subcategory,
                                                 String color,
                                                 String brand,
                                                 String style,
                                                 String material,
                                                 String pattern,
                                                 Boolean isTrendy,
                                                 String sortBy,
                                                 String sortOrder, String userUuid) {

        User user = getUserByUuid(userUuid);
        ClothingItem probe = new ClothingItem();

        probe.setBrand(brand);
        probe.setMaterial(material);
        probe.setPattern(pattern);
        probe.setTrendy(isTrendy);
        probe.setUser(user);

        if (category != null && !category.isBlank()) {
            try { probe.setCategory(MainCategory.valueOf(category.toUpperCase())); }
            catch (IllegalArgumentException e) {  }
        }

        if (subcategory != null && !subcategory.isBlank()) {
            try { probe.setSubcategory(SubCategory.valueOf(subcategory.toUpperCase())); }
            catch (IllegalArgumentException e) { }
        }

        if (color != null && !color.isBlank()) {
            try { probe.setColor(Color.valueOf(color.toUpperCase())); }
            catch (IllegalArgumentException e) { }
        }

        if (style != null && !style.isBlank()) {
            try { probe.setStyle(Style.valueOf(style.toUpperCase())); }
            catch (IllegalArgumentException e) { }
        }

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues() // Ami null, azt hagyja figyelmen kívül
                .withMatcher("brand", match -> match.contains().ignoreCase())
                .withMatcher("material", match -> match.contains().ignoreCase())
                .withMatcher("pattern", match -> match.contains().ignoreCase());

        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.isBlank()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, sortBy);
        }

        Example<ClothingItem> example = Example.of(probe, matcher);
        List<ClothingItem> entities = clothingItemRepository.findAll(example, sort);

        return entities.stream()
                .map(item -> modelMapper.map(item, ClothingItemModel.class))
                .toList();
    }

    @Override
    public List<ClothingTrendModel> compareWardrobeWithCurrentTrend(String userUuid) {
        trendGeneratorService.initTrendOnStartup();

        LocalDate today = LocalDate.now();
        Trend trend = trendRepository.findTrendsForDate(today).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No trend found for today"));

        List<ClothingItem> items = clothingItemRepository.findByUserUuid(userUuid);

        List<ClothingTrendModel> result = new ArrayList<>();

        for (ClothingItem item : items) {
            boolean colorMatches = item.getColor() != null
                    && trend.getColor() != null
                    && item.getColor().equals(trend.getColor());

            boolean patternMatches = item.getPattern() != null
                    && trend.getPattern() != null
                    && item.getPattern().equalsIgnoreCase(trend.getPattern());

            boolean materialMatches = item.getMaterial() != null
                    && trend.getMaterial() != null
                    && item.getMaterial().equalsIgnoreCase(trend.getMaterial());

            boolean trendy = colorMatches || patternMatches || materialMatches;

            item.setTrendy(trendy);

            ClothingTrendModel trendModel = new ClothingTrendModel();
            trendModel.setClothingItemUuid(item.getUuid());
            trendModel.setTrendy(trendy);

            trendModel.setColorMatches(colorMatches);
            trendModel.setPatternMatches(patternMatches);
            trendModel.setMaterialMatches(materialMatches);

            trendModel.setItemColor(item.getColor() != null ? item.getColor().name() : null);
            trendModel.setTrendColor(trend.getColor() != null ? trend.getColor().name() : null);

            trendModel.setItemPattern(item.getPattern());
            trendModel.setTrendPattern(trend.getPattern());

            trendModel.setItemMaterial(item.getMaterial());
            trendModel.setTrendMaterial(trend.getMaterial());

            result.add(trendModel);
        }

        clothingItemRepository.saveAll(items);

        return result;
    }

}
