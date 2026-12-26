package ir;

import temp.Temp;

public class IrCommandConstInt extends IrCommand
{
	public Temp t;
	public Temp dst;
	public int value;

	public IrCommandConstInt(Temp t, int value)
	{
		this.t = t;
		this.dst = t;
		this.value = value;
	}
}
