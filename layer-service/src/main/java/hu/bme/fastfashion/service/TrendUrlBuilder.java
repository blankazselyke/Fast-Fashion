package hu.bme.fastfashion.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TrendUrlBuilder {

    private static final String BASE =
            "https://www2.hm.com/hu_hu/%s/vasarlas-termek-szerint/view-all.html";

    private final String gender;
    private String colorLabel;
    private String colorHex;
    private String pattern;
    private String material;

    public TrendUrlBuilder(String gender) {
        this.gender = gender;
    }

    public TrendUrlBuilder withColor(String label, String hex) {
        this.colorLabel = encode(label);
        this.colorHex = hex;
        return this;
    }

    public TrendUrlBuilder withPattern(String pattern) {
        this.pattern = encode(pattern);
        return this;
    }

    public TrendUrlBuilder withMaterial(String material) {
        this.material = encode(material);
        return this;
    }

    public String build() {
        List<String> params = new ArrayList<>();

        if (colorLabel != null && colorHex != null)
            params.add("colorWithNames=" + colorLabel + "_" + colorHex);

        if (pattern != null)
            params.add("patterns=" + pattern);

        if (material != null)
            params.add("materials=" + material);

        params.add("sort=newProduct");

        String joined = String.join("&", params);

        return BASE.formatted(gender) + "?" + joined;
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
