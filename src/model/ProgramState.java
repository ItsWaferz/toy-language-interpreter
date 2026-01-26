package model;

import model.adt.*;
import model.exceptions.MyException;
import model.statements.IStmt;
import model.values.IValue;

import java.io.BufferedReader;
import java.io.BufferedWriter;

public class ProgramState {
    IDictionary<String, IValue> symTable;
    IStack<IStmt> exeStack;
    IList<IValue> out;
    IDictionary<String, BufferedReader> fileTable;
    IHeap<Integer, IValue> heap;
    private IStmt originalProgram;
    private int id;

    public int getId() {
        return this.id;
    }
    private static int globalId = 0;
    public synchronized static int getNextId() {
        globalId++;
        return globalId;
    }

    public ProgramState(IStack<IStmt> stk, IDictionary<String, IValue> sym, IList<IValue> o, IStmt program, IDictionary<String, BufferedReader> fTable, IHeap<Integer, IValue> heap){
        this.symTable = sym;
        this.exeStack = stk;
        this.out = o;
        this.originalProgram = program;
        this.fileTable = fTable;
        this.heap = heap;
        this.id = getNextId();
    }

    public IDictionary<String, IValue> getSymTable(){
        return this.symTable;
    }

    public IStack<IStmt> getExeStack() {
        return this.exeStack;
    }

    public IList<IValue> getOut() { return this.out; }

    public IDictionary<String, BufferedReader> getFileTable() { return this.fileTable; }

    public IStmt getOriginalProgram() { return originalProgram; }

    public void setExeStack(MyStack<IStmt> exeStack) {
        this.exeStack = exeStack;
    }

    public void setSymTable(MyDictionary<String, IValue> symTable) {
        this.symTable = symTable;
    }

    public void setOut(MyList<IValue> out) {
        this.out = out;
    }

    public void setOriginalProgram(IStmt originalProgram) {
        this.originalProgram = originalProgram;
    }

    public boolean isNotCompleted(){return !this.exeStack.isEmpty();}

    public ProgramState oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new MyException("Execution stack is empty.");
        IStmt currentStmt = exeStack.pop();
        return currentStmt.execute(this);
    }

    public static void resetId() {
        globalId = 0;
    }

    public IHeap<Integer, IValue> getHeap() {
        return heap;
    }

    public void setHeap(IHeap<Integer, IValue> heap) {
        this.heap = heap;
    }

    @Override
    public String toString(){
        return "Id:" + id + "\n" + "ExeStack: " + exeStack + "\n" + "SymTable: " + symTable + "\n" + "Heap:" + heap + "\n"+"Out: " + out;
    }
}
