package storage;

import model.Result;

import java.util.ArrayList;
import java.util.List;

/** Keeps previous results in memory while the server is running. */
public class ResultStorage {

    private final List<Result> results = new ArrayList<>();

    public void add(Result result) {
        results.add(0, result); // newest first
    }

    /** {"results":[{...},{...}]} */
    public String toJson() {
        List<String> items = new ArrayList<>();
        for (Result result : results) {
            items.add(result.toJson());
        }
        return "{\"results\":[" + String.join(",", items) + "]}";
    }
}
