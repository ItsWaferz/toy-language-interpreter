package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.types.StringType;
import model.values.IValue;
import model.values.StringValue;

import java.io.BufferedReader;
import java.io.IOException;

public class CloseRFile implements IStmt{
    IExp exp;

    public CloseRFile(IExp exp) {
        this.exp = exp;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, BufferedReader> fileTable = state.getFileTable();
        IValue value = this.exp.eval(state.getSymTable(), state.getHeap());
        if(value.getType().equals(new StringType())) {
            String path = ((StringValue) value).getValue();
            if(fileTable.isDefined(path)){
                BufferedReader reader = fileTable.get(path);
                try {
                    reader.close();
                    fileTable.remove(path);
                } catch (IOException e) {
                    throw new MyException("Cannot close file " + path);
                }
            }else throw new MyException("File " + path + " not opened");
        }
        else throw new MyException("Path should be a string");
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        if(exp.typecheck(typeEnv).equals(new StringType()))
            return typeEnv;
        else throw new MyException("Path must be a string");
    }

    @Override
    public IStmt deepCopy() {
        return new CloseRFile(this.exp);
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ')';
    }
}
