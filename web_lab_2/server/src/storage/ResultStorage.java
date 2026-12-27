package storage;

import model.Result;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps previous results in memory and in a text file,
 * so they are not lost when the server is restarted.
 */
public class ResultStorage {

    private final List<Result> results = new ArrayList<>();
    private final Path file;

    public ResultStorage(String fileName) {
        this.file = Path.of(fileName);
        load();
    }

    public void add(Result result) {
        results.add(0, result); // newest first
        save(result);
    }

    /** {"results":[{...},{...}]} */
    public String toJson() {
        List<String> items = new ArrayList<>();
        for (Result result : results) {
            items.add(result.toJson());
        }
        return "{\"results\":[" + String.join(",", items) + "]}";
    }

    /** Reads the file when the server starts. */
    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank()) {
                    results.add(0, Result.fromLine(line)); // file is oldest first
                }
            }
        } catch (IOException | RuntimeException e) {
            results.clear(); // broken file: start with an empty history
        }
    }

    /** Adds one line to the end of the file. */
    private void save(Result result) {
        try {
            Files.writeString(file, result.toLine() + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // the result stays in memory even if the file cannot be written
        }
    }
}
