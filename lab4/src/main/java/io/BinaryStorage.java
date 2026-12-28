package io;

import exceptions.DataFileException;
import model.Branch;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class BinaryStorage {
    private BinaryStorage() {
    }

    public static void save(List<Branch> branches, Path file) throws DataFileException {
        StoreSnapshot snapshot = new StoreSnapshot(LocalDateTime.now(), new ArrayList<>(branches));
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeObject(snapshot);
        } catch (IOException e) {
            throw new DataFileException("Nie można zapisać pliku " + file + ": " + e.getMessage(), e);
        }
    }

    public static StoreSnapshot load(Path file) throws DataFileException {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            Object object = in.readObject();
            if (!(object instanceof StoreSnapshot snapshot)) {
                throw new DataFileException("Plik " + file + " nie zawiera zapisanego stanu sklepu");
            }
            return snapshot;
        } catch (InvalidClassException e) {
            throw new DataFileException("Plik zapisany przez inną wersję programu: " + e.getMessage(), e);
        } catch (StreamCorruptedException e) {
            throw new DataFileException("To nie jest plik zapisu stanu (uszkodzony lub inny format)", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataFileException("Nie można odczytać pliku " + file + ": " + e.getMessage(), e);
        }
    }
}
