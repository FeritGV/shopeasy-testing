package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 3 – Design by Contract (Chapter 4)
 *
 * <p>This task has two parts:
 *
 * <h3>Part A – Add contracts to production code</h3>
 * Open {@link ShoppingCart} and {@link PriceCalculator} and add {@code assert}
 * statements for the pre-conditions and post-conditions described in their Javadoc.
 * Note: assertions are enabled via {@code -ea} in Maven Surefire (already configured
 * in {@code pom.xml}).
 *
 * <p>Contracts to implement:
 * <ul>
 *   <li><b>ShoppingCart.addItem</b>: pre — {@code product != null}, {@code quantity > 0};
 *       post — {@code itemCount()} increased or product quantity updated.</li>
 *   <li><b>ShoppingCart.applyDiscount</b>: pre — {@code 0 <= discountRate <= 100};
 *       post — result &lt;= {@code total()} when {@code discountRate > 0}.</li>
 *   <li><b>PriceCalculator.calculate</b>: pre — {@code basePrice >= 0},
 *       {@code 0 <= discountRate <= 100}, {@code 0 <= taxRate <= 100};
 *       post — result {@code >= 0}.</li>
 *   <li><b>ShoppingCart invariant</b>: {@code total() >= 0} after any operation.</li>
 * </ul>
 *
 * <h3>Part B – Write contract tests</h3>
 * Write tests below that:
 * <ol>
 *   <li>Verify contracts hold for valid inputs (positive tests).</li>
 *   <li>Verify contracts are violated ({@code AssertionError}) for invalid inputs (negative tests).</li>
 * </ol>
 *
 * <p>Use {@code assertThatThrownBy(...).isInstanceOf(AssertionError.class)} to test violations.
 */
class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart       = new ShoppingCart();
        calculator = new PriceCalculator();
        product    = new Product("P001", "Widget", 10.0, 50);
    }

    // -----------------------------------------------------------------------
    // Task 3 - Design by Contract

    // -----------------------------------------------------------------------
    // ShoppingCart.addItem pre-condition tests ////
    // -----------------------------------------------------------------------

    // Adding null item to cart must throw assertion error.
    @Test
    void addItem_nullProduct_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(null, 1))
                .isInstanceOf(AssertionError.class);
    }

    // Adding item with zero quantity to cart must throw assertion error.
    @Test
    void addItem_zeroQuantity_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, 0))
                .isInstanceOf(AssertionError.class);
    }

    // Adding item with negative quantity to cart must throw assertion error.
    @Test
    void addItem_negativeQuantity_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, -5))
                .isInstanceOf(AssertionError.class);
    }

    // After adding an item with valid inputs, the item count in cart must be 1.
    @Test
    void addItem_validInput_shouldSatisfyContract() {
        assertThatCode(() -> cart.addItem(product, 3))
                .doesNotThrowAnyException();

        assertThat(cart.itemCount()).isEqualTo(1);
    }

    // -----------------------------------------------------------------------
    // ShoppingCart.applyDiscount contract tests
    // -----------------------------------------------------------------------

    // Applying negative discount must throw assertion error.
    @Test
    void applyDiscount_negativeRate_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.applyDiscount(-1))
                .isInstanceOf(AssertionError.class);
    }

    // Applying discount higher than 100 percent must throw assertion error.
    @Test
    void applyDiscount_rateAboveHundred_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.applyDiscount(150))
                .isInstanceOf(AssertionError.class);
    }

    // Applying discount with valid value must make discounted price less than original price.
    @Test
    void applyDiscount_validRate_shouldSatisfyPostCondition() {
        cart.addItem(product, 2);

        double original = cart.total();
        double discounted = cart.applyDiscount(20);

        assertThat(discounted).isLessThan(original);
    }

    // -----------------------------------------------------------------------
    // PriceCalculator.calculate contract tests
    // -----------------------------------------------------------------------

    // Negative base price must throw assertion error.
    @Test
    void calculate_negativeBasePrice_shouldViolatePreCondition() {
        assertThatThrownBy(() ->
                calculator.calculate(-10, 10, 10))
                .isInstanceOf(AssertionError.class);
    }

    // Negative discount rate must throw assertion error.
    @Test
    void calculate_negativeDiscount_shouldViolatePreCondition() {
        assertThatThrownBy(() ->
                calculator.calculate(100, -5, 10))
                .isInstanceOf(AssertionError.class);
    }

    // Discount rate above 100 must throw assertion error.
    @Test
    void calculate_discountAboveHundred_shouldViolatePreCondition() {
        assertThatThrownBy(() ->
                calculator.calculate(100, 150, 10))
                .isInstanceOf(AssertionError.class);
    }

    // Negative tax rate must throw assertion error.
    @Test
    void calculate_negativeTax_shouldViolatePreCondition() {
        assertThatThrownBy(() ->
                calculator.calculate(100, 10, -5))
                .isInstanceOf(AssertionError.class);
    }

    // Tax rate above 100 must throw assertion error.
    @Test
    void calculate_taxAboveHundred_shouldViolatePreCondition() {
        assertThatThrownBy(() ->
                calculator.calculate(100, 10, 150))
                .isInstanceOf(AssertionError.class);
    }

    // Calculating final price with valid inputs must output 0 or positive number.
    @Test
    void calculate_validInput_shouldSatisfyPostCondition() {
        double result = calculator.calculate(100, 10, 20);

        assertThat(result).isGreaterThanOrEqualTo(0);
    }

    // -----------------------------------------------------------------------
    // ShoppingCart invariant tests
    // -----------------------------------------------------------------------

    // Total price of cart must never be negative
    @Test
    void cartTotalShouldAlwaysRemainNonNegative() {
        cart.addItem(product, 5);

        assertThat(cart.total()).isGreaterThanOrEqualTo(0);

        cart.applyDiscount(50);

        assertThat(cart.total()).isGreaterThanOrEqualTo(0);
    }

    // -----------------------------------------------------------------------

}
