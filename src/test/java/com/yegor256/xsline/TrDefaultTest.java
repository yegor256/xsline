/*
 * SPDX-FileCopyrightText: Copyright (c) 2022-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.yegor256.xsline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link TrDefault}.
 *
 * @since 0.4.0
 */
final class TrDefaultTest {

    @Test
    void startWithMany() {
        MatcherAssert.assertThat(
            new TrFast(
                new TrDefault<>(
                    new StClasspath("add-id.xsl"),
                    new StClasspath("add-brackets.xsl")
                )
            ),
            Matchers.iterableWithSize(2)
        );
    }

    @Test
    void prohibitsIteratorRemovalAfterWith() {
        final Train<String> train = new TrDefault<String>().with("alpha");
        final Iterator<String> iterator = train.iterator();
        iterator.next();
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    @Test
    void retainsElementsAfterBlockedRemoval() {
        final Train<String> train = new TrDefault<String>().with("alpha");
        final Iterator<String> iterator = train.iterator();
        iterator.next();
        boolean retained = false;
        try {
            iterator.remove();
        } catch (final UnsupportedOperationException ex) {
            retained = train.iterator().hasNext();
        }
        MatcherAssert.assertThat(retained, Matchers.is(true));
    }

    @Test
    void isolatesIterableFromMutation() {
        final List<String> source = new ArrayList<>(
            Arrays.asList("alpha", "beta")
        );
        final Train<String> train = new TrDefault<>(source);
        source.add("gamma");
        source.remove(0);
        MatcherAssert.assertThat(train, Matchers.contains("alpha", "beta"));
    }

    @Test
    void prohibitsIteratorRemovalFromIterable() {
        final Train<String> train = new TrDefault<>(
            Arrays.asList("alpha", "beta")
        );
        final Iterator<String> iterator = train.iterator();
        iterator.next();
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    @Test
    void isolatesVarargsFromMutation() {
        final String[] items = {"alpha", "beta"};
        final Train<String> train = new TrDefault<>(items);
        items[0] = "changed";
        MatcherAssert.assertThat(train, Matchers.contains("alpha", "beta"));
    }

    @Test
    void prohibitsIteratorRemovalFromVarargs() {
        final Train<String> train = new TrDefault<>("alpha", "beta");
        final Iterator<String> iterator = train.iterator();
        iterator.next();
        Assertions.assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    @Test
    void preservesNullElementsInSnapshot() {
        MatcherAssert.assertThat(
            new TrDefault<>(
                Arrays.asList("alpha", null, "beta")
            ).with(null),
            Matchers.contains("alpha", null, "beta", null)
        );
    }

    @Test
    void iteratesEmptyTrain() {
        MatcherAssert.assertThat(
            new TrDefault<>().iterator().hasNext(),
            Matchers.is(false)
        );
    }

    @Test
    void emptiesPopulatedTrain() {
        MatcherAssert.assertThat(
            new TrDefault<>("alpha").empty().iterator().hasNext(),
            Matchers.is(false)
        );
    }
}
