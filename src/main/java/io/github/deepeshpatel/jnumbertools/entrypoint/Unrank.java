package io.github.deepeshpatel.jnumbertools.entrypoint;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.builders.CombinationUnrankOfBuilder;
import io.github.deepeshpatel.jnumbertools.builders.PermutationUnrankOfBuilder;

/** Static entry point for reconstructing permutations, derangements and combinations from zero-based ranks.
 * <p>Use {@link #permutation()} or {@link #combination()} to obtain the corresponding unrank builder.
 * An optional shared {@link io.github.deepeshpatel.jnumbertools.datastructure.Calculator} can be
 * supplied to reuse combinatorial caches.</p>
 */
public final class Unrank {

    private Unrank() { }

    /** Returns a builder for unranking permutations and derangements.
     * @return unranking builder with a new calculator
     */

    public static PermutationUnrankOfBuilder permutation() {
        return new PermutationUnrankOfBuilder(new Calculator());
    }

    /** Returns a builder for unranking permutations and derangements using a shared calculator.
     * @param sharedCalculator calculator whose combinatorial caches are reused
     * @return permutation and derangement unranking builder
     * @throws NullPointerException if sharedCalculator is null
     */
    public static PermutationUnrankOfBuilder permutation(Calculator sharedCalculator) {
        return new PermutationUnrankOfBuilder(sharedCalculator);
    }

    /** Returns a builder for unranking combinations.
     * @return combination unranking builder with a new calculator
     */
    public static CombinationUnrankOfBuilder combination() {
        return new CombinationUnrankOfBuilder(new Calculator());
    }

    /** Returns a builder for unranking combinations using a shared calculator.
     * @param sharedCalculator calculator whose combinatorial caches are reused
     * @return combination unranking builder
     * @throws NullPointerException if sharedCalculator is null
     */
    public static CombinationUnrankOfBuilder combination(Calculator sharedCalculator) {
        return new CombinationUnrankOfBuilder(sharedCalculator);
    }
}
