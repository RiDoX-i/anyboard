package com.anyboard.mygame;

import com.anyboard.game.GameChecker;
import org.junit.jupiter.api.Test;

class MyGameTest {

    /** Keep this test: it finds most mistakes in new rules and explains them. */
    @Test
    void theRulesAreSound() {
        GameChecker.check(new MyGame(), 20);
    }
}
