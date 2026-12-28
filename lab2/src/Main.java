import java.util.List;

public class Main {
    public static void main(String[] args) {
        StoreManager manager = new StoreManager();
        manager.addBranch("Kraków", 5);
        manager.addBranch("Warszawa", 2);
        manager.addBranch("Gdańsk", 3);
        manager.addBranch("Kraków", 10);

        Branch krakow = manager.getBranch("Kraków");
        Branch warszawa = manager.getBranch("Warszawa");

        Laptop t480 = new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.WORKING, 2018, 1199.0,
                16, "Intel i5-8250U", 85, "PF1ABC23");
        Laptop lat = new Laptop("Latitude 7490", "Dell", LaptopCondition.IN_TESTING, 2018, 999.0,
                8, "Intel i5-8350U", 70, "DL7490X1");
        Laptop mac = new Laptop("MacBook Air M1", "Apple", LaptopCondition.WORKING, 2020, 2499.0,
                8, "Apple M1", 92, "C02XYZ01");
        Laptop hp = new Laptop("EliteBook 840 G5", "HP", LaptopCondition.DAMAGED, 2019, 650.0,
                8, "Intel i7-8550U", 40, "HP840G5Z");

        System.out.println("--- addLaptop ---");
        krakow.addLaptop(t480);
        krakow.addLaptop(lat);
        krakow.addLaptop(mac);
        krakow.addLaptop(hp);
        krakow.addLaptop(new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.WORKING, 2018, 1100.0));

        warszawa.addLaptop(new Laptop("XPS 13", "Dell", LaptopCondition.WORKING, 2021, 3200.0));
        warszawa.addLaptop(new Laptop("Yoga 7", "Lenovo", LaptopCondition.IN_REPAIR, 2020, 1800.0));
        warszawa.addLaptop(new Laptop("Pavilion 15", "HP", LaptopCondition.WORKING, 2019, 900.0));

        System.out.println("\n--- summary ---");
        krakow.summary();

        System.out.println("\n--- finishTesting ---");
        manager.getBranch("Gdańsk").addLaptop(new Laptop("ZenBook 14", "Asus", LaptopCondition.IN_TESTING, 2021, 2000.0));
        List<Laptop> updated = manager.finishTesting();
        System.out.println("Poprawione laptopy (" + updated.size() + "):");
        for (Laptop l : updated) {
            l.print();
        }

        System.out.println("\n--- changeCondition / changeYear ---");
        krakow.changeCondition(lat, LaptopCondition.WORKING);
        krakow.changeYear(hp, 2018);
        lat.print();
        hp.print();

        System.out.println("\n--- countByCondition ---");
        System.out.println("Sprawne: " + krakow.countByCondition(LaptopCondition.WORKING));
        System.out.println("Uszkodzone: " + krakow.countByCondition(LaptopCondition.DAMAGED));

        System.out.println("\n--- sortByName ---");
        for (Laptop l : krakow.sortByName()) {
            System.out.println(l.getModel());
        }

        System.out.println("\n--- sortByPrice ---");
        for (Laptop l : krakow.sortByPrice()) {
            System.out.println(l.getModel() + " - " + l.getPrice());
        }

        System.out.println("\n--- search ---");
        Laptop found = krakow.search("MacBook Air M1");
        System.out.println(found != null ? "Znaleziono: " + found : "Nie znaleziono");
        System.out.println(krakow.search("Nie ma takiego") == null ? "Nie znaleziono" : "?");

        System.out.println("\n--- searchPartial ---");
        List<Laptop> partial = krakow.searchPartial("think");
        for (Laptop l : partial) {
            System.out.println(l.getModel());
        }

        System.out.println("\n--- max ---");
        System.out.println("Najdroższy: " + krakow.max().getModel());

        System.out.println("\n--- totalValue ---");
        System.out.println("Wartość Kraków: " + krakow.totalValue() + " zł");
        System.out.println("Wartość sieci: " + manager.totalValue() + " zł");

        System.out.println("\n--- transferLaptop ---");
        manager.transferLaptop(mac, "Kraków", "Gdańsk");
        manager.getBranch("Gdańsk").summary();

        System.out.println("\n--- sellLaptop / removeLaptop ---");
        krakow.sellLaptop(t480);
        krakow.removeLaptop(hp);
        krakow.summary();

        System.out.println("\n--- findEmpty ---");
        manager.addBranch("Poznań", 4);
        for (Branch b : manager.findEmpty()) {
            System.out.println("Pusty oddział: " + b.getBranchName());
        }

        System.out.println("\n--- StoreManager.summary ---");
        manager.summary();

        System.out.println("\n--- removeBranch ---");
        manager.removeBranch("Poznań");
        manager.removeBranch("Łódź");
        manager.summary();
    }
}
