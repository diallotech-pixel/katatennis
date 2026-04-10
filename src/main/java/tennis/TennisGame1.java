package tennis;

public class TennisGame1 implements TennisGame {

    private static final int POINTS_BEFORE_DEUCE_OR_WIN = 4;
    private static final int ADVANTAGE_DIFFERENCE = 1;
    private static final int WIN_DIFFERENCE = 2;

    private static final String[] SCORE_NAMES = {"Love", "Fifteen", "Thirty", "Forty"};

    private int player1Score = 0;
    private int player2Score = 0;
    private final String player1Name;
    private final String player2Name;

    public TennisGame1(String player1Name, String player2Name) {
        this.player1Name = player1Name;
        this.player2Name = player2Name;
    }

    @Override
    public void wonPoint(String playerName) {
        if (player1Name.equals(playerName)) {
            player1Score++;
        } else if (player2Name.equals(playerName)) {
            player2Score++;
        } else {
            throw new IllegalArgumentException("Joueur inconnu : " + playerName);
        }
    }

    @Override
    public String getScore() {
        if (scoresAreEqual()) {
            return getEqualityScore();
        }
        if (isEndGame()) {
            return getEndGameScore();
        }
        return getNormalScore();
    }

    private boolean scoresAreEqual() {
        return player1Score == player2Score;
    }

    private boolean isEndGame() {
        return player1Score >= POINTS_BEFORE_DEUCE_OR_WIN
                || player2Score >= POINTS_BEFORE_DEUCE_OR_WIN;
    }

    private String getEqualityScore() {
        if (player1Score >= 3) {
            return "Deuce";
        }
        return SCORE_NAMES[player1Score] + "-All";
    }

    private String getEndGameScore() {
        int scoreDifference = player1Score - player2Score;
        String leadingPlayer = scoreDifference > 0 ? player1Name : player2Name;

        if (Math.abs(scoreDifference) == ADVANTAGE_DIFFERENCE) {
            return "Advantage " + leadingPlayer;
        }
        return "Win for " + leadingPlayer;
    }

    private String getNormalScore() {
        return SCORE_NAMES[player1Score] + "-" + SCORE_NAMES[player2Score];
    }
}
