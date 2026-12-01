package com.planit.api.models;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DestinationModelTest {

    @Test
    void incrementViewCountStartsAtOneWhenNull() {
        DestinationModel destination = new DestinationModel();

        destination.incrementViewCount();

        assertThat(destination.getViewCount()).isEqualTo(1);
    }

    @Test
    void incrementViewCountAddsOne() {
        DestinationModel destination = DestinationModel.builder().viewCount(5).build();

        destination.incrementViewCount();

        assertThat(destination.getViewCount()).isEqualTo(6);
    }

    @Test
    void incrementFavoriteCountStartsAtOneWhenNull() {
        DestinationModel destination = new DestinationModel();

        destination.incrementFavoriteCount();

        assertThat(destination.getFavoriteCount()).isEqualTo(1);
    }

    @Test
    void incrementFavoriteCountAddsOne() {
        DestinationModel destination = DestinationModel.builder().favoriteCount(2).build();

        destination.incrementFavoriteCount();

        assertThat(destination.getFavoriteCount()).isEqualTo(3);
    }

    @Test
    void decrementFavoriteCountSubtractsOne() {
        DestinationModel destination = DestinationModel.builder().favoriteCount(3).build();

        destination.decrementFavoriteCount();

        assertThat(destination.getFavoriteCount()).isEqualTo(2);
    }

    @Test
    void decrementFavoriteCountNeverGoesBelowZero() {
        DestinationModel nullCounter = new DestinationModel();
        DestinationModel zeroCounter = DestinationModel.builder().favoriteCount(0).build();

        nullCounter.decrementFavoriteCount();
        zeroCounter.decrementFavoriteCount();

        assertThat(nullCounter.getFavoriteCount()).isZero();
        assertThat(zeroCounter.getFavoriteCount()).isZero();
    }
}
