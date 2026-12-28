package io;

import exceptions.DataFileException;
import model.Laptop;
import model.LaptopCondition;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvMapperTest {
    private final CsvMapper<Laptop> mapper = new CsvMapper<>(Laptop.class);

    @Test
    void headerComesFromAnnotationsInOrder() {
        assertEquals(List.of("marka", "model", "stan", "rok", "cena", "ram_gb", "procesor", "bateria", "nr_seryjny"),
                mapper.header());
    }

    @Test
    void escapeFollowsRfc4180() {
        assertEquals("ThinkPad", CsvMapper.escape("ThinkPad"));
        assertEquals("\"Yoga 7, 14\"\"\"", CsvMapper.escape("Yoga 7, 14\""));
        assertEquals("\"a\nb\"", CsvMapper.escape("a\nb"));
        assertEquals("\" spacja\"", CsvMapper.escape(" spacja"));
        assertEquals("", CsvMapper.escape(""));
    }

    @Test
    void writeAndReadBackWithCommasAndQuotes() throws Exception {
        Laptop tricky = new Laptop("Model \"Pro\", 14\"", "Dell", LaptopCondition.IN_REPAIR, 2020, 1234.5,
                16, "Intel i7, 4 rdzenie", 77, "S/N 1");
        Laptop simple = new Laptop("Air", "Apple", LaptopCondition.WORKING, 2021, 999, 8, null, 90, "A1");
        StringWriter out = new StringWriter();
        mapper.write(List.of(tricky, simple), out);

        String csv = out.toString();
        assertTrue(csv.startsWith("marka,model,stan,rok,cena,ram_gb,procesor,bateria,nr_seryjny\r\n"));
        assertTrue(csv.contains("\"Model \"\"Pro\"\", 14\"\"\""));

        List<Laptop> read = mapper.read(new StringReader(csv));
        assertEquals(2, read.size());
        Laptop t = read.get(0);
        assertEquals("Model \"Pro\", 14\"", t.getModel());
        assertEquals("Intel i7, 4 rdzenie", t.getProcessor());
        assertEquals(LaptopCondition.IN_REPAIR, t.getCondition());
        assertEquals(1234.5, t.getPrice());
        assertEquals(77, t.getBatteryHealth());
        assertNull(read.get(1).getProcessor(), "puste pole -> null");
        assertNull(t.getId(), "id nie jest eksportowane");
    }

    @Test
    void readAcceptsAnyColumnOrderPolishConditionAndMultilineField() throws Exception {
        String csv = "model,marka,rok,cena,stan,ram_gb,procesor,bateria,nr_seryjny\n"
                + "\"Linia1\nLinia2\",HP,2019,\"1500,5\",Uszkodzony,8,i5,60,X\n";
        Laptop l = mapper.read(new StringReader(csv)).get(0);
        assertEquals("Linia1\nLinia2", l.getModel());
        assertEquals("HP", l.getBrand());
        assertEquals(1500.5, l.getPrice());
        assertEquals(LaptopCondition.DAMAGED, l.getCondition());
    }

    @Test
    void badFilesThrowDataFileException() {
        assertThrows(DataFileException.class, () -> mapper.read(new StringReader("")));
        assertThrows(DataFileException.class, () -> mapper.read(new StringReader("marka,model\nA,B\n")));
        String header = String.join(",", mapper.header()) + "\n";
        assertThrows(DataFileException.class,
                () -> mapper.read(new StringReader(header + "Dell,XPS,WORKING,dwa tysiące,1,8,i7,90,S\n")));
        assertThrows(DataFileException.class,
                () -> mapper.read(new StringReader(header + "Dell,XPS,ZEPSUTY,2020,1,8,i7,90,S\n")));
    }

    @Test
    void classWithoutAnnotationsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CsvMapper<>(String.class));
    }

    @Test
    void annotationIsVisibleThroughReflection() throws Exception {
        CsvColumn column = Laptop.class.getDeclaredField("price").getAnnotation(CsvColumn.class);
        assertNotNull(column, "RetentionPolicy.RUNTIME");
        assertEquals("cena", column.name());
        assertNull(Laptop.class.getDeclaredField("id").getAnnotation(CsvColumn.class));
    }
}
