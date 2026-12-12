/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.numbersystem.involutadic;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Objects;

/**
 * Stateful lexicographic successor engine for involutions (Involutadic increment machine).
 *
 * <p>Maintains a dual-state representation — a V2 Involutadic digit array (MSD-first,
 * fixed width {@code n}, with {@code -1} for consumed positions) and a materialised
 * involution array — that are always kept consistent. Advancing to the next involution
 * in lexicographic order costs <b>amortised O(1)</b>; the involution array is available
 * in O(1) via {@link #involution()}.
 *
 * <h2>Digit-array conventions (V2)</h2>
 * <ul>
 *   <li>{@code digits[i] == -1} — position {@code i} was consumed as the right element
 *       of a 2-cycle decided at some earlier position; no free choice here.</li>
 *   <li>{@code digits[i] ==  0} — position {@code i} is a fixed point.</li>
 *   <li>{@code digits[i] >=  1} — position {@code i} is the left element of a 2-cycle;
 *       the value is the 1-based index of the chosen right-partner among all unconsumed
 *       positions {@code > i}.</li>
 * </ul>
 *
 * @author Deepesh Patel and Aditya Patel
 */
public final class InvolutadicIncrementStateMachine {

    private final int n;

    private final int[] digits;
    private final int[] maxDigit;
    private final int[] involution;

    // Persistent consumed state to avoid O(n) prefix replay
    private final boolean[] consumed;

    /**
     * Creates an increment machine at rank zero.
     * @param n number of elements; must be at least one
     * @param calculator calculator used for involution counts
     */
    public InvolutadicIncrementStateMachine(int n, Calculator calculator) {
        this(n, BigInteger.ZERO, calculator);
    }

    /**
     * Creates an increment machine at the specified rank.
     * @param n number of elements; must be at least one
     * @param rank zero-based rank
     * @param calculator calculator used for involution counts
     */
    public InvolutadicIncrementStateMachine(int n, long rank, Calculator calculator) {
        this(n, BigInteger.valueOf(rank), calculator);
    }

    /**
     * Creates an increment machine at the specified rank.
     * @param n number of elements; must be at least one
     * @param rank zero-based rank
     * @param calculator calculator used for involution counts
     */
    public InvolutadicIncrementStateMachine(int n, BigInteger rank, Calculator calculator) {
        if (n < 1) throw new IllegalArgumentException("n must be >= 1, got " + n);
        Objects.requireNonNull(rank,       "rank");
        Objects.requireNonNull(calculator, "calculator");

        this.n   = n;
        InvolutadicAlgorithms alg = new InvolutadicAlgorithms(calculator);

        this.digits     = alg.encode(rank, n);
        this.maxDigit   = new int[n];
        this.involution = new int[n];
        this.consumed   = new boolean[n];

        rebuildFromDigits();
    }

    /**
     * Returns the live array containing the current involution.
     * @return current involution array
     */
    public int[] involution() {
        return involution;
    }

    /**
     * Returns a copy of the current involutadic digits.
     * @return independent copy of the current digits
     */
    public int[] getDigits() {
        return Arrays.copyOf(digits, n);
    }

    /**
     * Advances to the next involution in lexicographic order.
     * @return {@code true} if advanced; {@code false} if already at the final involution
     */
    public boolean increment() {
        int pivot = findPivot();
        if (pivot == -1) return false;

        digits[pivot]++;
        rollbackSuffix(pivot);
        rebuildSuffix(pivot);
        return true;
    }

    /**
     * Advances to the next involution and reports the carry length.
     * @return number of active digit positions in the carry, or zero if no successor exists
     */
    public int incrementAndGetCarryLength() {
        int pivot = findPivot();
        if (pivot == -1) return 0;
        digits[pivot]++;
        rollbackSuffix(pivot);
        rebuildSuffix(pivot);

        //Note: below calculation is for benchmarking.
        // We do not need it in actual implementaion. It just degrades the performance.
        // use increment() method instead
        int carry = 0;
        for (int i = pivot; i < n; i++) {
            if (digits[i] != -1) {
                carry++;
            }
        }
        return carry;
        //return n-pivot;
    }

    // =========================================================================
    // Core Increment Logic (Zero-Allocation, Amortised O(1))
    // =========================================================================

    private int findPivot() {
        for (int i = n - 1; i >= 0; i--) {
            if (digits[i] != -1 && digits[i] < maxDigit[i]) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Selectively un-consumes only the positions in the suffix that were
     * consumed by the suffix itself (or the pivot).
     * Positions consumed by the prefix have their partner < pivot, so they are untouched.
     */
    private void rollbackSuffix(int pivot) {
        for (int i = n - 1; i >= pivot; i--) {
            if (consumed[i]) {
                int partner = involution[i];
                if (partner >= pivot) {
                    consumed[i] = false;
                    consumed[partner] = false;
                    involution[i] = i;
                    involution[partner] = partner;
                }
            }
        }
    }

    /**
     * Rebuilds the suffix from the pivot onwards.
     * Uses a dynamic totalFree counter to compute maxDigit perfectly in a single pass.
     */
    private void rebuildSuffix(int pivot) {
        // Count total free positions in the suffix before making any new decisions
        int totalFree = 0;
        for (int i = pivot; i < n; i++) {
            if (!consumed[i]) totalFree++;
        }

        // Left-to-right pass to apply decisions and compute maxDigit dynamically
        for (int i = pivot; i < n; i++) {
            if (consumed[i]) {
                // Consumed by prefix OR consumed by a suffix decision at j < i
                digits[i] = -1;
                maxDigit[i] = -1;
                continue;
            }

            // i is a decision point. Available partners = totalFree - 1
            maxDigit[i] = totalFree - 1;

            if (i > pivot) {
                digits[i] = 0; // Reset suffix to fixed points
            }

            int d = digits[i];
            if (d == 0) {
                involution[i] = i;
                consumed[i] = true;
                totalFree--;
            } else {
                int partner = findKthFree(i, d);
                involution[i] = partner;
                involution[partner] = i;
                consumed[i] = true;
                consumed[partner] = true;
                totalFree -= 2;
            }
        }
    }

    // =========================================================================
    // Initialization & Helpers
    // =========================================================================

    private void rebuildFromDigits() {
        for (int i = 0; i < n; i++) involution[i] = i;
        Arrays.fill(consumed, false);

        int totalFree = n;
        for (int pos = 0; pos < n; pos++) {
            if (consumed[pos]) {
                digits[pos] = -1;
                maxDigit[pos] = -1;
                continue;
            }

            maxDigit[pos] = totalFree - 1;
            int d = digits[pos];

            if (d == 0) {
                involution[pos] = pos;
                consumed[pos] = true;
                totalFree--;
            } else {
                int partner = findKthFree(pos, d);
                involution[pos] = partner;
                involution[partner] = pos;
                consumed[pos] = true;
                consumed[partner] = true;
                totalFree -= 2;
            }
        }
    }

    private int findKthFree(int pos, int k) {
        int count = 0;
        for (int i = pos + 1; i < n; i++) {
            if (!consumed[i]) {
                count++;
                if (count == k) return i;
            }
        }
        throw new IllegalStateException("Cannot find " + k + "-th free partner for pos=" + pos);
    }
}
