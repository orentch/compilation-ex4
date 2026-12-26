package dfa;

import ir.*;
import temp.Temp;
import java.util.HashSet;
import java.util.Set;

/**
 * May-use-before-set analysis.
 *
 * The lattice fact is a set of variables and temporaries that may hold an
 * uninitialized value.  Union is the may-join; entry is the empty set.
 */
public class DfaUseBeforeSet implements IDfa<Set<String>>
{
	private final Set<String> errors = new HashSet<String>();

	public DfaDirection getDirection()
	{
		return DfaDirection.FORWARD;
	}

	public Set<String> getEntryValue()
	{
		return new HashSet<String>();
	}

	public Set<String> getBottomValue()
	{
		return new HashSet<String>();
	}

	public Set<String> join(Set<String> a, Set<String> b)
	{
		Set<String> result = new HashSet<String>(a);
		result.addAll(b);
		return result;
	}

	public boolean equals(Set<String> a, Set<String> b)
	{
		return a.equals(b);
	}

	public Set<String> transfer(IrCommand cmd, Set<String> in)
	{
		/* Copy the lattice value: transfer functions never mutate IN. */
		Set<String> out = new HashSet<String>(in);

		if (cmd instanceof IrCommandAllocate)
		{
			// A declaration starts with no known initialized value.
			out.add(((IrCommandAllocate) cmd).varName);
		}
		else if (cmd instanceof IrCommandConstInt)
		{
			IrCommandConstInt c = (IrCommandConstInt) cmd;
			// Constants initialize the destination temporary.
			out.remove(tempKey(c.t));
		}
		else if (cmd instanceof IrCommandLoad)
		{
			IrCommandLoad load = (IrCommandLoad) cmd;
			boolean sourceUninitialized = out.contains(load.varName);
			out.remove(tempKey(load.dst));
			if (sourceUninitialized)
			{
				// This is a possibly uninitialized variable use.
				errors.add(baseName(load.varName));
				out.add(tempKey(load.dst));
			}
		}
		else if (cmd instanceof IrCommandStore)
		{
			IrCommandStore store = (IrCommandStore) cmd;
			boolean sourceUninitialized = out.contains(tempKey(store.src));
			out.remove(store.varName);
			if (sourceUninitialized)
			{
				// An uninitialized source propagates to the assigned variable.
				out.add(store.varName);
			}
		}
		else if (cmd instanceof IrCommandBinopAddIntegers)
		{
			IrCommandBinopAddIntegers b = (IrCommandBinopAddIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}
		else if (cmd instanceof IrCommandBinopSubIntegers)
		{
			IrCommandBinopSubIntegers b = (IrCommandBinopSubIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}
		else if (cmd instanceof IrCommandBinopMulIntegers)
		{
			IrCommandBinopMulIntegers b = (IrCommandBinopMulIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}
		else if (cmd instanceof IrCommandBinopDivIntegers)
		{
			IrCommandBinopDivIntegers b = (IrCommandBinopDivIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}
		else if (cmd instanceof IrCommandBinopLtIntegers)
		{
			IrCommandBinopLtIntegers b = (IrCommandBinopLtIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}
		else if (cmd instanceof IrCommandBinopEqIntegers)
		{
			IrCommandBinopEqIntegers b = (IrCommandBinopEqIntegers) cmd;
			transferBinop(out, b.dst, b.t1, b.t2);
		}

		return out;
	}

	private void transferBinop(Set<String> out, Temp dst, Temp t1, Temp t2)
	{
		boolean operandsUninitialized =
			out.contains(tempKey(t1)) || out.contains(tempKey(t2));
		out.remove(tempKey(dst));
		if (operandsUninitialized)
		{
			out.add(tempKey(dst));
		}
	}

	private String tempKey(Temp temp)
	{
		return "TEMP@" + temp.getSerialNumber();
	}

	private String baseName(String irName)
	{
		int at = irName.indexOf('@');
		return at >= 0 ? irName.substring(0, at) : irName;
	}

	public Set<String> getErrors()
	{
		return errors;
	}
}
