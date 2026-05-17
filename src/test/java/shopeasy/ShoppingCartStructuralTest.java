package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 2 – Structural Testing &amp; Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 *
 * <h3>Workflow</h3>
 * <ol>
 *   <li>Write an initial test suite based on the specification (Javadoc of ShoppingCart).</li>
 *   <li>Run {@code mvn test} to generate the JaCoCo report:
 *       <pre>  target/site/jacoco/index.html</pre></li>
 *   <li>Open the report, navigate to {@code ShoppingCart}, and identify uncovered branches.</li>
 *   <li>Add tests specifically to cover those branches until branch coverage &gt;= 80%.</li>
 *   <li>Take a screenshot of the final JaCoCo summary and put it in {@code report/jacoco-screenshot.png}.</li>
 * </ol>
 *
 * <h3>Branches to think about</h3>
 * <ul>
 *   <li>{@code addItem}: product already in cart vs. new product</li>
 *   <li>{@code removeItem}: product found vs. not found in cart</li>
 *   <li>{@code updateQuantity}: product found vs. not found, quantity valid vs. invalid</li>
 *   <li>{@code applyDiscount}: zero discount, positive discount</li>
 *   <li>{@code total}: empty cart vs. non-empty cart</li>
 * </ul>
 *
 * <h3>Bonus (PIT Mutation Testing)</h3>
 * Run: {@code mvn org.pitest:pitest-maven:mutationCoverage}
 * <br>Examine the HTML report in {@code target/pit-reports/}. Find two surviving mutants,
 * explain why each survived, and describe a test that would kill it. Add this analysis
 * to your reflection report.
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product apple;
    private Product banana;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        apple  = new Product("P001", "Apple",  1.50, 100);
        banana = new Product("P002", "Banana", 0.80, 50);
    }

    // -----------------------------------------------------------------------
    // Task 2 - Structural Testing and Code Coverage

    // Branch: addItem with new product
    @Test
    void addNewProductCreatesNewCartLine(){
        cart.addItem(apple, 2);
        
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(3.0);
    }

    // Branch: addItem with existing product
    @Test
    void addExistingProductCombinesQuantities(){
        cart.addItem(apple, 2);
        cart.addItem(apple, 3);

        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    // Branch: removeItem with existing product
    @Test
    void removeExistingProductRemovesItem(){
        cart.addItem(apple, 2);
        cart.removeItem("P001");
        
        assertThat(cart.itemCount()).isEqualTo(0);
    }

    // Branch: removeItem when product does not exist
    @Test
    void removeMissingProductDoesNothing(){
        cart.addItem(apple, 2);
        cart.removeItem("P999");
        
        assertThat(cart.itemCount()).isEqualTo(1);
    }

    // Branch: updateQuantity with existing product
    @Test
    void updateQuantityChangesQuantity(){
        cart.addItem(apple, 2);
        cart.updateQuantity("P001", 5);

        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    // Branch: updateQuantity when product not found
    @Test
    void updateQuantityForMissingProduct(){
        assertThatThrownBy(() -> cart.updateQuantity("P987", 3))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // Branch: updateQuantity with invalid quantity
    @Test
    void updateQuantityWithInvalidValue(){
        cart.addItem(banana, 2);

        assertThatThrownBy(() -> cart.updateQuantity("P002", 0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // Branch: applyDiscount with 0% discount
    @Test
    void zeroDiscountReturnsOriginalTotal() {
        cart.addItem(apple, 2);

        double discounted = cart.applyDiscount(0);

        assertThat(discounted).isEqualTo(3.0);
    }

    // Branch: applyDiscount with positive discount
    @Test
    void positiveDiscountReducesTotal() {
        cart.addItem(apple, 2);

        double discounted = cart.applyDiscount(50);

        assertThat(discounted).isCloseTo(1.5, within(0.001));
    }

    // Branch: applyDiscount with full discount
    @Test
    void fullDiscountReturnsZero() {
        cart.addItem(apple, 2);

        double discounted = cart.applyDiscount(100);

        assertThat(discounted).isEqualTo(0.0);
    }

    // Branch: total on empty cart
    @Test
    void emptyCartTotalIsZero() {
        assertThat(cart.total()).isEqualTo(0.0);
    }

    // Branch: total on non-empty cart
    @Test
    void nonEmptyCartTotalCalculatedCorrectly() {
        cart.addItem(apple, 2);   // Should be 3.0
        cart.addItem(banana, 5); // should be 4.0

        assertThat(cart.total()).isEqualTo(7.0);
    }

    // Branch: clear removes all items
    @Test
    void clearRemovesEverything() {
        cart.addItem(apple, 2);
        cart.addItem(banana, 1);

        cart.clear();

        assertThat(cart.itemCount()).isEqualTo(0);
        assertThat(cart.total()).isEqualTo(0.0);
    }

    // Branch: getItems returns unmodifiable list
    @Test
    void getItemsReturnsUnmodifiableList() {
        cart.addItem(apple, 1);

        assertThatThrownBy(() -> cart.getItems().add(new CartItem(banana, 1)))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    //Bonus Question Explanation

    /*Survived Mutant 1
      It survived in code line "if (quantity <= 0)"
      This mutant survived because the test did not distinguish between boundary cases for zero and negative quantities.
      To fix this, we would create separate test for negative values.
    */

    /*Survived Mutant 2
      It survived in code line "return String.format(...)" because this method was never tested.
      To fix this we would create separate test which uses this method.
    */
    // -----------------------------------------------------------------------

}
