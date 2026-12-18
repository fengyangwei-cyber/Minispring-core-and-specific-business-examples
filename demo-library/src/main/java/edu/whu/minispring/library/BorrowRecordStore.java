package edu.whu.minispring.library;

import java.util.ArrayList;
import java.util.List;

/** In-memory borrow record store. */
public final class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    public void add(BorrowRecord record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }
}
