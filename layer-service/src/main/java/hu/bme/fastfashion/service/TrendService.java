package hu.bme.fastfashion.service;

import hu.bme.fastfashion.data.entity.Trend;
import hu.bme.fastfashion.data.entity.enums.Color;
import hu.bme.fastfashion.data.repository.TrendRepository;
import hu.bme.fastfashion.service.domain.TrendModel;
import hu.bme.fastfashion.service.exception.NoCurrentTrendException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class TrendService {

    private final TrendRepository trendRepository;

    private final ModelMapper modelMapper;

    private final Random random = new Random();

    private record ColorTrend(Color color, String labelHu, String hex) {}

    private static final List<ColorTrend> COLORS = List.of(
            new ColorTrend(Color.RED, "piros", "ff0000"),
            new ColorTrend(Color.BLUE, "kék", "0000ff"),
            new ColorTrend(Color.GREEN, "zöld", "008000"),
            new ColorTrend(Color.BLACK, "fekete", "000000"),
            new ColorTrend(Color.WHITE, "fehér", "ffffff"),
            new ColorTrend(Color.YELLOW, "sárga", "ffff00"),
            new ColorTrend(Color.ORANGE, "narancssárga", "ffa500"),
            new ColorTrend(Color.PINK, "rózsaszín", "ffc0cb"),
            new ColorTrend(Color.PURPLE, "lila", "800080"),
            new ColorTrend(Color.BROWN, "barna", "a52a2a"),
            new ColorTrend(Color.GREY, "szürke", "808080")
    );

    private static final List<String> PATTERNS = List.of(
            "Csíkos", "Egyszínű", "Kockás", "Pöttyös", "Virágos"
    );

    private static final List<String> MATERIALS = List.of(
            "Bársony", "Bőr", "Farmer", "Gyapjú",
            "Kasmír", "Selyem", "Szatén", "Viszkóz"
    );


    public TrendModel generateTrend() {

        ColorTrend color = COLORS.get(random.nextInt(COLORS.size()));
        String pattern = PATTERNS.get(random.nextInt(PATTERNS.size()));
        String material = MATERIALS.get(random.nextInt(MATERIALS.size()));

        TrendModel trend = new TrendModel();

        // aktuális hét HÉTFŐ
        LocalDate start = LocalDate.now().with(DayOfWeek.MONDAY);
        // aktuális hét VASÁRNAP
        LocalDate end = start.plusWeeks(1).minusDays(1);

        trend.setTrendStart(start);
        trend.setTrendEnd(end);

        trend.setColor(color.color());
        trend.setPattern(pattern);
        trend.setMaterial(material);

        // --- női linkek ---
        String womenColorLink = new TrendUrlBuilder("noi")
                .withColor(color.labelHu(), color.hex())
                .build();

        String womenPatternLink = new TrendUrlBuilder("noi")
                .withPattern(pattern)
                .build();

        String womenMaterialLink = new TrendUrlBuilder("noi")
                .withMaterial(material)
                .build();

        // --- férfi linkek ---
        String menColorLink = new TrendUrlBuilder("ferfi")
                .withColor(color.labelHu(), color.hex())
                .build();

        String menPatternLink = new TrendUrlBuilder("ferfi")
                .withPattern(pattern)
                .build();

        String menMaterialLink = new TrendUrlBuilder("ferfi")
                .withMaterial(material)
                .build();


        trend.setWomenColorLink(womenColorLink);
        trend.setWomenPatternLink(womenPatternLink);
        trend.setWomenMaterialLink(womenMaterialLink);

        trend.setMenColorLink(menColorLink);
        trend.setMenPatternLink(menPatternLink);
        trend.setMenMaterialLink(menMaterialLink);

        List<Trend> existing = trendRepository.findTrendsForWeek(start, end);
        if (!existing.isEmpty()) {
            trendRepository.deleteAll(existing);
        }

        Trend trendEntity = modelMapper.map(trend, Trend.class);
        trendRepository.save(trendEntity);
        return trend;
    }

    public TrendModel getCurrentTrend() throws NoCurrentTrendException {
        LocalDate today = LocalDate.now();
        Trend current = trendRepository.findTrendsForDate(today)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoCurrentTrendException("No trend found for today"));
        return modelMapper.map(current, TrendModel.class);
    }

    @PostConstruct
    public void initTrendOnStartup() {
        LocalDate today = LocalDate.now();

        List<Trend> trends = trendRepository.findTrendsForDate(today);
        if (trends.isEmpty()) {
            generateTrend();
        }
    }

    @Scheduled(cron = "0 0 0 * * MON")
    public void generateWeeklyTrend() {
        generateTrend();
    }
}
