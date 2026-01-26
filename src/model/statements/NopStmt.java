package model.statements;

import model.ProgramState;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;

public class NopStmt implements IStmt{
    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        return typeEnv;
    }

    @Override
    public IStmt deepCopy() {
        return new NopStmt();
    }

    @Override
    public String toString() {
        return "NopStmt{}";
    }
}
