package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;
import model.values.IValue;

public class ValueExpression implements IExp{
    IValue value;

    public ValueExpression(IValue value){
        this.value = value;
    }

    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) {return this.value;}

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        return this.value.getType();
    }

    public String toString(){
        return this.value.toString();
    }
}