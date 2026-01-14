package luppolo.operations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.visitors.Visitor;

/** Classe immutabile che rappresenta un nodo di tipo prodotto con operandi ordinati. */
public class Product extends Operation {
  /** Costante contenente il tipo dell'espressione. */
  private static ExpressionTypes TYPE = ExpressionTypes.PRODUCT;

  /** Costante contenente il simbolo dell'operazione. */
  private static final String SYMBOL = "*";

  /**
   * Costruisce un oggetto {@code Product} a partire dalla lista n-aria dei suoi operandi.
   *
   * @param operands la lista degli operandi.
   * @throws IllegalArgumentException se {@code operands} non contiene almeno due elementi.
   * @throws NullPointerException se {@code operands} è {@code null} o contiene {@code null}.
   */
  public Product(List<Expression> operands) {
    Objects.requireNonNull(operands, "Product.Product(List<Expression>): operands is null");
    if (operands.size() < 2)
      throw new IllegalArgumentException("Product.Product(List<Expression>)");
    this.operands = new ArrayList<Expression>(operands);
    // si controlla this.operands e non operands perchè non so se l'implementazione di operands
    // dell'utente può contenere null o meno; se non può, il metodo operands.contains(Object o)
    // solleva
    // nullPointerException se l'argomento è null per specifiche
    if (this.operands.contains(null))
      throw new NullPointerException("Product.Product(List<Expression>): operands contains null");
    Collections.sort(this.operands);
    this.operands = List.copyOf(this.operands);
    assert repOk();
  }

  @Override
  public String getSymbol() {
    return SYMBOL;
  }

  @Override
  public int getOrder() {
    return TYPE.getOrder();
  }

  @Override
  public ExpressionTypes getType() {
    return TYPE;
  }

  @Override
  public Expression accept(Visitor v) {
    return v.visit(this);
  }

  /**
   * Restituisce la lista degli operandi.
   *
   * @return la lista degli operandi.
   */
  public List<Expression> getOperands() {
    return List.copyOf(operands);
  }

  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof Product)) return false;
    return this.compareTo((Product) obj) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(operands);
  }

  /**
   * Verifica l'invariante di rappresentazione.
   *
   * <p>I_Product(c) = c.operands != null AND c.operands è ordinata in modo ascendente AND
   * c.operands non contiene null AND c.operands.size() >= 2
   *
   * @return {@code true} se l'invariante di rappresentazione è soddisfatto, {@code false}
   *     altrimenti.
   */
  private boolean repOk() {
    if (operands == null || operands.size() < 2) return false;
    for (int i = 0; i < operands.size() - 1; i++) {
      // controlla ordine e che non ci siano null
      if (operands.get(i).compareTo(operands.get(i + 1)) > 0 || operands.get(i) == null)
        return false;
    }
    if (operands.get(operands.size() - 1) == null)
      return false; // la scorsa iterazione non controlla l'ultimo elemento
    return true;
  }
}
