package com.university.pbt;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@PropertyDefaults(tries = 1000)
class SortedListProperties {

    // ── Propiedad 1: invariante de orden ─────────────────────────────
    @Property
    void alwaysSorted(@ForAll List<@IntRange(min= -1000, max=1000) Integer> elements) {
        SortedList<Integer> list = new SortedList<>();
        list.addAll(elements);
        assertThat(list.isSorted()).isTrue();
    }

    // ── Propiedad 2: preserva todos los elementos ────────────────────
    @Property
    void preservesAllElements(@ForAll List<Integer> elements) {
        SortedList<Integer> list = new SortedList<>();
        list.addAll(elements);
        assertThat(list.toList()).containsExactlyInAnyOrderElementsOf(elements);
    }

    // ── Propiedad 3: tamaño igual al input ───────────────────────────
    @Property
    void sizeMatchesInput(@ForAll List<Integer> elements) {
        SortedList<Integer> list = new SortedList<>();
        list.addAll(elements);
        assertThat(list.size()).isEqualTo(elements.size());
    }

    // ── Propiedad 4: idempotencia del orden ──────────────────────────
    @Property
    void addingAlreadySortedGivesSameResult(@ForAll List<Integer> elements) {
        SortedList<Integer> list1 = new SortedList<>();
        list1.addAll(elements);
        SortedList<Integer> list2 = new SortedList<>();
        list2.addAll(list1.toList()); // agregar ya -ordenado
        assertThat(list2.toList()).isEqualTo(list1.toList());
    }
}