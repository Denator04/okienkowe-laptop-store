package ui;

import model.Branch;
import model.ContactRequest;
import model.Laptop;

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
                new Column<>("Wartość [zł]", String.class, b -> String.format("%.2f", b.totalValue()))
        );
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
                new Column<>("Data", String.class, r -> r.createdAt().format(DATE)),
                new Column<>("Klient", String.class, ContactRequest::customer),
                new Column<>("Kontakt", String.class, ContactRequest::contact),
                new Column<>("Oddział", String.class, ContactRequest::branchName),
                new Column<>("Laptop", String.class,
                        r -> r.laptop().getBrand() + " " + r.laptop().getModel()),
                new Column<>("Wiadomość", String.class, ContactRequest::message)
        );
    }
}
