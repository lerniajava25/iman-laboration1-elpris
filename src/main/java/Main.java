import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ApiService apiService = new ApiService();
        PriceAnalyzer analyzer = new PriceAnalyzer();

        String selectedArea = null;

        List<HourlyPrice> hourlyPrices =
                new ArrayList<>();

        boolean running = true;

        while (running) {

            printMenu(selectedArea);

            System.out.print("Ditt val: ");
            String choice = scanner.nextLine().trim();

            switch (choice.toLowerCase()) {

                case "1":
                    System.out.print(
                            "Välj elområde (SE1, SE2, SE3, SE4): "
                    );

                    String area =
                            scanner.nextLine()
                                    .trim()
                                    .toUpperCase();

                    if (!area.matches("SE[1-4]")) {

                        System.out.println(
                                "Felaktigt elområde. Välj SE1, SE2, SE3 eller SE4."
                        );

                        break;
                    }

                    try {

                        LocalDate date =
                                LocalDate.now(
                                        ZoneId.of("Europe/Stockholm")
                                );

                        List<PriceEntry> priceEntries =
                                apiService.getPrices(
                                        date,
                                        area
                                );

                        hourlyPrices =
                                analyzer.toHourlyPrices(
                                        priceEntries
                                );

                        selectedArea = area;

                        System.out.println();
                        System.out.println(
                                "Elområde " + selectedArea + " är valt."
                        );

                        System.out.println(
                                "Priser för " + date + " har hämtats."
                        );

                        System.out.println(
                                "Antal timpriser: "
                                        + hourlyPrices.size()
                        );

                    } catch (IOException e) {

                        System.out.println(
                                "Kunde inte hämta elpriser från API."
                        );

                        System.out.println(
                                "Fel: " + e.getMessage()
                        );

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        System.out.println(
                                "API-anropet avbröts."
                        );

                    } catch (IllegalArgumentException e) {

                        System.out.println(
                                e.getMessage()
                        );
                    }

                    break;

                case "2":

                    if (!hasSelectedArea(
                            selectedArea,
                            hourlyPrices
                    )) {
                        break;
                    }

                    analyzer.showStatistics(
                            hourlyPrices
                    );

                    break;

                case "3":

                    if (!hasSelectedArea(
                            selectedArea,
                            hourlyPrices
                    )) {
                        break;
                    }

                    analyzer.showSortedPrices(
                            hourlyPrices
                    );

                    break;

                case "4":

                    if (!hasSelectedArea(
                            selectedArea,
                            hourlyPrices
                    )) {
                        break;
                    }

                    analyzer.showBestFourHours(
                            hourlyPrices
                    );

                    break;

                case "e":

                    running = false;

                    System.out.println(
                            "Programmet avslutas. Hej då!"
                    );

                    break;

                default:

                    System.out.println(
                            "Felaktigt val. Välj 1, 2, 3, 4 eller e."
                    );

                    break;
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu(
            String selectedArea
    ) {

        System.out.println();
        System.out.println("Elpriser - Analysverktyg");
        System.out.println("=======================");

        System.out.println(
                "1. Välj elområde (SE1, SE2, SE3, SE4)"
        );

        System.out.println(
                "2. Min, Max och Medelpris"
        );

        System.out.println(
                "3. Sortera priser (lägst till högst)"
        );

        System.out.println(
                "4. Bästa laddningstid (4h sammanhängande)"
        );

        System.out.println(
                "e. Avsluta"
        );

        if (selectedArea != null) {

            System.out.println();
            System.out.println(
                    "Valt elområde: " + selectedArea
            );
        }
    }

    private static boolean hasSelectedArea(
            String selectedArea,
            List<HourlyPrice> hourlyPrices
    ) {

        if (selectedArea == null
                || hourlyPrices == null
                || hourlyPrices.isEmpty()) {

            System.out.println(
                    "Du måste först välja elområde med menyval 1."
            );

            return false;
        }

        return true;
    }
}