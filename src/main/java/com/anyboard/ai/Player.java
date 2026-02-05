package com.anyboard.ai;

import com.anyboard.game.Game;

/** Anything that can choose a move: a computer player, or a person behind a keyboard. */
public interface Player<S, M> {

    /** Chooses one of the legal moves. Only called while the match is not over. */
    M chooseMove(Game<S, M> game, S state);
}
