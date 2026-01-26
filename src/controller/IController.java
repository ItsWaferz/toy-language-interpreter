package controller;

import model.ProgramState;
import model.exceptions.MyException;

public interface IController {
    void allStep() throws MyException;
}
