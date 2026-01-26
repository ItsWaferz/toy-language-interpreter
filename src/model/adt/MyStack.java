package model.adt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class MyStack<T> implements IStack<T>{
    private final Stack<T> stack;

    public MyStack() {
        this.stack = new Stack<>();
    }

    @Override
    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    @Override
    public void push(T value) {
        this.stack.push(value);
    }

    @Override
    public T pop() {
        return this.stack.pop();
    }

    @Override
    public String toString() {
        Stack<T> stk = new Stack<>();
        stk.addAll(this.stack);
        Stack<T> stk2 = new Stack<>();
        while(!stk.isEmpty()) {
            stk2.push(stk.pop());
        }
        return stk2.toString() + "\n";
    }

    @Override
    public List<T> getReversed() {
        List<T> list = new ArrayList<>(stack);
        Collections.reverse(list);
        return list;
    }
}
