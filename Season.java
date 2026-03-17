package src;

import java.io.FileWriter;
import java.util.*;

public class Season {

    private Schedule schedule;
    private List<Team> standings;

    private int currentWeek = 0;          // 0–10
    private int currentGameInWeek = 0;    // 0–5
    private Random rand = new Random();

    public Season(List<Team> teams) {
        this.schedule = new Schedule(teams);
        this.standings = new ArrayList<>(teams);
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void playFullRegularSeason() {
        while (currentWeek < 11) {
            playNextWeek();
        }
    }

    public void playNextGame() {
        if (currentWeek >= 11) return;

        List<Game> weekGames = schedule.getWeekSchedule(currentWeek);

        // Skip already-played games
        while (currentGameInWeek < weekGames.size()
                && weekGames.get(currentGameInWeek).isPlayed()) {
            currentGameInWeek++;
        }

        // If no games left, advance week
        if (currentGameInWeek >= weekGames.size()) {
            currentWeek++;
            currentGameInWeek = 0;
            updateStandings();
            return;
        }

        // Play exactly ONE game
        Game g = weekGames.get(currentGameInWeek);
        new GameSim(g);
        currentGameInWeek++;

        updateStandings();
    }

    public void playNextWeek() {
        if (currentWeek >= 11) return;

        List<Game> weekGames = schedule.getWeekSchedule(currentWeek);

        for (Game g : weekGames) {
            if (!g.isPlayed()) {
                new GameSim(g);
            }
        }

        currentWeek++;
        currentGameInWeek = 0;
        updateStandings();
    }

    public void updateStandings() {
        standings.sort((a, b) -> {
            double winPctA = a.getWins() / (double) (a.getWins() + a.getLosses());
            double winPctB = b.getWins() / (double) (b.getWins() + b.getLosses());

            if (winPctA != winPctB) {
                return Double.compare(winPctB, winPctA);
            }
            return Integer.compare(b.getNetPoints(), a.getNetPoints());
        });
    }

    public List<Team> getStandings() {
        return standings;
    }

    public void playPlayoffs() {

        updateStandings();

        List<Team> playoffTeams = standings.subList(0, 6);

        for (Team t : playoffTeams) {
            t.addPlayoffAppearance();
        }

        // Round 1
        Team r1w1 = playPlayoffGame(playoffTeams.get(2), playoffTeams.get(5));
        Team r1w2 = playPlayoffGame(playoffTeams.get(3), playoffTeams.get(4));

        // Reseed correctly
        Team lowerSeedWinner = getLowerSeed(r1w1, r1w2, playoffTeams);
        Team higherSeedWinner = (lowerSeedWinner == r1w1) ? r1w2 : r1w1;

        // Round 2
        Team r2w1 = playPlayoffGame(playoffTeams.get(0), lowerSeedWinner);
        Team r2w2 = playPlayoffGame(playoffTeams.get(1), higherSeedWinner);

        r2w1.addChampionshipAppearance();
        r2w2.addChampionshipAppearance();

        // Championship
        Team champion = playPlayoffGame(r2w1, r2w2);
        champion.addChampionship();
    }

    private Team playPlayoffGame(Team a, Team b) {
        Game g = new Game(a, b);
        new GameSim(g);
        return g.getAwayScore() > g.getHomeScore() ? a : b;
    }

    private Team getLowerSeed(Team a, Team b, List<Team> seeds) {
        return seeds.indexOf(a) > seeds.indexOf(b) ? a : b;
    }

    public void runOffseason() {

    updateStandings();

    for (int i = 0; i < standings.size(); i++) {
        Team t = standings.get(i);
        int delta = getOffseasonDelta(i + 1, t.getOvr());
        t.setOvr(delta);
    }
}


    private int getOffseasonDelta(int place, int currentOvr) {

    // Placement-based variance
    int delta = switch (place) {
        case 1 -> rand.nextInt(5) - 2;     // -2 to +2
        case 2 -> rand.nextInt(6) - 3;     // -3 to +2
        case 3 -> rand.nextInt(7) - 3;     // -3 to +3
        case 4 -> rand.nextInt(8) - 4;     // -4 to +3
        case 5 -> rand.nextInt(9) - 4;     // -4 to +4
        case 6 -> rand.nextInt(10) - 5;    // -5 to +4
        case 7 -> rand.nextInt(11) - 5;    // -5 to +5
        case 8 -> rand.nextInt(12) - 6;    // -6 to +5
        case 9 -> rand.nextInt(13) - 6;    // -6 to +6
        case 10 -> rand.nextInt(14) - 7;   // -7 to +6
        case 11 -> rand.nextInt(15) - 7;   // -7 to +7
        default -> rand.nextInt(16) - 8;   // -8 to +7
    };

    // Gentle pull toward 75 OVR
    // Very weak restoring force (prevents collapse)
    int pull = 0;

    if (currentOvr < 75) {
        pull = (75 - currentOvr) / 8;   // stronger safety net for bad teams
    } else if (currentOvr > 85) {
        pull = (75 - currentOvr) / 16;  // MUCH weaker decay for elite teams
    }
    delta += pull;

    double rand = Math.random();
    if (rand < 0.1) {

        if (place <= 3) {
            // Elite teams slightly more likely to bust
            delta -= ((int)(Math.random() * 6) + 5);   // -5 to -10
            return delta;
        } else if (place >= 9) {
            // Bad teams slightly more likely to boom
            delta += ((int)(Math.random() * 6) + 5);   // +5 to +10
            return delta;
        } else {

            if(rand < 0.05) {
            // BOOM
            delta += ((int)(Math.random() * 6) + 5);  // +5 to +10
            return delta;
            } else {
            // BUST
            delta -= ((int)(Math.random() * 6) + 5);  // -5 to -10
            return delta;
            }
        }

    }
    return delta;
}

    public void exportSeasonToCSV(String filePath) {

        try (FileWriter fw = new FileWriter(filePath)) {

            fw.write("ID,City,Name,OVR,Wins,Losses,NetPoints,Playoffs,ChampionshipGame,Champion\n");

            for (Team t : standings) {
                fw.write(String.format(
                        "%d,%s,%s,%d,%d,%d,%d,%d,%d,%d\n",
                        t.getId(),
                        t.getCity(),
                        t.getName(),
                        t.getOvr(),
                        t.getWins(),
                        t.getLosses(),
                        t.getNetPoints(),
                        t.getPlayoffAppearance(),
                        t.getChampionshipAppearance(),
                        t.getChampionship()
                ));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to write CSV", e);
        }
    }
}
