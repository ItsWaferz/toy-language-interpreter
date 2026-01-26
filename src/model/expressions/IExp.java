package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;
import model.values.IValue;

public interface IExp {
    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) throws MyException;
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException;
}
