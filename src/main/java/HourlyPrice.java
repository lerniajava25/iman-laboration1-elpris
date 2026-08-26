import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class HourlyPrice {

    private final OffsetDateTime start;
    private final double sekPerKWh;

    public HourlyPrice(OffsetDateTime start, double sekPerKWh) {
        this.start = start;
        this.sekPerKWh = sekPerKWh;
    }

    public OffsetDateTime getStart() {
        return start;
    }

    public double getSekPerKWh() {
        return sekPerKWh;
    }

    public double getOrePerKWh() {
        return sekPerKWh * 100.0;
    }

    public String getTimeLabel() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("HH:mm");

        return start.format(formatter)
                + "-"
                + start.plusHours(1).format(formatter);
    }
}