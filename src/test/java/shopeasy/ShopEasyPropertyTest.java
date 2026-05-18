package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 4 – Property-Based Testing (Chapter 5)
 *
 * <p>Target classes: {@link PriceCalculator}, {@link ShoppingCart}
 *
 * <p>Using jqwik, define and test at least <strong>3 distinct properties</strong>.
 * You must use at least one custom {@code @Provide} method.
 *
 * <h3>Suggested properties (you may use these or design your own)</h3>
 * <ul>
 *   <li><b>Monotonicity</b> – For any fixed base and tax, increasing the discount
 *       rate never increases the final price.</li>
 *   <li><b>Identity</b> – A 0% discount and 0% tax returns exactly the base price.</li>
 *   <li><b>Boundedness</b> – The result is always &gt;= 0.</li>
 *   <li><b>Cart commutativity</b> – Adding product A then B yields the same total
 *       as adding B then A.</li>
 *   <li><b>Discount transitivity</b> – Applying a 10% then another 10% discount via
 *       {@code applyDiscount} is equivalent to a single call with the compounded rate
 *       (think carefully: is this actually true for this implementation?).</li>
 * </ul>
 *
 * <h3>For each property, include a comment that answers:</h3>
 * <ol>
 *   <li>What does this property mean in plain English?</li>
 *   <li>What class of bugs would this property catch?</li>
 * </ol>
 *
 * <h3>If jqwik finds a failing case</h3>
 * Do not just fix the test. Investigate the root cause and explain it in your
 * reflection report (include the counterexample jqwik printed).
 */
class ShopEasyPropertyTest {

    // -----------------------------------------------------------------------
    // Task 4 - Property Based Testing

    // Custom provider for valid Product objects.
    // This method generates random valid products with:
    // non-empty ids, non-empty names, positive prices and valid stock quantities.
    @Provide
    Arbitrary<Product> validProducts(){
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(8),
            Arbitraries.doubles().between(0.01, 500.0),
            Arbitraries.integers().between(1, 1000)
        ).as((name, price, stock) -> new Product("P-" + name, name, price, stock));
    }

    /*
        TEST 1 | Property: Increasing the discount rate should never increase the final price.
        
        Meaning: For the same base price and tax rate, a higher discount should produce a lower or equal final price.
        Bugs Caught: Incorrect discount formula implementations such as adding discounts instead of subtracting them.
      */
    @Property
    void increasingDiscountNeverIncreasesPrice(
        @ForAll @DoubleRange(min = 0, max = 10000) double base,
        @ForAll @DoubleRange(min = 0, max = 50) double smallerDiscount,
        @ForAll @DoubleRange(min = 51, max = 100) double largerDiscount,
        @ForAll @DoubleRange(min = 0, max = 100) double tax
    ){
        PriceCalculator calculator = new PriceCalculator();

        double result1 = calculator.calculate(base, smallerDiscount, tax);
        double result2 = calculator.calculate(base, largerDiscount, tax);

        assertThat(result2).isLessThanOrEqualTo(result1);
    }

    /*
        TEST 2 | Property: 0% discount and 0% tax should return the original base price.
        
        Meaning: If there is no tax or discounts to be applied then calculator should output price unmodified.
        Bugs Caught: Possible mistakes in the calculation formula.
      */
    @Property
    void zeroDiscountAndZeroTaxReturnOriginalPrice(@ForAll @DoubleRange(min = 0, max = 10000) double base){
        PriceCalculator calculator = new PriceCalculator();
        double result = calculator.calculate(base, 0, 0);
        assertThat(result).isCloseTo(base, within(0.0001));
    }

    /*
        TEST 3 | Property: Final price should always remain non-negative.
        
        Meaning: Valid inputs should never produce negative prices.
        Bugs Caught: Incorrect calculation or invalid subtraction logic.
      */
    @Property
    void finalPriceIsNeverNegative(
        @ForAll @DoubleRange(min = 0, max = 10000) double base,
        @ForAll @DoubleRange(min = 0, max = 100) double discount,
        @ForAll @DoubleRange(min = 0, max = 100) double tax
    ){
        PriceCalculator calculator = new PriceCalculator();
        double result = calculator.calculate(base, discount, tax);
        assertThat(result).isGreaterThanOrEqualTo(0.0);
    }

    /*
        TEST 4 | Property: Adding products in different orders shouldn't change the cart total.
        
        Meaning: Insertion order shouldn't affect cart total.
        Bugs Caught: Ordering related calculation errors.
      */
    @Property
    void cartAdditionOrderDoesNotAffectTotal(
        @ForAll("validProducts") Product product1,
        @ForAll("validProducts") Product product2,
        @ForAll @IntRange(min = 1, max = 20) int quantity1,
        @ForAll @IntRange(min = 1, max = 20) int quantity2
    ){
        //Note: jqwik discovered that randomly generated products could share the same ID.
        //Since ShoppingCart merges products with identical IDs, the property test has failed.
        //The issue was fixed by constraining the property to have distinct product IDs.
        Assume.that(!product1.getId().equals(product2.getId()));

        ShoppingCart cart1 = new ShoppingCart();
        ShoppingCart cart2 = new ShoppingCart();

        //First product 1 then 2
        cart1.addItem(product1, quantity1);
        cart1.addItem(product2, quantity2);

        //Now product 2 then 1
        cart2.addItem(product2, quantity2);
        cart2.addItem(product1, quantity1);

        assertThat(cart1.total()).isCloseTo(cart2.total(), within(0.0001));
    }

    /*
        TEST 5 | Property: Applying discount should never increase the cart total.
        
        Meaning: Discounts should reduce or keep the original price.
        Bugs Caught: Errors in discount calculation or sign errors.
      */
    @Property
    void discountNeverIncreasesCartTotal(
        @ForAll("validProducts") Product product,
        @ForAll @IntRange(min = 1, max = 50) int quantity,
        @ForAll @DoubleRange(min = 0, max = 100) double discountRate
    ){
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(product, quantity);

        double original = cart.total();
        double discounted = cart.applyDiscount(discountRate);

        assertThat(discounted).isLessThanOrEqualTo(original);
    }
    // -----------------------------------------------------------------------
}
