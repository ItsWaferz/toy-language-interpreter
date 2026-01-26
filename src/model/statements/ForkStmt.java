package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.IStack;
import model.adt.MyDictionary;
import model.adt.MyStack;
import model.exceptions.MyException;
import model.types.IType;
import model.values.IValue;

public class ForkStmt implements IStmt{
    IStmt body;

    public ForkStmt(IStmt body) {
        this.body = body;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, IValue> newSymTable = state.getSymTable();
        IStack<IStmt> newStack = new MyStack<>();
        newStack.push(body);

        return new ProgramState(newStack, ((MyDictionary<String, IValue>) newSymTable).clone(), state.getOut(), state.getOriginalProgram(), state.getFileTable(), state.getHeap());
    }

    @Override
    public IStmt deepCopy() {
        return new ForkStmt(this.body);
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        return body.typecheck(typeEnv);
    }

    @Override
    public String toString() {
        return "Fork(" + body + ")";
    }
}
