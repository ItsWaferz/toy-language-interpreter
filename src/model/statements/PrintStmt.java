package model.statements;

import model.ProgramState;
import model.adt.IList;
import model.adt.MyDictionary;
import model.adt.MyList;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.values.IValue;

public class PrintStmt implements IStmt{
    IExp exp;

    public PrintStmt(IExp exp){
        this.exp = exp;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IList<IValue> out = state.getOut();
        out.add(this.exp.eval(state.getSymTable(), state.getHeap()));
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        this.exp.typecheck(typeEnv);
        return typeEnv;
    }

    @Override
    public IStmt deepCopy() {
        return new PrintStmt(this.exp);
    }

    @Override
    public String toString() {
        return "print(" + this.exp.toString() + ")";
    }
}
