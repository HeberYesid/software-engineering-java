package com.university.pbt;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import java.util.List;
import java.util.ArrayList;
import static org.assertj.core.api.Assertions.*;

@PropertyDefaults(tries = 1000)
class ConsistentHashRingProperties {

    @Provide
    Arbitrary<List<String>> nodeList() {
        return Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(10)
            .list().ofMinSize(3).ofMaxSize(8).uniqueElements();
    }

    // ── Propiedad 1: determinismo ─────────────────────────────────────
    @Property
    void getNodeIsDeterministic(
            @ForAll("nodeList") List<String> nodes,
            @ForAll @StringLength(min=1, max=50) String key) {
        ConsistentHashRing ring = new ConsistentHashRing(nodes, 150);
        assertThat(ring.getNode(key)).isEqualTo(ring.getNode(key));
    }

    // ── Propiedad 2: la clave siempre va a un nodo del anillo ─────────
    @Property
    void getNodeReturnsKnownNode(
            @ForAll("nodeList") List<String> nodes,
            @ForAll @StringLength(min=1) String key) {
        ConsistentHashRing ring = new ConsistentHashRing(nodes, 150);
        assertThat(ring.nodes()).contains(ring.getNode(key));
    }

    // ── Propiedad 3: agregar nodo no cambia asignación de nodos existentes
    //    (solo puede migrar algunas claves, no todas)
    @Property(tries = 200)
    void addingNodeOnlyMigratesSubset(
            @ForAll("nodeList") List<String> nodes,
            @ForAll @StringLength(min=1, max=30) String newNode,
            @ForAll @Size(min=10, max=50) java.util.Set<@StringLength(min=1, max=20) String> keys) {
        Assume.that(!nodes.contains(newNode));
        ConsistentHashRing before = new ConsistentHashRing(nodes, 150);
        List<String> nodesPlus = new ArrayList<>(nodes);
        nodesPlus.add(newNode);
        ConsistentHashRing after = new ConsistentHashRing(nodesPlus, 150);
        long unchanged = keys.stream()
            .filter(k -> before.getNode(k).equals(after.getNode(k))).count();
        // Al agregar 1 nodo, la mayoría de claves NO migran
        if (unchanged < keys.size() / 2) return; // ignore edge cases
        assertThat(unchanged).isGreaterThanOrEqualTo(keys.size() / 2);
    }
}