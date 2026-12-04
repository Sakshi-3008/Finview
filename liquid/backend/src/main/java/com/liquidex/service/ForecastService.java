package com.liquidex.service;

import com.liquidex.dto.ForecastDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ForecastService {

    public List<ForecastDto> getForecast() {
        long base = 8270;
        List<ForecastDto> forecastList = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            long projected = Math.round(base + i * 45 - Math.sin(i / 2.0) * 180);
            forecastList.add(new ForecastDto("D" + (i + 1), projected, 4210L));
        }
        return forecastList;
    }
}
