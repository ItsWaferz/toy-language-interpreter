package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.values.IValue;

public class AssignStmt implements IStmt{
    String id;
    IExp exp;

    public AssignStmt(String id, IExp exp){
        this.id = id;
        this.exp = exp;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        if(!symTable.isDefined(this.id))
            throw new MyException("Variable " + this.id + " not defined");
        else {
            IType type = symTable.get(this.id).getType();
            IValue value = this.exp.eval(symTable, state.getHeap());
            if(value.getType().equals(type))
                symTable.put(this.id, value);
            else
                throw new MyException("Type mismatch:" + id);
        }
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType expType = this.exp.typecheck(typeEnv);
        IType idType = typeEnv.get(this.id);
        if(idType.equals(expType))
            return typeEnv;
        else throw new MyException ("Assignment: right hand side and left hand side have different types");
    }

    @Override
    public IStmt deepCopy() {
        return new AssignStmt(this.id, this.exp);
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }
}
