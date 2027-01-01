/*
 * SPDX-FileCopyrightText: Copyright (c) 2022-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.yegor256.xsline;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Train that accepts collections instead of individual elements.
 *
 * <p>This class may be useful when you need to add many elements
 * to a train and don't want to do this with a sequence of calls to
 * {@link Train#with(Object)}. The following code will add many
 * XSL shifts from classpath to a train:</p>
 *
 * <pre> Train&lt;Shift&gt; full = new TrBulk&lt;&gt;(new TrFast()).with(
 *   Arrays.asList(
 *     new StClasspath("/foo/test/first.xsl"),
 *     new StClasspath("/foo/test/second.xsl")
 *   )
 * ).back();</pre>
 *
 * <p>Here, the method {@link Train.Temporary#back()} is used to get the
 * train which was extended with shifts by {@link TrBulk}. The returned train
 * is a {@link Train}, because {@link Train#with(Object)} and
 * {@link Train#empty()} only promise a {@link Train} of the same element
 * type.</p>
 *
 * @param <T> Type of elements inside
 * @since 0.3.0
 */
public final class TrBulk<T> implements Train<Iterable<T>>, Train.Temporary<T> {

    /**
     * The original train.
     */
    private final Train<T> origin;

    /**
     * Ctor.
     *
     * @param train The train to start with
     * @param bulk List of elements to add immediately
     * @since 0.6.0
     */
    public TrBulk(final Train<T> train, final Iterable<T> bulk) {
        this(new TrBulk<>(train).with(bulk).back());
    }

    /**
     * Ctor.
     *
     * @param train The train to start with
     * @param bulk List of elements to add immediately
     * @since 0.10.0
     */
    @SafeVarargs
    public TrBulk(final Train<T> train, final T... bulk) {
        this(train, Arrays.asList(bulk));
    }

    /**
     * Ctor.
     *
     * @param train The train to start with
     */
    public TrBulk(final Train<T> train) {
        this.origin = train;
    }

    @Override
    public TrBulk<T> with(final Iterable<T> bulk) {
        Train<T> after = this.origin;
        for (final T shift : bulk) {
            after = after.with(shift);
        }
        return new TrBulk<>(after);
    }

    @Override
    public TrBulk<T> empty() {
        return new TrBulk<>(this.origin.empty());
    }

    @Override
    public Iterator<Iterable<T>> iterator() {
        throw new UnsupportedOperationException(
            "Don't iterate here, call back() first"
        );
    }

    @Override
    public Train<T> back() {
        return this.origin;
    }
}
