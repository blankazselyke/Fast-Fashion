package hu.bme.fastfashion.api.controller;

import hu.bme.fastfashion.api.dto.TrendDto;
import hu.bme.fastfashion.service.TrendService;
import hu.bme.fastfashion.service.domain.TrendModel;
import hu.bme.fastfashion.service.exception.NoCurrentTrendException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/trends")
@RequiredArgsConstructor
public class TrendController {

    private final TrendService trendService;
    private final ModelMapper modelMapper;

    // GET current trend
    @GetMapping("/current")
    public TrendDto getCurrentTrend() {
        try {
            TrendModel currentTrend = trendService.getCurrentTrend();
            return modelMapper.map(currentTrend, TrendDto.class);
        } catch (NoCurrentTrendException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No current trend", e);
        }
    }

    // POST generate trend manually (test endpoint)
    @PostMapping("/generate")
    public TrendDto generateTrend() {
        TrendModel trend = trendService.generateTrend();
        return modelMapper.map(trend, TrendDto.class);
    }
}
