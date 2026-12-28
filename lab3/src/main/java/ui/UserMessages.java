package ui;

import exceptions.StoreException;

public interface UserMessages {
    void error(String title, String message);

    void info(String message);

    boolean confirm(String question);

    default void error(StoreException e) {
        error(e.getClass().getSimpleName(), e.getMessage());
    }
}
