package src;

import java.util.ArrayList;
import java.util.List;

public class League {

    private List<Team> teams;
    private List<Season> seasons;
    private Season currentSeason;
    private int currentYear;

    public League(List<Team> teams) {
        this.teams = teams;
        this.seasons = new ArrayList<>();
        this.currentYear = 1;
    }

    // Season Lifecycle
    public void startNewSeason() {

        for (Team t : teams) {
            t.resetSeasonStats();
        }

        currentSeason = new Season(teams);
        seasons.add(currentSeason);
    }

    public void endCurrentSeason() {
        currentSeason = null;
        currentYear++;
    }

    public void playNextGame() {
        ensureSeason();
        currentSeason.playNextGame();
    }

    public void playNextWeek() {
        ensureSeason();
        currentSeason.playNextWeek();
    }

    public void playFullSeason() {
        ensureSeason();
        currentSeason.playFullRegularSeason();
        endCurrentSeason();
    }

    public Season getCurrentSeason() {
        return currentSeason;
    }

    public List<Season> getSeasons() {
        return seasons;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public int getCurrentYear() {
        return currentYear;
    }

    private void ensureSeason() {
        if (currentSeason == null) {
            throw new IllegalStateException("No active season. Call startNewSeason() first.");
        }
    }

    public void resetLeague() {
        seasons.clear();
        currentSeason = null;
        currentYear = 1;

        for (Team t : teams) {
            t.resetSeasonStats();
        }
    }
}