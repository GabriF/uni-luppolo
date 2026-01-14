package luppolo.terms;

import luppolo.Expression;

/** Interfaccia rappresentante un termine delle espressioni, foglie dell'albero. */
public interface Term extends Expression {
  @Override
  default boolean isLeaf() {
    return true;
  }

  @Override
  default String linearRepresentation() {
    return this.toString();
  }

  @Override
  default String treeRepresentation() {
    return this.toString();
  }
}
