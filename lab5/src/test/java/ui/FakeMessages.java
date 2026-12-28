package ui;

import java.util.ArrayList;
import java.util.List;

public class FakeMessages implements UserMessages {
    public final List<String> errors = new ArrayList<>();
    public final List<String> infos = new ArrayList<>();
    public String lastErrorTitle;
    public String lastError;
    public boolean confirmAnswer = true;

    @Override
    public void error(String title, String message) {
        lastErrorTitle = title;
        lastError = message;
        errors.add(message);
    }

    @Override
    public void info(String message) {
        infos.add(message);
    }

    @Override
    public boolean confirm(String question) {
        return confirmAnswer;
    }
}
