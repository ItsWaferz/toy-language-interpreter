import controller.Controller;
import model.adt.*;
import model.exceptions.MyException;
import model.expressions.*;
import model.ProgramState;
import model.statements.*;
import model.types.*;
import model.values.*;
import repository.IRepo;
import repository.Repository;
import view.ExitCommand;
import view.RunExample;
import view.TextMenu;

import javax.management.ValueExp;
import java.io.*;

public class Interpreter {
    public static void main(String[] args) {
        // Ref int v; new(v,20); Ref Ref int a; new(a,v); print(v); print(a);
        IStmt ex1 =
                new CompStmt(
                        new VarDeclStmt("v", new RefType(new IntType())),
                        new CompStmt(
                                new NewStmt("v", new ValueExpression(new IntValue(20))),
                                new CompStmt(
                                        new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                        new CompStmt(
                                                new NewStmt("a", new VarExpression("v")),
                                                new CompStmt(
                                                        new PrintStmt(new VarExpression("v")),
                                                        new PrintStmt(new VarExpression("a"))
                                                )
                                        )
                                )
                        )
                );

        // Ref int v; new(v,20);
        // Ref Ref int a; new(a,v);
        // print(rH(v)); print(rH(rH(a))+5);
        IStmt ex2 =
                new CompStmt(
                        new VarDeclStmt("v", new RefType(new IntType())),
                        new CompStmt(
                                new NewStmt("v", new ValueExpression(new IntValue(20))),
                                new CompStmt(
                                        new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                        new CompStmt(
                                                new NewStmt("a", new VarExpression("v")),
                                                new CompStmt(
                                                        new PrintStmt(new ReadHeap(new VarExpression("v"))),
                                                        new PrintStmt(
                                                                new ArithmeticalExpression(
                                                                        new ReadHeap(
                                                                                new ReadHeap(new VarExpression("a"))
                                                                        ),
                                                                        new ValueExpression(new IntValue(5)),
                                                                        ArithmeticalOperation.PLUS
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                );

        // Ref int v; new(v,20); print(rH(v)); wH(v,30); print(rH(v)+5);
        IStmt ex3 =
                new CompStmt(
                        new VarDeclStmt("v", new RefType(new IntType())),
                        new CompStmt(
                                new NewStmt("v", new ValueExpression(new IntValue(20))),
                                new CompStmt(
                                        new PrintStmt(new ReadHeap(new VarExpression("v"))),
                                        new CompStmt(
                                                new WriteHeap("v", new ValueExpression(new IntValue(30))),
                                                new PrintStmt(
                                                        new ArithmeticalExpression(
                                                                new ReadHeap(new VarExpression("v")),
                                                                new ValueExpression(new IntValue(5)),
                                                                ArithmeticalOperation.PLUS
                                                        )
                                                )
                                        )
                                )
                        )
                );

        // int v; v=4; while (v>0) { print(v); v=v-1; } print(v);
        IStmt ex4 =
                new CompStmt(
                        new VarDeclStmt("v", new IntType()),
                        new CompStmt(
                                new AssignStmt("v", new ValueExpression(new IntValue(4))),
                                new CompStmt(
                                        new WhileStmt(
                                                new RelationalExpression(
                                                        new VarExpression("v"),
                                                        new ValueExpression(new IntValue(0)),
                                                        RelationalOperation.GT
                                                ),
                                                new CompStmt(
                                                        new PrintStmt(new VarExpression("v")),
                                                        new AssignStmt(
                                                                "v",
                                                                new ArithmeticalExpression(
                                                                        new VarExpression("v"),
                                                                        new ValueExpression(new IntValue(1)),
                                                                        ArithmeticalOperation.MINUS
                                                                )
                                                        )
                                                )
                                        ),
                                        new PrintStmt(new VarExpression("v"))
                                )
                        )
                );

        // Ref int v; new(v,20);
        // Ref Ref int a; new(a,v);
        // new(v,30);
        // print(rH(rH(a)));
        IStmt ex5 =
                new CompStmt(
                        new VarDeclStmt("v", new RefType(new IntType())),
                        new CompStmt(
                                new NewStmt("v", new ValueExpression(new IntValue(20))),
                                new CompStmt(
                                        new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                        new CompStmt(
                                                new NewStmt("a", new VarExpression("v")),
                                                new CompStmt(
                                                        new NewStmt("v", new ValueExpression(new IntValue(30))),
                                                        new NewStmt("v", new ValueExpression(new IntValue(30)))
                                                )
                                        )
                                )
                        )
                );
        IStmt badProgram =
                new CompStmt(
                        new VarDeclStmt("x", new IntType()),
                        new AssignStmt("x", new ValueExpression(new BoolValue(true)))
                );

        // int v; Ref int a; v=10; new(a,22);
        // fork(wH(a,30); v=32; print(v); print(rH(a)));
        // print(v); print(rH(a))
        IStmt exFork = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new VarDeclStmt("a", new RefType(new IntType())),
                        new CompStmt(
                                new AssignStmt("v", new ValueExpression(new IntValue(10))),
                                new CompStmt(
                                        new NewStmt("a", new ValueExpression(new IntValue(22))),
                                        new CompStmt(
                                                new ForkStmt(
                                                        new CompStmt(
                                                                new WriteHeap("a", new ValueExpression(new IntValue(30))),
                                                                new CompStmt(
                                                                        new AssignStmt("v", new ValueExpression(new IntValue(32))),
                                                                        new CompStmt(
                                                                                new PrintStmt(new VarExpression("v")),
                                                                                new PrintStmt(new ReadHeap(new VarExpression("a")))
                                                                        )
                                                                )
                                                        )
                                                ),
                                                new CompStmt(
                                                        new PrintStmt(new VarExpression("v")),
                                                        new CompStmt(
                                                                new PrintStmt(new ReadHeap(new VarExpression("a"))),
                                                                new NopStmt()
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );

        TextMenu menu = new TextMenu();

        menu.addCommand(new ExitCommand("0", "exit"));

        menu.addCommand(new RunExample("1", "Heap Allocation", makeProgram(ex1, "log1.txt", 1)));
        menu.addCommand(new RunExample("2", "Heap Reading", makeProgram(ex2, "log2.txt", 2)));
        menu.addCommand(new RunExample("3", "Heap Writing", makeProgram(ex3, "log3.txt", 3)));
        menu.addCommand(new RunExample("4", "While Example", makeProgram(ex4, "log4.txt", 4)));
        menu.addCommand(new RunExample("5", "Garbage Collector Example", makeProgram(ex5, "log5.txt", 5)));
        menu.addCommand(new RunExample("6", "Bad Program", makeProgram(badProgram, "log6.txt", 6)));
        menu.addCommand(new RunExample("7", "Fork", makeProgram(exFork, "log7.txt", 7)));

        menu.show();
    }

    private static Controller makeProgram(IStmt stmt, String filename, int id) {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        try (PrintWriter logFile = new PrintWriter(new BufferedWriter(new FileWriter(filename, false)))) {
            logFile.print("");
        } catch (IOException e) {
            return null;
        }
        try {
            stmt.typecheck(typeEnv);
        } catch (MyException e) {
            System.out.println("Typecheck error in program " + id + ": " + e.getMessage());
            return null;
        }


        MyStack<IStmt> stk = new MyStack<>();
        MyDictionary<String, IValue> sym = new MyDictionary<>();
        MyList<IValue> out = new MyList<>();
        MyDictionary<String, BufferedReader> ft = new MyDictionary<>();
        MyHeap heap = new MyHeap();

        stk.push(stmt);

        ProgramState.resetId();

        ProgramState prg = new ProgramState(stk, sym, out, stmt, ft, heap);
        IRepo repo = new Repository(filename);
        repo.addPrg(prg);
        return new Controller(repo);
    }
}