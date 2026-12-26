package dfa;

import ir.IrCommand;

public interface IDfa<T> {
    // D: Forward or backward information flow.
    DfaDirection getDirection();

    // I: Entry value for the CFG entry or exit boundary.
    T getEntryValue();
    // Initial lattice value for all other nodes (bottom).
    T getBottomValue();

    // Lattice join: union for may analyses, intersection for must analyses.
    T join(T a, T b);

    // F: Transfer function for one IR instruction.
    T transfer(IrCommand cmd, T in);

    // Equality check to detect fixed-point convergence
    boolean equals(T a, T b);
}
