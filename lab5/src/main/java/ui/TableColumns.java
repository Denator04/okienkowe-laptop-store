package ui;

import model.Branch;
import model.ConditionStat;
import model.ContactRequest;
import model.Laptop;
import model.Rating;

import java.time.format.DateTimeFormatter;
import java.util.List;

public final class TableColumns {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private TableColumns() {
    }

    public static List<Column<Branch>> branches() {
        return List.of(
                new Column<>("Oddział", String.class, Branch::getBranchName),
                new Column<>("Laptopy", Integer.class, Branch::getLaptopCount),
                new Column<>("Pojemność", Integer.class, Branch::getMaxCapacity),
                new Column<>("Zapełnienie", String.class, b -> String.format("%.1f%%", b.fillPercent())),
                new Column<>("Wartość [zł]", String.class, b -> String.format("%.2f", b.totalValue())),

                new Column<>("Oceny", Long.class, Branch::getRatingCount),
                new Column<>("Średnia ocen", String.class, b -> formatAverage(b.getRatingAverage()))
        );
    }

    public static String formatAverage(Double average) {
        return average == null ? "–" : String.format("%.2f", average);
    }

    public static List<Column<Laptop>> laptops() {
        return List.of(
                new Column<>("Marka", String.class, Laptop::getBrand),
                new Column<>("Model", String.class, Laptop::getModel),
                new Column<>("Stan", String.class, l -> l.getCondition().toString()),
                new Column<>("Rok", Integer.class, Laptop::getYear),
                new Column<>("Cena [zł]", String.class, l -> String.format("%.2f", l.getPrice())),
                new Column<>("RAM [GB]", Integer.class, Laptop::getRamGb),
                new Column<>("Procesor", String.class, Laptop::getProcessor),
                new Column<>("Bateria", String.class, l -> l.getBatteryHealth() + "%"),
                new Column<>("S/N", String.class, Laptop::getSerialNumber)
        );
    }

    public static List<Column<ContactRequest>> contactRequests() {
        return List.of(
                new Column<>("Data", String.class, r -> r.getCreatedAt().format(DATE)),
                new Column<>("Klient", String.class, ContactRequest::getCustomer),
                new Column<>("Kontakt", String.class, ContactRequest::getContact),
                new Column<>("Oddział", String.class, ContactRequest::getBranchName),
                new Column<>("Laptop", String.class,
                        r -> r.getLaptop().getBrand() + " " + r.getLaptop().getModel()),
                new Column<>("Wiadomość", String.class, ContactRequest::getMessage)
        );
    }

    public static List<Column<Rating>> ratings() {
        return List.of(
                new Column<>("Data", String.class, r -> r.getCreatedAt().format(DATE)),
                new Column<>("Ocena", Integer.class, Rating::getScore),
                new Column<>("Komentarz", String.class, Rating::getComment)
        );
    }

    public static List<Column<ConditionStat>> conditionStats() {
        return List.of(
                new Column<>("Stan", String.class, s -> s.condition().toString()),
                new Column<>("Liczba", Long.class, ConditionStat::count),
                new Column<>("Średnia cena [zł]", String.class, s -> String.format("%.2f", s.averagePrice()))
        );
    }
}
