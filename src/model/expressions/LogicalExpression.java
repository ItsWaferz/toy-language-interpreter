package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.BoolType;
import model.types.IType;
import model.values.BoolValue;
import model.values.IValue;

public class LogicalExpression implements IExp{
    LogicalOperation op;
    IExp left, right;

    public LogicalExpression(LogicalOperation op, IExp exp1, IExp exp2){
        this.op = op;
        this.left = exp1;
        this.right = exp2;
    }

    @Override
    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) throws MyException {
        IValue exp1 = left.eval(table, heap);
        IValue exp2 = right.eval(table, heap);

        if(exp1.getType().equals(new BoolType()) && exp2.getType().equals(new BoolType())) {
            boolean BoolValue1 = ((BoolValue) exp1).getValue();
            boolean BoolValue2 = ((BoolValue) exp2).getValue();

            if(op.equals(LogicalOperation.AND))
                return new BoolValue(BoolValue1 && BoolValue2);
            else
                return new BoolValue(BoolValue1 || BoolValue2);
        }
        else {
            throw new MyException("Type mismatch: logical expression");
        }
    }

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType leftType = left.typecheck(typeEnv);
        IType rightType = right.typecheck(typeEnv);
        if(leftType.equals(new BoolType())) {
            if(rightType.equals(new BoolType()))
                return new BoolType();
            else throw new MyException("Right operand is not BoolType");
        }
        else throw new MyException("Left operand is not BoolType");
    }

    @Override
    public String toString() {
        return this.left.toString() + " " + this.op + " " + this.right.toString();
    }
}
