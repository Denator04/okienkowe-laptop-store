package rest.dto;

import io.CsvColumn;

public record BranchCsvRow(
        @CsvColumn(name = "id", order = 1) Long id,
        @CsvColumn(name = "oddzial", order = 2) String name,
        @CsvColumn(name = "pojemnosc", order = 3) int maxCapacity,
        @CsvColumn(name = "laptopy", order = 4) int laptopCount,
        @CsvColumn(name = "zapelnienie_proc", order = 5) double fillPercent,
        @CsvColumn(name = "wartosc_zl", order = 6) double totalValue,
        @CsvColumn(name = "min_cena", order = 7) Double minPrice,
        @CsvColumn(name = "max_cena", order = 8) Double maxPrice) {
}
