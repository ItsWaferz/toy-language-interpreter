package model.statements;

import model.ProgramState;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;

public interface IStmt {
    ProgramState execute(ProgramState state) throws MyException;
    public IStmt deepCopy();
    MyDictionary<String, IType> typecheck(MyDictionary<String,IType> typeEnv) throws MyException;
}
