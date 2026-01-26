package model.statements;

import model.ProgramState;
import model.adt.IStack;
import model.adt.MyDictionary;
import model.adt.MyStack;
import model.exceptions.MyException;
import model.types.IType;

public class CompStmt implements IStmt{
    IStmt first, second;

    public CompStmt(IStmt stmt1, IStmt stmt2){
        this.first = stmt1;
        this.second = stmt2;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IStack<IStmt> stk = state.getExeStack();
        stk.push(this.second);
        stk.push(this.first);
        return null;

    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        return this.second.typecheck(this.first.typecheck(typeEnv));
    }

    @Override
    public IStmt deepCopy() {
        return new CompStmt(this.first, this.second);
    }

    @Override
    public String toString() {
        return "{ " + this.first.toString() + " ; " + this.second.toString() + " }";
    }
}
