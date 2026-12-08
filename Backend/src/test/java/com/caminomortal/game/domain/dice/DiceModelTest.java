package com.caminomortal.game.domain.dice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica las caras grabadas en los nuevos dados de camino y de pelea, y la
 * resolucion de la eleccion de dados.
 */
class DiceModelTest {

    @Test
    void pathDiceHaveTheExpectedFaces() {
        assertThat(faces(PathDie.D3)).containsExactly(1, 2, 3);
        assertThat(faces(PathDie.D4)).containsExactly(1, 1, 2, 4);
        assertThat(faces(PathDie.D6)).containsExactly(0, 1, 1, 3, 3, 4);
        assertThat(faces(PathDie.D8)).containsExactly(0, 0, 1, 1, 2, 2, 3, 4);
        assertThat(PathDie.D6.label()).isEqualTo("d6");
        assertThat(PathDie.D8.faceCount()).isEqualTo(8);
    }

    @Test
    void battleDiceHaveTheExpectedFaces() {
        assertThat(faces(BattleDie.D4)).containsExactly(1, 3, 3, 5);
        assertThat(faces(BattleDie.D6)).containsExactly(0, 1, 2, 3, 5, 5);
        assertThat(faces(BattleDie.D8)).containsExactly(0, 0, 2, 2, 3, 4, 4, 5);
        assertThat(BattleDie.D4.label()).isEqualTo("d4");
        assertThat(BattleDie.D6.faceCount()).isEqualTo(6);
    }

    @Test
    void diceChoiceOfFillsInDefaultsForNulls() {
        DiceChoice both = DiceChoice.of(PathDie.D3, BattleDie.D8);
        assertThat(both.pathDie()).isEqualTo(PathDie.D3);
        assertThat(both.battleDie()).isEqualTo(BattleDie.D8);

        DiceChoice defaulted = DiceChoice.of(null, null);
        assertThat(defaulted.pathDie()).isEqualTo(DiceChoice.DEFAULT.pathDie());
        assertThat(defaulted.battleDie()).isEqualTo(DiceChoice.DEFAULT.battleDie());
        assertThat(defaulted).isEqualTo(DiceChoice.DEFAULT);
    }

    @Test
    void diceChoiceOfFillsInEachDefaultIndependently() {
        assertThat(DiceChoice.of(PathDie.D8, null).battleDie()).isEqualTo(DiceChoice.DEFAULT.battleDie());
        assertThat(DiceChoice.of(null, BattleDie.D6).pathDie()).isEqualTo(DiceChoice.DEFAULT.pathDie());
    }

    private int[] faces(Die die) {
        int[] result = new int[die.faceCount()];
        for (int i = 0; i < die.faceCount(); i++) {
            result[i] = die.faceAt(i);
        }
        return result;
    }
}
