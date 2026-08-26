import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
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

    public void showStatistics(List<HourlyPrice> hourlyPrices) {

        if (hourlyPrices == null || hourlyPrices.isEmpty()) {
            System.out.println("Det finns inga priser att analysera.");
            return;
        }

        HourlyPrice minPrice =
                hourlyPrices.stream()
                        .min(
                                Comparator.comparingDouble(
                                        HourlyPrice::getSekPerKWh
                                )
                        )
                        .orElseThrow();

        HourlyPrice maxPrice =
                hourlyPrices.stream()
                        .max(
                                Comparator.comparingDouble(
                                        HourlyPrice::getSekPerKWh
                                )
                        )
                        .orElseThrow();

        double averagePrice =
                hourlyPrices.stream()
                        .mapToDouble(HourlyPrice::getSekPerKWh)
                        .average()
                        .orElse(0.0);

        System.out.println();
        System.out.println("Min, Max och Medelpris");
        System.out.println("====================");

        System.out.printf(
                "Lägsta pris: %.2f öre/kWh (%s)%n",
                minPrice.getOrePerKWh(),
                minPrice.getTimeLabel()
        );

        System.out.printf(
                "Högsta pris: %.2f öre/kWh (%s)%n",
                maxPrice.getOrePerKWh(),
                maxPrice.getTimeLabel()
        );

        System.out.printf(
                "Medelpris: %.2f öre/kWh%n",
                averagePrice * 100.0
        );
    }

    public void showSortedPrices(List<HourlyPrice> hourlyPrices) {

        if (hourlyPrices == null || hourlyPrices.isEmpty()) {
            System.out.println("Det finns inga priser att sortera.");
            return;
        }

        List<HourlyPrice> sortedPrices =
                new ArrayList<>(hourlyPrices);

        sortedPrices.sort(
                Comparator.comparingDouble(
                        HourlyPrice::getSekPerKWh
                )
        );

        System.out.println();
        System.out.println("Priser från lägst till högst");
        System.out.println("===========================");

        for (HourlyPrice price : sortedPrices) {

            System.out.printf(
                    "%s : %.2f öre/kWh%n",
                    price.getTimeLabel(),
                    price.getOrePerKWh()
            );
        }
    }

    public void showBestFourHours(List<HourlyPrice> hourlyPrices) {

        if (hourlyPrices == null || hourlyPrices.size() < 4) {
            System.out.println(
                    "Det finns inte tillräckligt med priser för att hitta 4 sammanhängande timmar."
            );
            return;
        }

        List<HourlyPrice> chronologicalPrices =
                new ArrayList<>(hourlyPrices);

        chronologicalPrices.sort(
                Comparator.comparing(HourlyPrice::getStart)
        );

        double lowestSum =
                Double.POSITIVE_INFINITY;

        int bestStartIndex = -1;

        for (int i = 0; i <= chronologicalPrices.size() - 4; i++) {

            boolean consecutive = true;

            for (int j = i; j < i + 3; j++) {

                OffsetDateTime current =
                        chronologicalPrices.get(j).getStart();

                OffsetDateTime next =
                        chronologicalPrices.get(j + 1).getStart();

                long minutesBetween =
                        Duration.between(
                                current.toInstant(),
                                next.toInstant()
                        ).toMinutes();

                if (minutesBetween != 60) {
                    consecutive = false;
                    break;
                }
            }

            if (!consecutive) {
                continue;
            }

            double sum = 0.0;

            for (int j = i; j < i + 4; j++) {
                sum += chronologicalPrices
                        .get(j)
                        .getOrePerKWh();
            }

            if (sum < lowestSum) {
                lowestSum = sum;
                bestStartIndex = i;
            }
        }

        if (bestStartIndex == -1) {
            System.out.println(
                    "Det gick inte att hitta 4 sammanhängande timmar."
            );
            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("HH:mm");

        OffsetDateTime periodStart =
                chronologicalPrices
                        .get(bestStartIndex)
                        .getStart();

        OffsetDateTime periodEnd =
                chronologicalPrices
                        .get(bestStartIndex + 3)
                        .getStart()
                        .plusHours(1);

        System.out.println();
        System.out.println("Bästa laddningstid (4h sammanhängande)");
        System.out.println("=====================================");

        System.out.printf(
                "Period: %s-%s%n",
                periodStart.format(formatter),
                periodEnd.format(formatter)
        );

        for (int i = bestStartIndex; i < bestStartIndex + 4; i++) {

            HourlyPrice price =
                    chronologicalPrices.get(i);

            System.out.printf(
                    "%s : %.2f öre/kWh%n",
                    price.getTimeLabel(),
                    price.getOrePerKWh()
            );
        }

        System.out.printf(
                "Summa av timpriser: %.2f öre/kWh%n",
                lowestSum
        );

        System.out.printf(
                "Medelpris under perioden: %.2f öre/kWh%n",
                lowestSum / 4.0
        );
    }
}