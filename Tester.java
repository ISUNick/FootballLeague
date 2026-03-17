package src;

import java.util.*;

public class Tester {

    private static final int NUM_SEASONS = 50;

    public static void main(String[] args) {

        List<Team> teams = new ArrayList<>(buildTeams());
        League league = new League(teams);

        for (int seasonNum = 1; seasonNum <= NUM_SEASONS; seasonNum++) {

            System.out.println("\nSEASON " + seasonNum);

            league.startNewSeason();
            Season season = league.getCurrentSeason();

            // Store starting OVR
            Map<Team, Integer> startOVR = new HashMap<>();
            for (Team t : teams) {
                startOVR.put(t, t.getOvr());
            }

            // Play regular season
            season.playFullRegularSeason();
            season.updateStandings();

            List<Team> standings = season.getStandings();

            // -------- Standings --------
            System.out.println("\nStandings:");
            int rank = 1;
            for (Team t : standings) {
                System.out.printf(
                        "%2d. %-20s (%2d) %2d-%2d%n",
                        rank++,
                        t.getCity() + " " + t.getName(),
                        t.getOvr(),
                        t.getWins(),
                        t.getLosses()
                );
            }

            // -------- Playoffs --------
            System.out.println("\nPlayoffs:");

            List<Team> seeds = new ArrayList<>(standings.subList(0, 6));

            // Track playoff appearances
            for (Team t : seeds) {
                t.addPlayoffAppearance();
            }

            // ----- Round 1 -----
            Team r1a1 = seeds.get(2);
            Team r1a2 = seeds.get(5);
            Team r1b1 = seeds.get(3);
            Team r1b2 = seeds.get(4);

            Team r1w1 = playGame(r1a1, r1a2);
            Team r1w2 = playGame(r1b1, r1b2);

            System.out.printf("R1: %s def. %s%n",
                    r1w1.getCity() + " " + r1w1.getName(),
                    (r1w1 == r1a1 ? r1a2.getCity() + " " + r1a2.getName()
                                  : r1a1.getCity() + " " + r1a1.getName()));

            System.out.printf("R1: %s def. %s%n",
                    r1w2.getCity() + " " + r1w2.getName(),
                    (r1w2 == r1b1 ? r1b2.getCity() + " " + r1b2.getName()
                                  : r1b1.getCity() + " " + r1b1.getName()));

            // ----- Reseeding -----
            Team lower = seeds.indexOf(r1w1) > seeds.indexOf(r1w2) ? r1w1 : r1w2;
            Team higher = (lower == r1w1) ? r1w2 : r1w1;

            // ----- Round 2 -----
            Team r2a1 = seeds.get(0);
            Team r2a2 = lower;

            Team r2b1 = seeds.get(1);
            Team r2b2 = higher;

            Team r2w1 = playGame(r2a1, r2a2);
            Team r2w2 = playGame(r2b1, r2b2);

            System.out.printf("R2: %s def. %s%n",
                    r2w1.getCity() + " " + r2w1.getName(),
                    (r2w1 == r2a1 ? r2a2.getCity() + " " + r2a2.getName()
                                  : r2a1.getCity() + " " + r2a1.getName()));

            System.out.printf("R2: %s def. %s%n",
                    r2w2.getCity() + " " + r2w2.getName(),
                    (r2w2 == r2b1 ? r2b2.getCity() + " " + r2b2.getName()
                                  : r2b1.getCity() + " " + r2b1.getName()));

            // ----- Final -----
            Team champion = playGame(r2w1, r2w2);

            System.out.printf("Final: %s def. %s%n",
                    champion.getCity() + " " + champion.getName(),
                    (champion == r2w1 ? r2w2.getCity() + " " + r2w2.getName()
                                      : r2w1.getCity() + " " + r2w1.getName()));

            System.out.println("Champion: " + champion.getCity() + " " + champion.getName());

            // Track finals + championship
            r2w1.addChampionshipAppearance();
            r2w2.addChampionshipAppearance();
            champion.addChampionship();

            // -------- Offseason --------
            season.runOffseason();

            System.out.println("\nOVR Changes:");
            for (Team t : standings) {

                int before = startOVR.get(t);
                int after = t.getOvr();
                int delta = after - before;

                System.out.printf(
                        "%-20s %2d -> %2d (%+d)%n",
                        t.getCity() + " " + t.getName(),
                        before,
                        after,
                        delta
                );
            }

            league.endCurrentSeason();
        }

        // -------- ALL-TIME STATS --------
        System.out.println("\nALL-TIME TEAM STATS:\n");

        // Header (optional but looks clean)
        System.out.printf(
            "%-24s | %7s | %5s | %6s | %8s | %9s%n",
            "Team", "Record", "Chips", "Finals", "Playoffs", "Pt Diff"
        );

        System.out.println("--------------------------------------------------------------------------");

        for (Team t : teams) {

            String teamName = t.getCity() + " " + t.getName();
            int wins = t.getCareerWins();
            int losses = t.getCareerLosses();
            int diff = t.getPointsFor() - t.getPointsAgainst();

            System.out.printf(
                "%-24s | %3d-%-3d | %5d | %6d | %8d | %+9d%n",
                teamName,
                wins,
                losses,
                t.getCareerChampionships(),
                t.getCareerChampionshipAppearances(),
                t.getCareerPlayoffAppearances(),
                diff
            );
        }
    }

    // -------- GAME SIM --------
    private static Team playGame(Team a, Team b) {
        Game g = new Game(a, b);
        new GameSim(g);

        int aScore = g.getAwayScore();
        int bScore = g.getHomeScore();

        if (aScore > bScore) {
            a.addWin(aScore, bScore);
            b.addLoss(bScore, aScore);
            return a;
        } else {
            b.addWin(bScore, aScore);
            a.addLoss(aScore, bScore);
            return b;
        }
    }

    // -------- TEAMS --------
    private static List<Team> buildTeams() {
        return List.of(
            new Team(1, "DC", "Gladiators", 73),
            new Team(2, "Baltimore", "Nightcrawlers", 94),
            new Team(3, "Carolina", "Shuttlers", 76),
            new Team(4, "New York", "Millenium", 70),
            new Team(5, "Detroit", "Engineers", 75),
            new Team(6, "Chicago", "Force", 67),
            new Team(7, "Juneau", "Icebergs", 97),
            new Team(8, "Seattle", "Sea Lions", 75),
            new Team(9, "San Francisco", "Silicon", 77),
            new Team(10, "New Orleans", "Sound", 81),
            new Team(11, "Madison", "Beavers", 86),
            new Team(12, "Honolulu", "Horizon", 75)
        );
    }
}