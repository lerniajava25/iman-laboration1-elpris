import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PriceAnalyzer {

    public List<HourlyPrice> toHourlyPrices(List<PriceEntry> entries) {

        Map<OffsetDateTime, List<Double>> groupedByHour =
                new LinkedHashMap<>();

        for (PriceEntry entry : entries) {

            OffsetDateTime start =
                    OffsetDateTime.parse(entry.getTimeStart());

            OffsetDateTime hour =
                    start
                            .withMinute(0)
                            .withSecond(0)
                            .withNano(0);

            groupedByHour
                    .computeIfAbsent(
                            hour,
                            key -> new ArrayList<>()
                    )
                    .add(entry.getSekPerKWh());
        }

        List<HourlyPrice> hourlyPrices =
                new ArrayList<>();

        for (Map.Entry<OffsetDateTime, List<Double>> group
                : groupedByHour.entrySet()) {

            double average =
                    group.getValue()
                            .stream()
                            .mapToDouble(Double::doubleValue)
                            .average()
                            .orElse(0.0);

            hourlyPrices.add(
                    new HourlyPrice(
                            group.getKey(),
                            average
                    )
            );
        }

        hourlyPrices.sort(
                Comparator.comparing(HourlyPrice::getStart)
        );

        return hourlyPrices;
    }
}