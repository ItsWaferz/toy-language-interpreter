package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.IType;
import model.types.IntType;
import model.values.IValue;
import model.values.IntValue;

public class ArithmeticalExpression implements IExp{
    IExp left, right;
    ArithmeticalOperation op;

    public ArithmeticalExpression(IExp exp1, IExp exp2, ArithmeticalOperation op) {
        this.left = exp1;
        this.right = exp2;
        this.op = op;
    }

    @Override
    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) throws MyException {
        IValue exp1 = left.eval(table, heap);
        IValue exp2 = right.eval(table, heap);

        if(exp1.getType().equals(new IntType()) && exp2.getType().equals(new IntType())) {
            int IntValue1 = ((IntValue) exp1).getValue();
            int IntValue2 = ((IntValue) exp2).getValue();

            switch (op) {
                case ArithmeticalOperation.PLUS:
                    return new IntValue(IntValue1 + IntValue2);
                case ArithmeticalOperation.MINUS:
                    return new IntValue(IntValue1 - IntValue2);
                case ArithmeticalOperation.MUL:
                    return new IntValue(IntValue1 * IntValue2);
                case ArithmeticalOperation.DIV:
                    if(IntValue2 == 0)
                        throw new MyException("Division by zero");
                    return new IntValue(IntValue1 / IntValue2);
            }
        }
        return null;
    }

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType leftType = left.typecheck(typeEnv);
        IType rightType = right.typecheck(typeEnv);
        if (leftType.equals(new IntType())) {
            if(rightType.equals(new IntType()))
                return new IntType();
            else throw new MyException("Right operand is not IntType");
        }
        else
            throw new MyException("Left operand is not IntType");
    }

    @Override
    public String toString() {
        return this.left.toString() + " " + this.op + " " + this.right.toString();
    }
}
