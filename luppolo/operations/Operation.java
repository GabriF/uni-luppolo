package luppolo.operations;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import luppolo.Expression;

// Ho deciso di non rendere iterabile la classe perchè gli operatori potrebbero avere
// un significato diverso a seconda della loro posizione.
/** Classe astratta rappresentante operazioni, nodi interni delle espressioni. */
public abstract class Operation implements Expression {
  /**
   * Lista degli operandi dell'espressione. Ogni implementazione decide se è ordinata, lunghezza
   * minima, lunghezza massima.
   */
  protected List<Expression> operands;

  @Override
  public boolean isLeaf() {
    return false;
  }

  @Override
  public String treeRepresentation() {
    return treeRepresentation("");
  }

  /**
   * Restituisce la rappresentazione ad albero di {@code this}, aggiungendo un certo prefisso ad
   * ogni riga.
   *
   * <p>Metodo di utilità per fare chiamate ricorsive, allungando il prefisso ad ogni invocazione.
   *
   * @param pre il prefisso da aggiungera ad ogni riga della rappresentazione ad albero.
   * @return una stringa che rappresenta l'albero di {@code this} dove ogni riga presenta all'inizio
   *     {@code pre}.
   * @throws NullPointerException se {@code pre} è {@code null}
   */
  private String treeRepresentation(String pre) {
    Objects.requireNonNull(pre, "Operation.treeRepresentation(String): pre is null");
    StringBuilder rep = new StringBuilder(getSymbol() + "\n");
    Iterator<Expression> it = operands.iterator();
    while (it.hasNext()) {
      final Expression e = it.next();
      rep.append(pre + (it.hasNext() ? "├── " : "╰── "));
      if (e.isLeaf()) {
        rep.append(e.treeRepresentation() + "\n");
      } else { // e è un'operazione, dunque un nodo
        rep.append(((Operation) e).treeRepresentation(pre + (it.hasNext() ? "│   " : "    ")));
      }
    }

    return rep.toString();
  }

  @Override
  public String linearRepresentation() {
    StringBuilder rep = new StringBuilder(getSymbol() + "(");
    boolean first = true;
    for (Expression e : operands) {
      // Aggiunge virgola e spazio tranne che al primo elemento
      if (!first) {
        rep.append(", ");
      } else {
        first = false;
      }
      rep.append(e.linearRepresentation());
    }

    return rep.append(")").toString();
  }

  @Override
  public int compareTo(Expression e) {
    Objects.requireNonNull(e, "Operation.compareTo(Expression): e is null");
    if (this.getClass() != e.getClass()) return this.getOrder() - e.getOrder();

    Operation eCast = (Operation) e;
    Iterator<Expression> thisIt = this.operands.iterator();
    Iterator<Expression> eIt = eCast.operands.iterator();
    while (thisIt.hasNext() && eIt.hasNext()) {
      Expression thisExpr = thisIt.next();
      Expression eExpr = eIt.next();
      int compareVal = thisExpr.compareTo(eExpr);
      if (compareVal != 0) return compareVal;
    }

    return this.operands.size() - eCast.operands.size();
  }

  /**
   * Il metodo {@code toString} per le operazioni restituisce la sua rappresentazione lineare.
   *
   * <p>AF_Operation(c) = c.linearRepresentation()
   */
  @Override
  public String toString() {
    return this.linearRepresentation();
  }

  /**
   * Restituisce il simbolo dell'operazione rappresentata da {@code this}.
   *
   * @return il simbolo dell'operazione rappresentata da {@code this}.
   */
  abstract String getSymbol();
}
