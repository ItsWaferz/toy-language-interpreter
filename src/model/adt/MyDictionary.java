package model.adt;

import model.types.IType;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map;

    public MyDictionary() {
        this.map = new HashMap<>();
    }

    @Override
    public void put(K key, V value) {
        this.map.put(key, value);
    }

    @Override
    public V get(K key) {
        return map.get(key);
    }

    @Override
    public boolean isDefined(K key) {
        return this.map.containsKey(key);
    }

    @Override
    public String toString() {
        String res = "";
        for(K key: this.map.keySet()) {
            res += key + " -> ";
            if(this.map.get(key) instanceof BufferedReader) {
                BufferedReader reader = (BufferedReader) this.map.get(key);
                try {
                    reader.mark(100);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                try {
                    String line = reader.readLine();
                    while(line != null) {
                        res += line + " ";
                        line = reader.readLine();
                    }
                    reader.reset();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            else {
                res += this.map.get(key) + "\n";
            }
        }
        return res;
    }

    @Override
    public void remove(K key) {
        map.remove(key);
    }

    @Override
    public Map<K, V> getContent() {
        return map;
    }

    @Override
    public MyDictionary<K, V> clone() {
        MyDictionary<K, V> newDict = new MyDictionary<>();
        for(K key: this.map.keySet()) {
            newDict.put(key, this.map.get(key));
        }
        return newDict;
    }
}
