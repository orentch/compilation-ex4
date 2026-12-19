package ast;

import types.*;
import symboltable.*;
import ir.*;
import temp.*;

public class AstStmtWhile extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtWhile(AstExp cond, AstStmtList body)
	{
		this.cond = cond;
		this.body = body;
	}

	@Override
	public Type semantMe()
	{
		if (cond == null || cond.semantMe() != TypeInt.getInstance())
		{
			throwError();
		}

		SymbolTable.getInstance().beginScope();
		if (body != null)
		{
			body.semantMe();
		}
		SymbolTable.getInstance().endScope();

		return null;
	}

	@Override
	public Temp irMe()
	{
		String labelStart  = IrCommand.getFreshLabel("start");
		String labelEnd  = IrCommand.getFreshLabel("end");

		Ir.getInstance().AddIrCommand(new IrCommandLabel(labelStart));

		Temp condTemp = cond.irMe();
		Ir.getInstance().AddIrCommand(new IrCommandJumpIfEqToZero(condTemp, labelEnd));

		if (body != null) body.irMe();

		Ir.getInstance().AddIrCommand(new IrCommandJumpLabel(labelStart));
		Ir.getInstance().AddIrCommand(new IrCommandLabel(labelEnd));
		return null;
	}
}