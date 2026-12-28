package io;

import exceptions.DataFileException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvMapper<T> {
    public static final char SEPARATOR = ',';

    private final Class<T> type;
    private final List<Field> fields = new ArrayList<>();

    public CsvMapper(Class<T> type) {
        this.type = type;
        for (Field field : type.getDeclaredFields()) {
            if (field.isAnnotationPresent(CsvColumn.class)) {
                field.setAccessible(true);
                fields.add(field);
            }
        }
        fields.sort(Comparator.comparingInt(f -> f.getAnnotation(CsvColumn.class).order()));
        if (fields.isEmpty()) {
            throw new IllegalArgumentException("Klasa " + type.getSimpleName() + " nie ma pól @CsvColumn");
        }
    }

    public List<String> header() {
        List<String> names = new ArrayList<>();
        for (Field f : fields) {
            names.add(f.getAnnotation(CsvColumn.class).name());
        }
        return names;
    }

    public void write(List<T> items, Writer out) throws DataFileException {
        try {
            writeLine(out, header());
            for (T item : items) {
                List<String> values = new ArrayList<>();
                for (Field f : fields) {
                    Object value = f.get(item);
                    values.add(value == null ? "" : toText(value));
                }
                writeLine(out, values);
            }
            out.flush();
        } catch (IOException | IllegalAccessException e) {
            throw new DataFileException("Nie udało się zapisać CSV: " + e.getMessage(), e);
        }
    }

    public void writeFile(List<T> items, Path file) throws DataFileException {
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            write(items, out);
        } catch (IOException e) {
            throw new DataFileException("Nie można zapisać pliku " + file + ": " + e.getMessage(), e);
        }
    }

    private static String toText(Object value) {
        if (value instanceof Enum<?> e) {
            return e.name();
        }
        return String.valueOf(value);
    }

    private static void writeLine(Writer out, List<String> values) throws IOException {
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                out.write(SEPARATOR);
            }
            out.write(escape(values.get(i)));
        }
        out.write("\r\n");
    }

    public static String escape(String value) {
        boolean needsQuotes = value.indexOf(SEPARATOR) >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0
                || (!value.isEmpty() && (value.charAt(0) == ' ' || value.charAt(value.length() - 1) == ' '));
        if (!needsQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }

    public List<T> read(Reader in) throws DataFileException {
        List<List<String>> records;
        try {
            records = parse(new BufferedReader(in));
        } catch (IOException e) {
            throw new DataFileException("Nie udało się odczytać CSV: " + e.getMessage(), e);
        }
        if (records.isEmpty()) {
            throw new DataFileException("Plik CSV jest pusty");
        }

        List<String> header = records.get(0);
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            index.put(header.get(i).trim().replace("﻿", "").toLowerCase(), i);
        }
        for (String name : header()) {
            if (!index.containsKey(name.toLowerCase())) {
                throw new DataFileException("Brak kolumny \"" + name + "\" w nagłówku CSV");
            }
        }

        List<T> result = new ArrayList<>();
        for (int r = 1; r < records.size(); r++) {
            List<String> record = records.get(r);
            if (record.size() == 1 && record.get(0).isBlank()) {
                continue;
            }
            result.add(toObject(record, index, r + 1));
        }
        return result;
    }

    public List<T> readFile(Path file) throws DataFileException {
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return read(in);
        } catch (IOException e) {
            throw new DataFileException("Nie można odczytać pliku " + file + ": " + e.getMessage(), e);
        }
    }

    private T toObject(List<String> record, Map<String, Integer> index, int lineNo) throws DataFileException {
        try {
            Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            T object = constructor.newInstance();
            for (Field f : fields) {
                String name = f.getAnnotation(CsvColumn.class).name().toLowerCase();
                int i = index.get(name);
                String text = i < record.size() ? record.get(i) : "";
                f.set(object, fromText(text, f.getType()));
            }
            return object;
        } catch (NumberFormatException e) {
            throw new DataFileException("Linia " + lineNo + ": niepoprawna liczba (" + e.getMessage() + ")", e);
        } catch (IllegalArgumentException e) {
            throw new DataFileException("Linia " + lineNo + ": " + e.getMessage(), e);
        } catch (ReflectiveOperationException e) {
            throw new DataFileException("Nie można utworzyć obiektu " + type.getSimpleName() + ": " + e, e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object fromText(String text, Class<?> target) {
        String t = text.trim();
        if (target == String.class) {
            return t.isEmpty() ? null : t;
        }
        if (target == int.class || target == Integer.class) {
            return t.isEmpty() ? 0 : Integer.parseInt(t);
        }
        if (target == long.class || target == Long.class) {
            return t.isEmpty() ? 0L : Long.parseLong(t);
        }
        if (target == double.class || target == Double.class) {
            return t.isEmpty() ? 0.0 : Double.parseDouble(t.replace(',', '.'));
        }
        if (target.isEnum()) {
            for (Object constant : target.getEnumConstants()) {
                Enum e = (Enum) constant;
                if (e.name().equalsIgnoreCase(t) || e.toString().equalsIgnoreCase(t)) {
                    return e;
                }
            }
            throw new IllegalArgumentException("nieznana wartość \"" + t + "\" dla " + target.getSimpleName());
        }
        throw new IllegalArgumentException("nieobsługiwany typ pola: " + target.getSimpleName());
    }

    static List<List<String>> parse(BufferedReader in) throws IOException {
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean any = false;
        int c;
        while ((c = in.read()) != -1) {
            any = true;
            char ch = (char) c;
            if (inQuotes) {
                if (ch == '"') {
                    in.mark(1);
                    int next = in.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        inQuotes = false;
                        if (next != -1) {
                            in.reset();
                        }
                    }
                } else {
                    field.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == SEPARATOR) {
                record.add(field.toString());
                field.setLength(0);
            } else if (ch == '\r') {
            } else if (ch == '\n') {
                record.add(field.toString());
                field.setLength(0);
                records.add(record);
                record = new ArrayList<>();
                any = false;
            } else {
                field.append(ch);
            }
        }
        if (any || !record.isEmpty() || field.length() > 0) {
            record.add(field.toString());
            records.add(record);
        }
        return records;
    }
}
