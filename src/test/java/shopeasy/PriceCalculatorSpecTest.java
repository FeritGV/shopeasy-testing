package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 *
 * <p>Your goal is to test {@code PriceCalculator.calculate(basePrice, discountRate, taxRate)}
 * using the domain testing technique from Chapter 2:
 * <ol>
 *   <li>Identify equivalence partitions for each input dimension.</li>
 *   <li>Identify boundary values between partitions (on-point / off-point).</li>
 *   <li>Write at least 10 meaningful test cases that cover both partitions and boundaries.</li>
 *   <li>Use {@code @ParameterizedTest} with {@code @CsvSource} for tests that share structure.</li>
 *   <li>Add a comment above each test method explaining which partition or boundary it covers.</li>
 * </ol>
 *
 * <h3>Input dimensions to consider</h3>
 * <ul>
 *   <li><b>basePrice</b>  – zero, positive, very large</li>
 *   <li><b>discountRate</b> – 0 (no discount), (0,100) typical, 100 (full discount)</li>
 *   <li><b>taxRate</b>    – 0 (no tax), (0,100) typical, 100 (100% tax)</li>
 * </ul>
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;
    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    // -----------------------------------------------------------------------
    // TASK 1 - Specification Based Testing

    /** TEST 1 | Partition: zero base price - result must always be 0 even if discount and tax rates are not 0 */
    @Test
    void zeroPriceAlwaysReturnsZero() {
        assertThat(calculator.calculate(0, 20, 15)).isEqualTo(0.0);
    }

    /** TEST 2 | Boundary: discountRate at lower bound (0%) - no discount applied */
    @Test
    void discountRateZeroMeansNoDiscount() {
        double result = calculator.calculate(100, 0, 0);
        assertThat(result).isEqualTo(100.0);
    }

    /** TEST 3 | Boundary: discountRate at upper bound (100%) - final result becomes 0 because of full discount */
    @Test
    void discountRateHundredMeansFullDiscount() {
        double result = calculator.calculate(100, 100, 20);
        assertThat(result).isEqualTo(0.0);
    }

    /** TEST 4 | Boundary: taxRate at lower bound (0%) - no tax is added */
    @Test
    void taxRateZeroMeansNoTax() {
        double result = calculator.calculate(100, 10, 0);
        assertThat(result).isEqualTo(90.0);
    }

    /** TEST 5 | Boundary: taxRate at upper bound (100%) - discounted price is doubled */
    @Test
    void taxRateHundredDoublesDiscountedPrice() {
        double result = calculator.calculate(100, 20, 100);
        assertThat(result).isEqualTo(160.0); // 160.0 = DiscountedPrice * 2 = 80.0 * 2
    }

    /** TEST 6 | Partition: typical positive values - checks if given input parameters produce the expected result */
    @ParameterizedTest(name = "base={0}, disc={1}, tax={2} => {3}")
    @CsvSource({
        //base, discount, tax -> expected
        "100, 10, 20, 108",
        "200, 25, 10, 165",
        "50,  50, 20, 30",
        "80,   0, 25, 100",
        "120, 10, 10, 118.8"
    })
    void typicalValuesProduceExpectedResults(double base, double discount, double tax, double expected) {
        assertThat(calculator.calculate(base, discount, tax)).isCloseTo(expected, within(0.001));
    }

    /** TEST 7 | Partition: very large base price - checks if very large base prices are handled correctly */
    @Test
    void veryLargeBasePriceHandledCorrectly(){
        double result = calculator.calculate(1_000_000, 10, 20);

        // (1,000,000 * 0.9) * 1.2 -> 1,080,000
        assertThat(result).isEqualTo(1_080_000);
    }

    /** TEST 8 | Boundary: tiny positive discount above 0 - ensures that giving tiny discount reduces prices slightly*/
    @Test
    void verySmallDiscountReducesPriceSlightly() {
        double result = calculator.calculate(100, 0.01, 0);

        assertThat(result).isCloseTo(99.99, within(0.001));
    }

    /** TEST 9 | Boundary: tiny positive tax above 0 - tiny positive tax value increases final price slightly*/
    @Test
    void verySmallTaxIncreasesPriceSlightly() {
        double result = calculator.calculate(100, 0, 0.01);

        assertThat(result).isCloseTo(100.01, within(0.001));
    }

    /** TEST 10 | Partition: both discount and tax applied together - we get sure that both discount and tax works correctly together*/
    @Test
    void discountAppliedBeforeTax() {
        double result = calculator.calculate(100, 50, 10);

        // 100 -> 50 after discount -> 55 after tax
        assertThat(result).isEqualTo(55.0);
    }
    // -----------------------------------------------------------------------

}
