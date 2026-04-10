package tennis;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TennisTest {

    private void addPoints(TennisGame game, int player1Points, int player2Points) {
        for (int i = 0; i < player1Points; i++) {
            game.wonPoint("player1");
        }
        for (int i = 0; i < player2Points; i++) {
            game.wonPoint("player2");
        }
    }

    private void assertScore(int player1Points, int player2Points, String expectedScore) {
        TennisGame game = new TennisGame1("player1", "player2");
        addPoints(game, player1Points, player2Points);
        assertEquals(expectedScore, game.getScore());
    }

    @ParameterizedTest
    @CsvSource({
            // Scores a egalite
            "0, 0, Love-All",
            "1, 1, Fifteen-All",
            "2, 2, Thirty-All",
            "3, 3, Deuce",
            "4, 4, Deuce",
            "5, 5, Deuce",

            // Scores normaux (pas d'egalite, personne a 4 points)
            "1, 0, Fifteen-Love",
            "0, 1, Love-Fifteen",
            "2, 0, Thirty-Love",
            "0, 2, Love-Thirty",
            "3, 0, Forty-Love",
            "0, 3, Love-Forty",
            "2, 1, Thirty-Fifteen",
            "1, 2, Fifteen-Thirty",
            "3, 1, Forty-Fifteen",
            "1, 3, Fifteen-Forty",
            "3, 2, Forty-Thirty",
            "2, 3, Thirty-Forty",

            // Avantage
            "4, 3, Advantage player1",
            "3, 4, Advantage player2",
            "5, 4, Advantage player1",
            "4, 5, Advantage player2",
            "6, 5, Advantage player1",
            "5, 6, Advantage player2",

            // Victoire
            "4, 0, Win for player1",
            "0, 4, Win for player2",
            "4, 1, Win for player1",
            "1, 4, Win for player2",
            "4, 2, Win for player1",
            "2, 4, Win for player2",
            "5, 3, Win for player1",
            "3, 5, Win for player2",
            "6, 4, Win for player1",
            "4, 6, Win for player2"
    })
    void shouldReturnCorrectScore(int player1Points, int player2Points, String expectedScore) {
        assertScore(player1Points, player2Points, expectedScore);
    }
}
