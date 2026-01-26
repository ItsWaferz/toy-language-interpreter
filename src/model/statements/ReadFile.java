package model.statements;

import model.ProgramState;
import model.adt.IDictionary;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.expressions.IExp;
import model.types.IType;
import model.types.IntType;
import model.types.StringType;
import model.values.IValue;
import model.values.IntValue;
import model.values.StringValue;

import java.io.BufferedReader;
import java.io.IOException;

public class ReadFile implements IStmt{
    IExp exp;
    String varName;

    public ReadFile(IExp exp, String varName) {
        this.exp = exp;
        this.varName = varName;
    }

    @Override
    public ProgramState execute(ProgramState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        if(symTable.isDefined(this.varName)) {
            IValue value = symTable.get(this.varName);
            if(value.getType().equals(new IntType())){
                IValue expValue = this.exp.eval(symTable, state.getHeap());
                if(expValue.getType().equals(new StringType())){
                    String path = ((StringValue) expValue).getValue();
                    IDictionary<String, BufferedReader> fileTable = state.getFileTable();
                    if(fileTable.isDefined(path)){
                        try {
                            String line = fileTable.get(path).readLine();
                            if(line == null) symTable.put(this.varName, new IntType().defaultValue());
                            else symTable.put(this.varName, new IntValue(Integer.parseInt(line)));
                        } catch (IOException e) {
                            throw new MyException("Cannot read file " + path + ": " + e.getMessage());
                        }
                    }else throw new MyException("File " + path + " not opened");
                }else throw new MyException("Path must be a string");
            }else throw new MyException(this.varName + " is not an integer variable");
        }else throw new MyException("Variable " + this.varName + " not defined");
        return null;
    }

    @Override
    public MyDictionary<String, IType> typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        if(!exp.typecheck(typeEnv).equals(new StringType()))
            throw new MyException("Path must be a string");

        if(!typeEnv.get(varName).equals(new IntType()))
            throw new MyException("ReadFile: " + varName + " is not an integer variable");

        return typeEnv;
    }

    @Override
    public IStmt deepCopy() {
        return new ReadFile(this.exp, this.varName);
    }

    @Override
    public String toString() {
        return "readFile(" + this.exp.toString() + ", " + this.varName + ')';
    }
}
