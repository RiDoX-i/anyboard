package com.anyboard.ai;

import com.anyboard.game.Game;
import com.anyboard.game.Match;
import java.util.List;

/** Lets players compete, which is how you find out whether a change made your AI stronger. */
public final class Arena {

    private Arena() {}

    /**
     * Plays a number of matches and adds up the results of each player. Everybody moves up one seat
     * after each match, so that going first is not an advantage.
     *
     * @return the points of each player, in the order of the list: 1 for each win, 0.5 for each draw
     */
    public static <S, M> double[] play(Game<S, M> game, List<Player<S, M>> players, int matches) {
        if (players.size() != game.players()) {
            throw new IllegalArgumentException(
                    "This game needs " + game.players() + " players, not " + players.size());
        }
        double[] points = new double[players.size()];
        Match<S, M> match = new Match<>(game);
        for (int i = 0; i < matches; i++) {
            match.restart();
            while (!match.isOver()) {
                Player<S, M> player = players.get((match.playerToMove() + i) % players.size());
                match.play(player.chooseMove(game, match.state()));
            }
            for (int seat = 0; seat < points.length; seat++) {
                points[(seat + i) % points.length] += game.result(match.state(), seat);
            }
        }
        return points;
    }
}
