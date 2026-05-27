package com.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
public class DashboardCharts {
    private List<ChartItem> memberGrowth;
    private List<ChartItem> cardDistribution;
    private List<ChartItem> courseEnrollment;

    @Data
    @AllArgsConstructor
    public static class ChartItem {
        private String name;
        private Object value;
    }
}
