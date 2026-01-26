package controller;

import model.ProgramState;
import model.exceptions.MyException;
import model.values.IValue;
import model.values.RefValue;
import repository.IRepo;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class Controller implements IController{
    private final IRepo repo;
    private boolean displayAllStep = true;
    private ExecutorService executor;

    public Controller(IRepo r){
        this.repo = r;
        this.executor = Executors.newFixedThreadPool(2);
    }

    public void setFlag(boolean f) {
        this.displayAllStep = f;
    }

    public List<ProgramState> removeCompletedPrg(List<ProgramState> prgList) {
        return prgList.stream()
                .filter(p -> p.isNotCompleted())
                .collect(Collectors.toList());
    }

    @Override
    public void allStep() throws MyException {
        executor = Executors.newFixedThreadPool(2);
        List<ProgramState> prgList = removeCompletedPrg(repo.getPrgList());

        while(!prgList.isEmpty()){

            List<IValue> allSymTableValues = prgList.stream()
                    .flatMap(p -> p.getSymTable().getContent().values().stream())
                    .collect(Collectors.toList());

            Map<Integer, IValue> newHeap = this.garbageCollector(
                    allSymTableValues,
                    prgList.get(0).getHeap().getContent()
            );

            prgList.get(0).getHeap().setContent(newHeap);
            oneStepForAllPrg(prgList);
            prgList = removeCompletedPrg(repo.getPrgList());
        }

        executor.shutdownNow();
        repo.setPrgList(prgList);
    }

    List<Integer> getAddressFromSymTable(Collection<IValue> symTableValues){
        return symTableValues.stream()
                .filter(v-> v instanceof RefValue)
                .map(v-> {RefValue v1 = (RefValue)v; return v1.getAddress();})
                .collect(Collectors.toList());
    }

    List<Integer> getAllAddresses(List<Integer> roots, Map<Integer, IValue> heap){
        Set<Integer> res = new HashSet<>(roots);
        Stack<Integer> toCheck = new Stack<>();
        toCheck.addAll(roots);

        while(!toCheck.isEmpty()){
            IValue value = heap.get(toCheck.pop());
            if(value instanceof RefValue){
                int nextAddress = ((RefValue) value).getAddress();
                if(!res.contains(nextAddress)){
                    res.add(nextAddress);
                    toCheck.push(nextAddress);
                }
            }
        }
        return res.stream().toList();
    }

    Map<Integer, IValue> garbageCollector(Collection<IValue> symTableValues, Map<Integer, IValue> heap){
        List<Integer> roots = getAddressFromSymTable(symTableValues);

        List<Integer> allAddresses = getAllAddresses(roots, heap);

        return heap.entrySet().stream()
                .filter(e -> allAddresses.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public void oneStepForAllPrg(List<ProgramState> prgList) {
        List<Callable<ProgramState>> callList = prgList.stream()
                .map((ProgramState p) -> (Callable<ProgramState>)(() -> {return p.oneStep();}))
                .collect(Collectors.toList());

        try {
            List<ProgramState> newPrgList = executor.invokeAll(callList).stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (ExecutionException | InterruptedException e) {
                            if (e.getCause() instanceof MyException) {
                                System.err.println("Eroare la execuție: " + e.getCause().getMessage());
                            }
                            return null;
                        }
                    })
                    .filter(p -> p != null)
                    .collect(Collectors.toList());

            prgList.addAll(newPrgList);

        } catch (InterruptedException e) {
            System.err.println("Execuția a fost întreruptă: " + e.getMessage());
        }

        prgList.forEach(prg -> {
            try {
                repo.logPrgState(prg);
            } catch (MyException e) {
                System.err.println(e.getMessage());
            }
        });
        
        repo.setPrgList(prgList);
    }

    public List<ProgramState> getPrgList() {
        return repo.getPrgList();
    }

    public void setPrgList(List<ProgramState> programStates) {
        repo.setPrgList(programStates);
    }
}