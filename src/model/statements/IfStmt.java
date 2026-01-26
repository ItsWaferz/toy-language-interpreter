package model.statements;

import model.ProgramState;
import model.adt.IStack;
import model.adt.MyDictionary;
import model.adt.MyStack;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.BoolType;
import model.types.IType;
import model.values.BoolValue;
import model.values.IValue;

public class IfStmt implements IStmt{
    IExp exp;
    IStmt thenStmt, elseStmt;

    public IfStmt(IExp exp, IStmt thenStmt, IStmt elseStmt){
        this.exp = exp;
        this.thenStmt = thenStmt;
        this.elseStmt = elseStmt;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IValue cond = this.exp.eval(state.getSymTable(), state.getHeap());
        if(!cond.getType().equals(new BoolType()))
            throw new MyException("Type mismatch: condition must be boolean");
        IStack<IStmt> stk = state.getExeStack();
        if(((BoolValue) cond).getValue())
            stk.push(this.thenStmt);
        else
            stk.push(this.elseStmt);
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType type = exp.typecheck(typeEnv);
        if(type.equals(new BoolType())){
            this.thenStmt.typecheck(typeEnv.clone());
            this.elseStmt.typecheck(typeEnv.clone());
            return typeEnv;
        }
        else throw new MyException("If condition must be boolean");
    }

    @Override
    public IStmt deepCopy() {
        return new IfStmt(this.exp, this.thenStmt, this.elseStmt);
    }

    @Override
    public String toString() {
        return "if ( " + this.exp.toString() + " ) then " + this.thenStmt.toString() + " else " + this.elseStmt.toString();
    }
}
