package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.types.RefType;
import model.values.IValue;
import model.values.RefValue;

public class WriteHeap implements IStmt {
    private String varName;
    private IExp exp;

    public WriteHeap(String varName, IExp exp) {
        this.varName = varName;
        this.exp = exp;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        IHeap<Integer, IValue> heap = state.getHeap();

        if (!symTable.isDefined(varName))
            throw new MyException("Variable " + varName + " not declared!");

        IValue varValue = symTable.get(varName);
        if (!(varValue instanceof RefValue))
            throw new MyException("wH: variable " + varName + " is not a RefValue!");

        RefValue ref = (RefValue) varValue;
        int address = ref.getAddress();
        if (!heap.containsKey(address))
            throw new MyException("wH: invalid heap address " + address);

        IValue newValue = exp.eval(symTable, heap);

        if (!newValue.getType().equals(ref.getLocationType()))
            throw new MyException("wH: type mismatch. Expected " +
                    ref.getLocationType() + " but got " + newValue.getType());

        heap.update(address, newValue);

        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType expType = exp.typecheck(typeEnv);
        IType varType = typeEnv.get(varName);
        if(varType.equals(new RefType(expType)))
            return typeEnv;
        else throw new MyException ("WriteHeap: right hand side and left hand side have different types");

    }

    @Override
    public IStmt deepCopy() {
        return new WriteHeap(this.varName, this.exp);
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp.toString() + ")";
    }
}
