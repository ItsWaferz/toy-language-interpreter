package repository;

import model.ProgramState;
import model.exceptions.MyException;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Repository implements IRepo{
    List<ProgramState> prgStates;
    private String logFilePath;

    public Repository(String path){
        this.prgStates = new ArrayList<>();
        this.logFilePath = path;
    }

    @Override
    public ProgramState getCrtPrg() {
        if(this.prgStates.isEmpty())
            return null;
        return this.prgStates.getFirst();
    }

    @Override
    public void addPrg(ProgramState prg) {
        this.prgStates.add(prg);
    }

    @Override
    public List<ProgramState> getPrgList() {
        return this.prgStates;
    }

    @Override
    public void setPrgList(List<ProgramState> newList) {
        this.prgStates = newList;
    }

    @Override
    public void logPrgState(ProgramState prg) throws MyException {
        try(PrintWriter logFile= new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)))){
            logFile.println("Id: " + prg.getId());

            logFile.println("ExeStack: ");
            logFile.println(prg.getExeStack());

            logFile.println("SymTable_" + prg.getId() + ": ");
            logFile.println(prg.getSymTable());

            logFile.println("Heap: ");
            logFile.println(prg.getHeap());

            logFile.println("Out: ");
            logFile.println(prg.getOut());

            logFile.println("File table: ");
            logFile.println(prg.getFileTable());

            logFile.println("---------------------------------------");
        } catch (IOException e) {
            throw new MyException("Error while writing to log file: " + e.getMessage());
        }
    }
}
