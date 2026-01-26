package view;

import controller.Controller;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import model.ProgramState;
import model.statements.IStmt;
import model.values.IValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProgramExecutorController {
    private Controller controller;

    @FXML
    private TextField numberOfProgramStatesTextField;
    @FXML
    private TableView<Pair<Integer, IValue>> heapTableView;
    @FXML
    private TableColumn<Pair<Integer, IValue>, String> addressColumn;
    @FXML
    private TableColumn<Pair<Integer, IValue>, String> valueColumn;
    @FXML
    private ListView<String> outputListView;
    @FXML
    private ListView<String> fileTableListView;
    @FXML
    private ListView<Integer> programStatesListView;
    @FXML
    private ListView<String> executionStackListView;
    @FXML
    private TableView<Pair<String, IValue>> symbolTableView;
    @FXML
    private TableColumn<Pair<String, IValue>, String> variableNameColumn;
    @FXML
    private TableColumn<Pair<String, IValue>, String> variableValueColumn;
    @FXML
    private Button runOneStepButton;

    public void setController(Controller controller) {
        this.controller = controller;
        populate();
    }

    @FXML
    public void initialize() {
        programStatesListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Mapam coloanele tabelelor la proprietatile claselor interne
        addressColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getKey().toString()));
        valueColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getValue().toString()));
        variableNameColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getKey()));
        variableValueColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getValue().toString()));
    }

    private ProgramState getCurrentProgramState() {
        if (controller.getPrgList().isEmpty())
            return null;
        int currentId = programStatesListView.getSelectionModel().getSelectedIndex();
        if (currentId == -1)
            return controller.getPrgList().get(0);
        return controller.getPrgList().get(currentId);
    }

    private void populate() {
        populateHeap();
        populateProgramStates();
        populateFileTable();
        populateOutput();
        populateSymbolTable();
        populateExecutionStack();
    }

    @FXML
    private void changeProgramState(MouseEvent event) {
        populateExecutionStack();
        populateSymbolTable();
    }

    @FXML
    private void runOneStep(MouseEvent mouseEvent) {
        if (controller != null) {
            try {
                List<ProgramState> programStates = controller.getPrgList();
                if (programStates.size() > 0) {
                    controller.oneStepForAllPrg(programStates);
                    populate();
                    programStates = controller.removeCompletedPrg(controller.getPrgList());
                    controller.setPrgList(programStates);
                    populateProgramStates(); // update count
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error!");
                    alert.setHeaderText("An error has occurred!");
                    alert.setContentText("There is nothing left to execute!");
                    alert.showAndWait();
                }
            } catch (Exception e) { // MyException
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Execution Error");
                alert.setHeaderText("An error has occurred!");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private void populateProgramStates() {
        List<ProgramState> programStates = controller.getPrgList();
        List<Integer> idList = programStates.stream().map(ProgramState::getId).collect(Collectors.toList());
        programStatesListView.setItems(FXCollections.observableList(idList));
        numberOfProgramStatesTextField.setText(String.valueOf(programStates.size()));
    }

    private void populateHeap() {
        // Presupunand ca Heap-ul e partajat (luam de la primul ProgramState sau direct daca ai acces la el)
        // Daca Heap-ul e in ProgramState:
        if (controller.getPrgList().size() > 0) {
            Map<Integer, IValue> heapContent = controller.getPrgList().get(0).getHeap().getContent();
            List<Pair<Integer, IValue>> heapList = new ArrayList<>();
            for (Map.Entry<Integer, IValue> entry : heapContent.entrySet()) {
                heapList.add(new Pair<>(entry.getKey(), entry.getValue()));
            }
            heapTableView.setItems(FXCollections.observableList(heapList));
        }
    }

    private void populateFileTable() {
        // La fel, FileTable e partajat
        if (controller.getPrgList().size() > 0) {
            // Presupunand ca ai o metoda getFileTable() in ProgramState si returneaza dictionarul de fisiere
            // Daca e Map<String, BufferedReader>
            Map<String, java.io.BufferedReader> fileContent = controller.getPrgList().get(0).getFileTable().getContent();
            List<String> fileList = new ArrayList<>();
            for (String key : fileContent.keySet()) {
                fileList.add(key);
            }
            fileTableListView.setItems(FXCollections.observableList(fileList));
        }
    }

    private void populateOutput() {
        if (controller.getPrgList().size() > 0) {
            List<IValue> outputList = controller.getPrgList().get(0).getOut().getList(); // Ajusteaza in fct de ADT-ul tau
            List<String> strList = outputList.stream().map(Object::toString).collect(Collectors.toList());
            outputListView.setItems(FXCollections.observableList(strList));
        }
    }

    private void populateSymbolTable() {
        ProgramState state = getCurrentProgramState();
        List<Pair<String, IValue>> symbolList = new ArrayList<>();
        if (state != null) {
            Map<String, IValue> symbolTable = state.getSymTable().getContent();
            for (Map.Entry<String, IValue> entry : symbolTable.entrySet()) {
                symbolList.add(new Pair<>(entry.getKey(), entry.getValue()));
            }
        }
        symbolTableView.setItems(FXCollections.observableList(symbolList));
    }

    private void populateExecutionStack() {
        ProgramState state = getCurrentProgramState();
        List<String> stackList = new ArrayList<>();
        if (state != null) {
            // Stack-ul trebuie parcurs invers pentru a arata varful sus
            // Daca ADT-ul tau are metoda getStatements() sau similar
            // Aici e pseudocod adaptat la MyStack
            List<IStmt> stackStmts = state.getExeStack().getReversed();
            for (IStmt stmt : stackStmts) {
                stackList.add(stmt.toString());
            }
        }
        executionStackListView.setItems(FXCollections.observableList(stackList));
    }
}

// Clasa utilitara pentru TableView
class Pair<T, U> {
    private final T key;
    private final U value;

    public Pair(T key, U value) {
        this.key = key;
        this.value = value;
    }

    public T getKey() { return key; }
    public U getValue() { return value; }
}