package model.adt;

import model.values.IValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MyHeap implements IHeap<Integer, IValue>{
    private Map<Integer, IValue> heap;
    private int nextFreeAddress;

    public MyHeap() {
        this.heap = new HashMap<>();
        this.nextFreeAddress = 1;
    }

    @Override
    public IValue get(Integer key) {
        return this.heap.get(key);
    }

    @Override
    public void put(Integer key, IValue value) {
        this.heap.put(key, value);
    }

    @Override
    public boolean containsKey(Integer key) {
        return this.heap.containsKey(key);
    }

    @Override
    public void update(Integer key, IValue value) {
        this.heap.put(key, value);
    }

    @Override
    public Map<Integer, IValue> getContent() {
        return this.heap;
    }

    @Override
    public void setContent(Map<Integer, IValue> newMap) {
        this.heap = newMap;
    }

    @Override
    public int allocate(IValue value) {
        this.heap.put(nextFreeAddress, value);
        return nextFreeAddress++;
    }

    @Override
    public String toString() {
        String res = "";
        for(Integer key: this.heap.keySet()) {
            res += key + " -> ";
            if(this.heap.get(key) instanceof BufferedReader) {
                BufferedReader reader = (BufferedReader) this.heap.get(key);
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
                res += this.heap.get(key) + "\n";
            }
        }
        return res;
    }

}
