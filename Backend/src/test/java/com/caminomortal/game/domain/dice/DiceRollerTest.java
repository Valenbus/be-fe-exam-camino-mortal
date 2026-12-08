package com.caminomortal.game.domain.dice;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiceRollerTest {

    private final RandomDiceRoller dice = new RandomDiceRoller();

    @Test
    void uniformRollStaysWithinBounds() {
        for (int i = 0; i < 500; i++) {
            int value = dice.roll(6);
            assertThat(value).isBetween(1, 6);
        }
    }

    @Test
    void rollRejectsInvalidSides() {
        assertThatThrownBy(() -> dice.roll(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void customDieAlwaysReturnsOneOfItsFaces() {
        Set<Integer> pathFaces = facesOf(PathDie.D6);
        for (int i = 0; i < 500; i++) {
            assertThat(pathFaces).contains(dice.roll(PathDie.D6));
        }

        Set<Integer> battleFaces = facesOf(BattleDie.D8);
        for (int i = 0; i < 500; i++) {
            assertThat(battleFaces).contains(dice.roll(BattleDie.D8));
        }
    }

    @Test
    void customDieEventuallyCoversEveryDistinctFace() {
        // Con suficientes tiradas deberia aparecer cada valor distinto al menos una vez.
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            seen.add(dice.roll(PathDie.D4));
        }
        assertThat(seen).containsExactlyInAnyOrder(1, 2, 4);
    }

    private Set<Integer> facesOf(Die die) {
        Set<Integer> faces = new HashSet<>();
        for (int i = 0; i < die.faceCount(); i++) {
            faces.add(die.faceAt(i));
        }
        return faces;
    }
}
