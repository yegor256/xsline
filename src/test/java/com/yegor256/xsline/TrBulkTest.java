/*
 * SPDX-FileCopyrightText: Copyright (c) 2022-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.yegor256.xsline;

import java.util.Collections;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link TrBulk}.
 *
 * @since 0.4.0
 */
final class TrBulkTest {

    @Test
    void simpleScenario() {
        MatcherAssert.assertThat(
            new TrBulk<>(new TrFast())
                .with(Collections.singletonList(new StClasspath("void.xsl")))
                .back()
                .with(new StEndless(new StClasspath("add-id.xsl"))),
            Matchers.iterableWithSize(2)
        );
    }

    @Test
    void allInCtor() {
        MatcherAssert.assertThat(
            new TrWith(
                new TrBulk<>(
                    new TrFast(),
                    new StClasspath("add-brackets.xsl"),
                    new StClasspath("void.xsl")
                ).back(),
                new StEndless(new StClasspath("add-id.xsl"))
            ),
            Matchers.iterableWithSize(3)
        );
    }

    @Test
    void withTrFastReturnsTrain() {
        MatcherAssert.assertThat(
            new TrBulk<>(new TrFast())
                .with(Collections.singletonList(new StLambda(xml -> xml)))
                .back(),
            Matchers.iterableWithSize(1)
        );
    }

    @Test
    void emptyTrFastReturnsTrain() {
        MatcherAssert.assertThat(
            new TrBulk<>(new TrFast()).empty().back(),
            Matchers.iterableWithSize(0)
        );
    }
}
