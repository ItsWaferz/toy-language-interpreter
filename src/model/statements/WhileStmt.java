package model.statements;

import model.ProgramState;
import model.adt.IStack;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.BoolType;
import model.types.IType;
import model.values.BoolValue;
import model.values.IValue;

public class WhileStmt implements IStmt{
    IExp exp;
    IStmt body;

    public WhileStmt(IExp exp, IStmt body) {
        this.exp = exp;
        this.body = body;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IValue value = exp.eval(state.getSymTable(), state.getHeap());

        if(!value.getType().equals(new BoolType()))
            throw new MyException("Type mismatch: condition must be boolean");

        if (!((BoolValue) value).getValue())
            return state;

        IStack<IStmt> stack = state.getExeStack();
        stack.push(this);
        stack.push(this.body);

        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType type = this.exp.typecheck(typeEnv);
        if(type.equals(new BoolType()))
        {
            this.body.typecheck(typeEnv.clone());
            return typeEnv;
        }
        else throw new MyException("While condition must be boolean");
    }

    @Override
    public IStmt deepCopy() {
        return new WhileStmt(this.exp, this.body);
    }

    @Override
    public String toString() {
        return "WhileStmt{" +
                "exp=" + exp +
                ", body=" + body +
                '}';
    }
}
