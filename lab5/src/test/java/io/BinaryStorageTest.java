package io;

import exceptions.DataFileException;
import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BinaryStorageTest {
    @TempDir
    Path dir;

    @Test
    void saveAndLoadRestoresBranchesAndLaptops() throws Exception {
        Branch krakow = new Branch("Kraków", 3);
        Laptop mac = new Laptop("MacBook", "Apple", LaptopCondition.WORKING, 2020, 3000, 8, "M1", 90, "C1");
        krakow.addLaptop(mac);
        krakow.setRatingStats(4, 4.5);
        Branch empty = new Branch("Pusty", 1);
        Path file = dir.resolve("sklep.bin");

        BinaryStorage.save(List.of(krakow, empty), file);
        StoreSnapshot snapshot = BinaryStorage.load(file);

        assertNotNull(snapshot.savedAt());
        assertEquals(List.of(krakow, empty), snapshot.branches());
        Branch loaded = snapshot.branches().get(0);
        assertNotSame(krakow, loaded, "nowy obiekt odtworzony z bajtów");
        assertEquals(3, loaded.getMaxCapacity());
        assertEquals(1, loaded.getLaptopCount());
        Laptop loadedMac = loaded.getLaptopList().get(0);
        assertEquals(mac, loadedMac);
        assertEquals("M1", loadedMac.getProcessor());
        assertSame(loaded, loadedMac.getBranch(), "relacja dwustronna odtworzona w readObject");
        assertNull(loaded.getId(), "id z bazy nie jest zapisywane");
        assertEquals(0, loaded.getRatingCount(), "pola @Transient nie są zapisywane");
    }

    @Test
    void wrongFileThrows() throws Exception {
        Path text = dir.resolve("tekst.bin");
        Files.writeString(text, "to nie jest serializacja");
        assertThrows(DataFileException.class, () -> BinaryStorage.load(text));
        assertThrows(DataFileException.class, () -> BinaryStorage.load(dir.resolve("brak.bin")));
        assertThrows(DataFileException.class, () -> BinaryStorage.save(List.of(), dir.resolve("x/y/z.bin")));
    }
}
