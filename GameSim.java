package src;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class GameSim {

    // Score distribution data
    private static Map<Integer, Integer> scoreFrequencies;
    private static int totalGames;
    private static boolean loaded = false;

    private static final Random rand = new Random();

    // Game-specific state
    private Team awayTeam;
    private Team homeTeam;
    private int awayOvr;
    private int homeOvr;

    private Team winner;
    private Team loser;

    private int score1;
    private int score2;
    private int winningScore;
    private int losingScore;

    public GameSim(Game game) {
        loadScoreFrequencies();   // loads once globally
        sim(game);
    }

    // Load CSV
    private static void loadScoreFrequencies() {
        if (loaded) return;

        scoreFrequencies = new LinkedHashMap<>();
        totalGames = 0;

        try (BufferedReader br =
                 new BufferedReader(new FileReader("data/nfl_scores.csv"))) {

            String line = br.readLine(); // skip header

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                int score = Integer.parseInt(parts[0].trim());
                int freq = Integer.parseInt(parts[1].trim());

                scoreFrequencies.put(score, freq);
                totalGames += freq;
            }

            loaded = true;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load nfl_scores.csv", e);
        }
    }

    // Run full game simulation
    private void sim(Game game) {

        // Cache teams & ratings
        awayTeam = game.getAwayTeam();
        homeTeam = game.getHomeTeam();
        awayOvr = game.getAwayTeamOvr();
        homeOvr = game.getHomeTeamOvr();

        winner = decideWinner();
        loser = (winner == awayTeam) ? homeTeam : awayTeam;

        score1 = pickScoreFromCSV();
        do {
            score2 = pickScoreFromCSV();
        } while (score2 == score1);

        if (score1 > score2) {
            winningScore = score1;
            losingScore = score2;
        } else {
            winningScore = score2;
            losingScore = score1;
        }

        if (winner == awayTeam) {
            game.setScore(winningScore, losingScore);
        } else {
            game.setScore(losingScore, winningScore);
        }
    }

    // Winner logic
    private Team decideWinner() {

    double awayWeight = Math.pow(awayOvr,9);
    double homeWeight = Math.pow(homeOvr, 9);

    double awayWinProb = awayWeight / (awayWeight + homeWeight);

    return (Math.random() < awayWinProb) ? awayTeam : homeTeam;
}



    // Score selection
    private int pickScoreFromCSV() {
        int roll = rand.nextInt(totalGames) + 1;
        int cumulative = 0;

        for (Map.Entry<Integer, Integer> entry : scoreFrequencies.entrySet()) {
            cumulative += entry.getValue();
            if (roll <= cumulative) {
                return entry.getKey();
            }
        }
        return 0; // should never happen
    }

    public Team getWinner() { return winner; }
    public Team getLoser() { return loser; }

    public int getWinningScore() { return winningScore; }
    public int getLosingScore() { return losingScore; }

    public Team getAwayTeam() { return awayTeam; }
    public Team getHomeTeam() { return homeTeam; }
}