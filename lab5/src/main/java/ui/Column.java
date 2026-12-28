package ui;

import java.util.function.Function;

public record Column<T>(String name, Class<?> type, Function<T, Object> getter) {
}
