package com.university.pbt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SortedList<T extends Comparable<T>> {
    private final List<T> data = new ArrayList<>();

    public void add(T element) {
        int pos = Collections.binarySearch(data, element);
        if (pos < 0) pos = -(pos + 1);
        data.add(pos, element);
    }

    public void addAll(List<T> elements) {
        elements.forEach(this::add);
    }

    public List<T> toList() {
        return Collections.unmodifiableList(data);
    }

    public int size() { return data.size(); }
    public boolean isEmpty() { return data.isEmpty(); }

    public boolean isSorted() {
        for (int i = 0; i < data.size() - 1; i++) {
            if (data.get(i).compareTo(data.get(i + 1)) > 0) return false;
        }
        return true;
    }
}