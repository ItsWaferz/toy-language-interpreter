package model.adt;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {
    private final ArrayList<T> list;
    public MyList() {
        this.list = new ArrayList<>();
    }

    @Override
    public void add(T value) {
        this.list.add(value);
    }

    @Override
    public List<T> getList() {
        return list;
    }

    @Override
    public String toString() {
        return this.list.toString() + "\n";
    }
}
