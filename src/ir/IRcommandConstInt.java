package ir;

import temp.Temp;

public class IRcommandConstInt extends IrCommand
{
	public Temp t;
	public Temp dst;
	public int value;

	public IRcommandConstInt(Temp t, int value)
	{
		this.t = t;
		this.dst = t;
		this.value = value;
	}
}
