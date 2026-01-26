package view;

import controller.Controller;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.stage.Stage;
import model.ProgramState;
import model.adt.MyDictionary;
import model.adt.MyHeap;
import model.adt.MyList;
import model.adt.MyStack;
import model.exceptions.MyException;
import model.expressions.*;
import model.statements.*;
import model.types.*;
import model.values.BoolValue;
import model.values.IntValue;
import repository.Repository;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ProgramChooserController implements Initializable {

    @FXML
    private ListView<IStmt> programsListView;

    @FXML
    private Button displayButton;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        programsListView.setItems(getAllStatements());
        programsListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    @FXML
    private void displayProgram(ActionEvent actionEvent) {
        IStmt selectedStatement = programsListView.getSelectionModel().getSelectedItem();
        if (selectedStatement == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error encountered!");
            alert.setContentText("No statement selected!");
            alert.showAndWait();
        } else {
            int id = programsListView.getSelectionModel().getSelectedIndex();
            try {
                // 1. Verificăm tipurile (TypeCheck)
                selectedStatement.typecheck(new MyDictionary<>());

                // 2. PREGĂTIM STIVA (Aici era problema!)
                MyStack<IStmt> exeStack = new MyStack<>();
                exeStack.push(selectedStatement); // <--- ACEASTA LINIE LIPSEA!

                // 3. Creăm starea programului folosind stiva pregătită
                ProgramState prg = new ProgramState(
                        exeStack,
                        new MyDictionary<>(),
                        new MyList<>(),
                        selectedStatement,
                        new MyDictionary<>(),
                        new MyHeap()
                );

                // 4. Creăm Repository-ul
                Repository repo = new Repository("log" + (id + 1) + ".txt");
                repo.addPrg(prg);

                // 5. Creăm Controller-ul
                Controller controller = new Controller(repo);

                // 6. Deschidem fereastra de execuție
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ProgramExecutor.fxml"));
                Parent root = loader.load();

                ProgramExecutorController executorController = loader.getController();
                executorController.setController(controller);

                Stage stage = new Stage();
                stage.setTitle("Interpreter Runtime Environment");
                stage.setScene(new Scene(root));
                stage.show();

            } catch (MyException | IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error encountered!");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private ObservableList<IStmt> getAllStatements() {
        List<IStmt> allStmts = new ArrayList<>();

        // --- EXEMPLUL 1 ---
        IStmt ex1 = new CompStmt(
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
        allStmts.add(ex1);

        // --- EXEMPLUL 2 ---
        IStmt ex2 = new CompStmt(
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
                                                                new ReadHeap(new ReadHeap(new VarExpression("a"))),
                                                                new ValueExpression(new IntValue(5)),
                                                                ArithmeticalOperation.PLUS
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
        allStmts.add(ex2);

        // --- EXEMPLUL 3 ---
        IStmt ex3 = new CompStmt(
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
        allStmts.add(ex3);

        // --- EXEMPLUL 4 ---
        IStmt ex4 = new CompStmt(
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
        allStmts.add(ex4);

        // --- EXEMPLUL 5 ---
        IStmt ex5 = new CompStmt(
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
        allStmts.add(ex5);

        // --- EXEMPLUL FORK ---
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
        allStmts.add(exFork);

        return FXCollections.observableArrayList(allStmts);
    }
}