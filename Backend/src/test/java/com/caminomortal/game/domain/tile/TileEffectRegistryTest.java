package com.caminomortal.game.domain.tile;

import com.caminomortal.game.domain.model.enums.TileType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TileEffectRegistryTest {

    private TileEffectRegistry fullRegistry() {
        return new TileEffectRegistry(List.of(
                new StartVillageEffect(), new SafePlainsEffect(), new DarkForestEffect(),
                new NetherFortressEffect(), new SwampEffect(), new EndTileEffect()));
    }

    @Test
    void returnsEffectForEachRegisteredType() {
        TileEffectRegistry registry = fullRegistry();
        assertThat(registry.effectFor(TileType.START)).isInstanceOf(StartVillageEffect.class);
        assertThat(registry.effectFor(TileType.SWAMP)).isInstanceOf(SwampEffect.class);
        assertThat(registry.effectFor(TileType.END)).isInstanceOf(EndTileEffect.class);
    }

    @Test
    void throwsWhenTypeNotRegistered() {
        TileEffectRegistry registry = new TileEffectRegistry(List.of(new StartVillageEffect()));
        assertThatThrownBy(() -> registry.effectFor(TileType.END))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void throwsWhenDuplicateEffectForSameType() {
        assertThatThrownBy(() -> new TileEffectRegistry(List.of(
                new StartVillageEffect(), new StartVillageEffect())))
                .isInstanceOf(IllegalStateException.class);
    }
}
