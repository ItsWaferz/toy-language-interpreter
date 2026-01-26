package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;
import model.types.IntType;
import model.types.RefType;
import model.values.IValue;
import model.values.RefValue;

public class ReadHeap implements IExp{
    IExp exp;

    public ReadHeap(IExp exp) {
        this.exp = exp;
    }

    @Override
    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) throws MyException {
        IValue value = this.exp.eval(table, heap);

        if(!(value instanceof RefValue))
            throw new MyException("Type mismatch: cannot read from non-reference");

        int address = ((RefValue) value).getAddress();

        if(!heap.containsKey(address))
            throw new MyException("Cannot read from non-allocated location");

        return heap.get(address);
    }

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType type = this.exp.typecheck(typeEnv);
        if(type instanceof RefType)
            return ((RefType) type).getInner();
        else throw new MyException("ReadHeap expects a reference");
    }

    @Override
    public String toString() {
        return "ReadHeap(" + this.exp.toString() + ")";
    }
}
