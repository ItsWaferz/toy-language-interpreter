package model.values;

import model.types.IType;
import model.types.IntType;

public class IntValue implements IValue{
    private int value;

    public IntValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public IType getType() {
        return new IntType();
    }

    @Override
    public String toString() {
        return String.valueOf(this.value);
    }
}
