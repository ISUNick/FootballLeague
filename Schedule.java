package src;

import java.util.*;

public class Schedule {

    private final int WEEKS = 11;

    private List<List<Game>> weeklySchedule;

    private Map<Team, List<Game>> teamSchedules;

    public Schedule(List<Team> teams) {
        if (teams.size() != 12) {
            throw new IllegalArgumentException("Schedule requires exactly 12 teams.");
        }

        buildSchedule(new ArrayList<>(teams));
    }


    // Core schedule builder (round-robin circle method)
    private void buildSchedule(List<Team> teams) {

        // Shuffle to randomize schedule each time
        Collections.shuffle(teams);

        weeklySchedule = new ArrayList<>();
        teamSchedules = new HashMap<>();

        for (Team t : teams) {
            teamSchedules.put(t, new ArrayList<>());
        }

        List<Team> rotating = new ArrayList<>(teams);

        for (int week = 0; week < WEEKS; week++) {

            List<Game> gamesThisWeek = new ArrayList<>();

            for (int i = 0; i < teams.size() / 2; i++) {
                Team t1 = rotating.get(i);
                Team t2 = rotating.get(teams.size() - 1 - i);

                Game game = new Game(t1, t2);
                gamesThisWeek.add(game);

                teamSchedules.get(t1).add(game);
                teamSchedules.get(t2).add(game);
            }

            weeklySchedule.add(gamesThisWeek);

            rotating = rotateTeams(rotating);
        }
    }

    private List<Team> rotateTeams(List<Team> teams) {
        List<Team> rotated = new ArrayList<>();
        rotated.add(teams.get(0));
        rotated.add(teams.get(teams.size() - 1));
        rotated.addAll(teams.subList(1, teams.size() - 1));
        return rotated;
    }

    public List<List<Game>> getWeeklySchedule() {
        return weeklySchedule;
    }

    public List<Game> getTeamSchedule(Team team) {
        return teamSchedules.get(team);
    }

    public List<Game> getWeekSchedule(int week) {
        return weeklySchedule.get(week);
    }
}