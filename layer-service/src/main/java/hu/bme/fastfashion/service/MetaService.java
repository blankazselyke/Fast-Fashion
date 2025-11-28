package hu.bme.fastfashion.service;

import hu.bme.fastfashion.data.entity.enums.Color;
import hu.bme.fastfashion.data.entity.enums.MainCategory;
import hu.bme.fastfashion.data.entity.enums.Style;
import hu.bme.fastfashion.data.entity.enums.SubCategory;
import hu.bme.fastfashion.service.domain.CategoryModel;
import hu.bme.fastfashion.service.domain.Option;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetaService {
    private static final Map<String, String> COLOR_LABELS = Map.ofEntries(
            Map.entry("WHITE", "fehér"),
            Map.entry("BLACK", "fekete"),
            Map.entry("BROWN", "barna"),
            Map.entry("GREY", "szürke"),
            Map.entry("RED", "piros"),
            Map.entry("BLUE", "kék"),
            Map.entry("GREEN", "zöld"),
            Map.entry("YELLOW", "citromsárga"),
            Map.entry("ORANGE", "narancssárga"),
            Map.entry("PINK", "rózsaszín"),
            Map.entry("PURPLE", "lila"),
            Map.entry("MULTICOLOR", "színes")
    );

    private static final Map<String, String> STYLE_LABELS = Map.of(
            "CASUAL", "városi",
            "FORMAL", "alkalmi",
            "SPORTY", "sportos"
    );

    private static final Map<String, String> CATEGORY_LABELS = Map.of(
            "TOP", "felső",
            "BOTTOM", "alsó",
            "SHOES", "cipő",
            "OUTERWEAR", "külső ruházat",
            "ACCESSORY", "kiegészítő"
    );

    private static final Map<String, String> SUBCATEGORY_LABELS = Map.ofEntries(
            Map.entry("TSHIRT", "póló"),
            Map.entry("SHIRT_BLOUSE", "ing/blúz"),
            Map.entry("SWEATER", "pulóver"),
            Map.entry("CROP_TOP", "haspóló"),

            Map.entry("PANTS", "nadrág"),
            Map.entry("SKIRT", "szoknya"),
            Map.entry("SHORTS", "rövidnadrág"),

            Map.entry("SNEAKERS", "sportcipő"),
            Map.entry("BOOTS", "csizma"),
            Map.entry("SANDALS", "szandál"),
            Map.entry("SLIPPERS", "papucs"),
            Map.entry("HEELS", "magassarkú"),
            Map.entry("FORMAL_SHOES", "alkalmi cipő"),

            Map.entry("JACKET", "dzseki"),
            Map.entry("COAT", "kabát"),
            Map.entry("SUIT", "zakó"),
            Map.entry("BLAZER", "blézer"),
            Map.entry("VEST", "mellény"),

            Map.entry("BAG", "táska"),
            Map.entry("HAT", "sapka"),
            Map.entry("SCARF", "sál/kendő"),
            Map.entry("WATCH", "óra"),
            Map.entry("SUNGLASSES", "napszemüveg"),
            Map.entry("BELT", "öv"),
            Map.entry("RING", "gyűrű"),
            Map.entry("NECKLACE", "nyaklánc"),
            Map.entry("BRACELET", "karkötő"),
            Map.entry("EARRINGS", "fülbevaló")
    );
    public List<Option> getColors() {
        return Arrays.stream(Color.values())
                .map(c -> new Option(c.name(), COLOR_LABELS.get(c.name())))
                .toList();
    }

    public List<Option> getStyles() {
        return Arrays.stream(Style.values())
                .map(s -> new Option(s.name(), STYLE_LABELS.get(s.name())))
                .toList();
    }

    public List<CategoryModel> getCategories() {

        // SubCategory → MainCategory csoportosítás
        Map<MainCategory, List<SubCategory>> grouped =
                Arrays.stream(SubCategory.values())
                        .collect(Collectors.groupingBy(SubCategory::getMainCategory));

        return Arrays.stream(MainCategory.values())
                .map(main -> {
                    CategoryModel categoryModel = new CategoryModel();
                    categoryModel.setCode(main.name());
                    categoryModel.setLabel(CATEGORY_LABELS.get(main.name()));

                    List<Option> subs = grouped.get(main)
                            .stream()
                            .map(sub -> new Option(sub.name(), SUBCATEGORY_LABELS.get(sub.name())))
                            .toList();

                    categoryModel.setSubcategories(subs);
                    return categoryModel;
                })
                .toList();
    }
}
