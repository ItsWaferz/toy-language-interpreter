package model.expressions;

import model.adt.IDictionary;
import model.adt.IHeap;
import model.adt.MyDictionary;
import model.exceptions.MyException;
import model.types.BoolType;
import model.types.IType;
import model.types.IntType;
import model.values.BoolValue;
import model.values.IValue;
import model.values.IntValue;

public class RelationalExpression implements IExp{
    IExp left, right;
    RelationalOperation op;

    public RelationalExpression(IExp exp1, IExp exp2, RelationalOperation op){
        this.left = exp1;
        this.right = exp2;
        this.op = op;
    }

    @Override
    public IValue eval(IDictionary<String, IValue> table, IHeap<Integer, IValue> heap) throws MyException {
        IValue exp1 = left.eval(table, heap);
        IValue exp2 = right.eval(table, heap);

        if(exp1.getType().equals(new IntType()) && exp2.getType().equals(new IntType())){
            int IntValue1 = ((IntValue) exp1).getValue();
            int IntValue2 = ((IntValue) exp2).getValue();

            switch (op) {
                case RelationalOperation.LT:
                    return new BoolValue(IntValue1 < IntValue2);
                case RelationalOperation.GT:
                    return new BoolValue(IntValue1 > IntValue2);
                case RelationalOperation.EQ:
                    return new BoolValue(IntValue1 == IntValue2);
                case RelationalOperation.NE:
                    return new BoolValue(IntValue1 != IntValue2);
                case RelationalOperation.GTE:
                    return new BoolValue(IntValue1 >= IntValue2);
                case RelationalOperation.LTE:
                    return new BoolValue(IntValue1 <= IntValue2);
            }
        }
        else throw new MyException("Both operands must be integers");
        return null;
    }

    @Override
    public IType typecheck(MyDictionary<String, IType> typeEnv) throws MyException {
        IType leftType = left.typecheck(typeEnv);
        IType rightType = right.typecheck(typeEnv);
        if(leftType.equals(new IntType())) {
            if(rightType.equals(new IntType()))
                return new BoolType();
            else throw new MyException("Right operand is not IntType");
        }
        else throw new MyException("Left operand is not IntType");
    }

    @Override
    public String toString() {
        return this.left.toString() + " " + this.op + " " + this.right.toString();
    }
}
