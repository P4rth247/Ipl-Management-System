package com.ipl.interfaces;

import java.util.List;

/**
 * Generic search contract implemented by managers/repositories.
 *
 * @param <T> the domain entity type being searched
 */
public interface Searchable<T> {
    /**
     * Searches entities matching a case-insensitive text query.
     */
    List<T> search(String query);
}
