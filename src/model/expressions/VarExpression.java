package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;
import model.values.IValue;

public class VarExpression implements IExp{
    String id;

    public VarExpression(String id){
        this.id = id;
    }

    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) {
        return table.get(this.id);
    }

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        return typeEnv.get(this.id);
    }

    public String toString(){
        return this.id;
    }
}
