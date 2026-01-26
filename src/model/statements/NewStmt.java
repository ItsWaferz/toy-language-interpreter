package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.adt.MyHeap;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.types.IntType;
import model.types.RefType;
import model.values.IValue;
import model.values.IntValue;
import model.values.RefValue;


public class NewStmt implements IStmt{
    String varName;
    IExp exp;

    public NewStmt(String varName, IExp exp) {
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

        if (!(varValue.getType() instanceof RefType))
            throw new MyException("Variable " + varName + " is not of RefType!");

        RefType refType = (RefType) varValue.getType();

        IValue value = exp.eval(symTable, state.getHeap());

        if (!value.getType().equals(refType.getInner()))
            throw new MyException("Type mismatch: expression type " +
                    value.getType() + " does not match location type " +
                    refType.getInner());

        int newAddress = heap.allocate(value);

        symTable.put(varName, new RefValue(newAddress, refType.getInner()));

        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType expType = this.exp.typecheck(typeEnv);
        IType varType = typeEnv.get(this.varName);
        if(varType.equals(new RefType(expType)))
            return typeEnv;
        else throw new MyException ("NEW stmt: right hand side and left hand side have different types");
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp.toString() + ")";
    }

    @Override
    public IStmt deepCopy() {
        return new NewStmt(this.varName, this.exp);
    }
}
