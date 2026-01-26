package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.*;
import model.values.BoolValue;
import model.values.IValue;
import model.values.IntValue;

public class VarDeclStmt implements IStmt{
    private String id;
    private IType type;

    public VarDeclStmt(String id, IType type){
        this.id = id;
        this.type = type;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        if(symTable.isDefined(this.id))
            throw new MyException("Variable " + this.id + " already defined");
        else
            if(this.type.equals(new IntType()))
                symTable.put(this.id, new IntType().defaultValue());
            else if(this.type.equals(new BoolType()))
                symTable.put(this.id, new BoolType().defaultValue());
            else if(this.type.equals(new StringType()))
                symTable.put(this.id, new StringType().defaultValue());
            else if(this.type instanceof RefType)
                symTable.put(this.id, new RefType(((RefType) this.type).getInner()).defaultValue());

        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        typeEnv.put(this.id, this.type);
        return typeEnv;
    }

    @Override
    public IStmt deepCopy() {
        return new VarDeclStmt(this.id, this.type);
    }

    @Override
    public String toString() {
        return this.type + " " + this.id;
    }
}
