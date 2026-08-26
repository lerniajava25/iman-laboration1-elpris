import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public class ApiService {

    private static final String BASE_URL =
            "https://www.elprisetjustnu.se/api/v1/prices";

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    public List<PriceEntry> getPrices(
            LocalDate date,
            String area
    ) throws IOException, InterruptedException {

        String normalizedArea =
                area == null
                        ? ""
                        : area.trim().toUpperCase();

        if (!normalizedArea.matches("SE[1-4]")) {
            throw new IllegalArgumentException(
                    "Ogiltigt elområde. Tillåtna värden är SE1, SE2, SE3 och SE4."
            );
        }

        String url = String.format(
                "%s/%d/%02d-%02d_%s.json",
                BASE_URL,
                date.getYear(),
                date.getMonthValue(),
                date.getDayOfMonth(),
                normalizedArea
        );

        System.out.println(
                "Hämtar data från API: " + url
        );

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(15))
                        .GET()
                        .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString(
                                StandardCharsets.UTF_8
                        )
                );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "API-anropet misslyckades. HTTP-status: "
                            + response.statusCode()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<PriceEntry>>() {
                }
        );
    }
}