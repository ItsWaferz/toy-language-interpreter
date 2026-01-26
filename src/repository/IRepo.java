package repository;

import model.ProgramState;
import model.exceptions.MyException;

import java.util.List;

public interface IRepo {
    ProgramState getCrtPrg();
    void addPrg(ProgramState prg);
    void logPrgState(ProgramState prg) throws MyException;
    List<ProgramState> getPrgList();
    void setPrgList(List<ProgramState> newList);
}
