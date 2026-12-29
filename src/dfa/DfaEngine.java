package dfa;

import ir.*;
import java.util.*;

/**
 * Generic CFG and chaotic-iteration engine for forward/backward analyses.
 * D, L, join, F and I are supplied by the IDfa implementation.
 */
public class DfaEngine
{
	private static class CfgNode
	{
		/* One CFG node represents one linear IR instruction. */
		final IrCommand command;
		final ArrayList<CfgNode> predecessors = new ArrayList<CfgNode>();
		final ArrayList<CfgNode> successors = new ArrayList<CfgNode>();
		CfgNode(IrCommand command) { this.command = command; }
	}

	private final ArrayList<CfgNode> nodes = new ArrayList<CfgNode>();

	public <T> Map<IrCommand, T> run(Ir ir, IDfa<T> analysis)
	{
		buildCfg(ir);
		/* IN and OUT hold the lattice value at each instruction. */
		IdentityHashMap<IrCommand, T> ins = new IdentityHashMap<IrCommand, T>();
		IdentityHashMap<IrCommand, T> outs = new IdentityHashMap<IrCommand, T>();

		for (CfgNode node : nodes)
		{
			ins.put(node.command, analysis.getBottomValue());
			outs.put(node.command, analysis.getBottomValue());
		}
		if (!nodes.isEmpty())
		{
			if (analysis.getDirection() == DfaDirection.FORWARD)
			{
				ins.put(nodes.get(0).command, analysis.getEntryValue());
				outs.put(nodes.get(0).command, analysis.getEntryValue());
			}
			else
			{
				CfgNode exit = nodes.get(nodes.size() - 1);
				ins.put(exit.command, analysis.getEntryValue());
				outs.put(exit.command, analysis.getEntryValue());
			}
		}

		/* Chaotic worklist iteration until all IN/OUT values stabilize. */
		Deque<CfgNode> work = new ArrayDeque<CfgNode>(analysis.getDirection() == DfaDirection.FORWARD
			? reachableFromEntry() : nodes);
		while (!work.isEmpty())
		{
			CfgNode node = work.removeFirst();
			T oldIn = ins.get(node.command);
			T oldOut = outs.get(node.command);
			T newIn;
			T newOut;

			if (analysis.getDirection() == DfaDirection.FORWARD)
			{
				/* Forward merge: join all predecessor OUT values. */
				newIn = node == nodes.get(0) ? analysis.getEntryValue()
					: joinNodes(node.predecessors, outs, analysis);
				newOut = analysis.transfer(node.command, newIn);
			}
			else
			{
				/* Backward merge: join all successor IN values. */
				newOut = node == nodes.get(nodes.size() - 1) ? analysis.getEntryValue()
					: joinNodes(node.successors, ins, analysis);
				newIn = analysis.transfer(node.command, newOut);
			}

			if (!analysis.equals(oldIn, newIn) || !analysis.equals(oldOut, newOut))
			{
				ins.put(node.command, newIn);
				outs.put(node.command, newOut);
				/* Reprocess only successors/predecessors affected by this node. */
				ArrayList<CfgNode> next = analysis.getDirection() == DfaDirection.FORWARD
					? node.successors : node.predecessors;
				work.addAll(next);
			}
		}

		IdentityHashMap<IrCommand, T> result = new IdentityHashMap<IrCommand, T>();
		for (CfgNode node : nodes)
		{
			result.put(node.command, analysis.getDirection() == DfaDirection.FORWARD
				? ins.get(node.command) : outs.get(node.command));
		}
		return result;
	}

	/* Code after a return is on no path from the entry, so it is not analyzed. */
	private Set<CfgNode> reachableFromEntry()
	{
		Set<CfgNode> reachable = new LinkedHashSet<CfgNode>();
		Deque<CfgNode> stack = new ArrayDeque<CfgNode>();
		if (!nodes.isEmpty()) stack.push(nodes.get(0));
		while (!stack.isEmpty())
		{
			CfgNode node = stack.pop();
			if (reachable.add(node))
			{
				for (CfgNode next : node.successors) stack.push(next);
			}
		}
		return reachable;
	}

	private <T> T joinNodes(ArrayList<CfgNode> adjacent,
		IdentityHashMap<IrCommand, T> boundary, IDfa<T> analysis)
	{
		if (adjacent.isEmpty()) return analysis.getBottomValue();
		T result = boundary.get(adjacent.get(0).command);
		for (int i = 1; i < adjacent.size(); i++)
		{
			result = analysis.join(result, boundary.get(adjacent.get(i).command));
		}
		return result;
	}

	private void buildCfg(Ir ir)
	{
		nodes.clear();
		/* First pass creates instruction nodes and indexes label targets. */
		Map<String, CfgNode> labels = new HashMap<String, CfgNode>();
		for (IrCommand command : ir.getCommands())
		{
			CfgNode node = new CfgNode(command);
			nodes.add(node);
			if (command instanceof IrCommandLabel)
			{
				labels.put(((IrCommandLabel) command).labelName, node);
			}
		}

		/* Second pass adds fallthrough and branch edges according to IR shape. */
		for (int i = 0; i < nodes.size(); i++)
		{
			CfgNode node = nodes.get(i);
			CfgNode fallthrough = i + 1 < nodes.size() ? nodes.get(i + 1) : null;
			if (node.command instanceof IrCommandJumpLabel)
			{
				link(node, labels.get(((IrCommandJumpLabel) node.command).labelName));
			}
			else if (node.command instanceof IrCommandJumpIfEqToZero)
			{
				link(node, labels.get(((IrCommandJumpIfEqToZero) node.command).labelName));
				link(node, fallthrough);
			}
			else if (!(node.command instanceof IrCommandReturn))
			{
				link(node, fallthrough);
			}
		}
	}

	private void link(CfgNode from, CfgNode to)
	{
		if (from != null && to != null)
		{
			from.successors.add(to);
			to.predecessors.add(from);
		}
	}
}
