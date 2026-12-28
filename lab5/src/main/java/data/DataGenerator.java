package data;

import exceptions.StoreException;
import model.Branch;
import model.LaptopCondition;
import model.Laptop;
import model.Rating;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class DataGenerator {
    private static DataGenerator instance;

    private DataGenerator() {
    }

    public static synchronized DataGenerator getInstance() {
        if (instance == null) {
            instance = new DataGenerator();
        }
        return instance;
    }

    public List<Branch> createBranches() throws StoreException {
        Branch krakow = new Branch("Kraków", 8);
        Branch warszawa = new Branch("Warszawa", 5);
        Branch gdansk = new Branch("Gdańsk", 6);
        Branch wroclaw = new Branch("Wrocław", 4);
        Branch poznan = new Branch("Poznań", 3);

        krakow.addLaptop(new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.WORKING, 2018, 1199.0,
                16, "Intel i5-8250U", 85, "PF1ABC23"));
        krakow.addLaptop(new Laptop("Latitude 7490", "Dell", LaptopCondition.IN_TESTING, 2018, 999.0,
                8, "Intel i5-8350U", 70, "DL7490X1"));
        krakow.addLaptop(new Laptop("MacBook Air M1", "Apple", LaptopCondition.WORKING, 2020, 2499.0,
                8, "Apple M1", 92, "C02XYZ01"));
        krakow.addLaptop(new Laptop("EliteBook 840 G5", "HP", LaptopCondition.DAMAGED, 2019, 650.0,
                8, "Intel i7-8550U", 40, "HP840G5Z"));
        krakow.addLaptop(new Laptop("ThinkPad X1 Carbon", "Lenovo", LaptopCondition.WORKING, 2021, 3299.0,
                16, "Intel i7-1165G7", 88, "PFX1C901"));

        warszawa.addLaptop(new Laptop("XPS 13", "Dell", LaptopCondition.WORKING, 2021, 3200.0,
                16, "Intel i7-1185G7", 90, "DLXPS131"));
        warszawa.addLaptop(new Laptop("Yoga 7", "Lenovo", LaptopCondition.IN_REPAIR, 2020, 1800.0,
                8, "AMD Ryzen 5 4500U", 65, "LNYOGA77"));
        warszawa.addLaptop(new Laptop("Pavilion 15", "HP", LaptopCondition.WORKING, 2019, 900.0,
                8, "Intel i5-8265U", 60, "HPPAV150"));
        warszawa.addLaptop(new Laptop("MacBook Pro 14", "Apple", LaptopCondition.WORKING, 2021, 6499.0,
                16, "Apple M1 Pro", 95, "C02MBP14"));

        gdansk.addLaptop(new Laptop("ZenBook 14", "Asus", LaptopCondition.IN_TESTING, 2021, 2000.0,
                16, "AMD Ryzen 7 5700U", 89, "ASZB1401"));
        gdansk.addLaptop(new Laptop("Aspire 5", "Acer", LaptopCondition.WORKING, 2020, 1300.0,
                8, "Intel i5-1035G1", 75, "ACAS5001"));
        gdansk.addLaptop(new Laptop("ROG Strix G15", "Asus", LaptopCondition.DAMAGED, 2020, 2100.0,
                16, "AMD Ryzen 7 4800H", 55, "ASROG150"));

        wroclaw.addLaptop(new Laptop("Surface Laptop 4", "Microsoft", LaptopCondition.WORKING, 2021, 2800.0,
                8, "Intel i5-1135G7", 87, "MSSL4001"));
        wroclaw.addLaptop(new Laptop("IdeaPad 5", "Lenovo", LaptopCondition.IN_REPAIR, 2020, 1400.0,
                8, "AMD Ryzen 5 4600U", 50, "LNIDP501"));
        wroclaw.addLaptop(new Laptop("Swift 3", "Acer", LaptopCondition.WORKING, 2021, 2200.0,
                16, "AMD Ryzen 7 5700U", 91, "ACSW3001"));
        wroclaw.addLaptop(new Laptop("Latitude 5420", "Dell", LaptopCondition.WORKING, 2021, 2600.0,
                16, "Intel i5-1145G7", 93, "DL5420A1"));

        return new ArrayList<>(List.of(krakow, warszawa, gdansk, wroclaw, poznan));
    }

    public List<Rating> createRatings(List<Branch> branches) throws StoreException {
        LocalDateTime now = LocalDateTime.now();
        int[][] scores = {{5, 4, 5}, {3, 4}, {2}, {}, {}};
        String[] comments = {"Świetna obsługa", "", "Długo czekałem, ale OK", "Polecam", "Mały wybór"};
        List<Rating> ratings = new ArrayList<>();
        for (int b = 0; b < branches.size() && b < scores.length; b++) {
            for (int i = 0; i < scores[b].length; i++) {
                ratings.add(new Rating(scores[b][i], branches.get(b), now.minusDays(3L * (i + 1) + b),
                        comments[(b + i) % comments.length]));
            }
        }
        return ratings;
    }
}
