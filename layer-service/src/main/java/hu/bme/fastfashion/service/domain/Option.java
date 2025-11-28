package hu.bme.fastfashion.service.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class Option {
    private String code;
    private String label;

    public Option(String name, String s) {
        this.code = name;
        this.label = s;
    }
}
