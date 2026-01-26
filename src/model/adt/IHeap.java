package model.adt;

import java.util.Map;

public interface IHeap<K, V> {
    V get(K key);
    void put(K key, V value);
    boolean containsKey(K key);
    void update(K key, V value);
    Map<K, V> getContent();
    void setContent(Map<K, V> newMap);
    int allocate(V value);
}
