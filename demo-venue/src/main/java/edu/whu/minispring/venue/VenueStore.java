package edu.whu.minispring.venue;

import java.util.ArrayList;
import java.util.List;

/** In-memory venue record boundary. */
public class VenueStore {

    private final List<String> records = new ArrayList<>();

    public void save(String record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }

    /** Returns an immutable snapshot of the saved records in insertion order. */
    public List<String> records() {
        return List.copyOf(records);
    }
}
