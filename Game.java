package src;

public class Game {

    private Team awayTeam;
    private Team homeTeam;
    private int awayTeamOvr;
    private int homeTeamOvr;

    private int awayScore = -1;
    private int homeScore = -1;
    private boolean played = false;

    public Game(Team awayTeam, Team homeTeam) {
        this.awayTeam = awayTeam;
        this.homeTeam = homeTeam;
        this.awayTeamOvr = awayTeam.getOvr();
        this.homeTeamOvr = homeTeam.getOvr();
    }

    public Team getAwayTeam() { return awayTeam; }
    public Team getHomeTeam() { return homeTeam; }
    public int getAwayTeamOvr() { return awayTeamOvr; }
    public int getHomeTeamOvr() { return homeTeamOvr; }
    public int getAwayScore() { return awayScore; }
    public int getHomeScore() { return homeScore; }
    public boolean isPlayed() { return played; }

    public Team getOpponent(Team t) {
        if (t.equals(homeTeam)) return awayTeam;
        if (t.equals(awayTeam)) return homeTeam;
        return null;
    }

    public void setScore(int awayScore, int homeScore) {
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.played = true;

        if (homeScore > awayScore) {
            homeTeam.addWin(homeScore, awayScore);
            awayTeam.addLoss(awayScore, homeScore);
        } else if (awayScore > homeScore) {
            awayTeam.addWin(awayScore, homeScore);
            homeTeam.addLoss(homeScore, awayScore);
        } else {
            System.err.println("Ties not supported.");
        }
    }

    @Override
    public String toString() {
        return awayTeam.getName() + " @ " + homeTeam.getName();
    }
}