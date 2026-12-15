package com.library.service;

import com.library.model.LibraryItem;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Library {
    private final List<LibraryItem> items = new ArrayList<>();

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }

    public boolean remove(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public boolean update(int id, LibraryItem updated) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                items.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String lower = keyword.toLowerCase();
        return items.stream()
                .filter(item -> item.getTitle().toLowerCase().contains(lower)
                        || item.getCreator().toLowerCase().contains(lower)
                        || item.getType().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public LibraryItem findById(int id) {
        return items.stream()
                .filter(item -> item.getId() == id)
                .findFirst()
                .orElse(null);
    }
}