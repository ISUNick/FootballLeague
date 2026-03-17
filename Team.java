package src;

public class Team {

    private int id;
    private String city;
    private String name;

    private int ovr;

    private int wins = 0;
    private int losses = 0;
    private int careerWins = 0;
    private int careerLosses = 0;
    private int pointsFor = 0;
    private int pointsAgainst = 0;
    private int streak = 0;

    private int championship = 0;
    private int playoffAppearance = 0;
    private int championshipAppearance = 0;

    private int careerPlayoffAppearances = 0;
    private int careerChampionshipAppearances = 0;
    private int careerChampionships = 0;

    public Team(int id, String city, String name, int ovr) {
        this.id = id;
        this.city = city;
        this.name = name;
        this.ovr = ovr;
    }

    public int getId() { return id; }
    public String getCity() { return city; }
    public String getName() { return name; }
    public int getOvr() { return ovr; }

    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getPointsFor() { return pointsFor; }
    public int getPointsAgainst() { return pointsAgainst; }
    public int getStreak() { return streak; }

    public int getChampionship() { return championship; }
    public int getPlayoffAppearance() { return playoffAppearance; }
    public int getChampionshipAppearance() { return championshipAppearance; }

    public int getCareerPlayoffAppearances() {
        return careerPlayoffAppearances;
    }

    public int getCareerChampionshipAppearances() {
        return careerChampionshipAppearances;
    }

    public int getCareerChampionships() {
        return careerChampionships;
    }

    public int getNetPoints() {
        return pointsFor - pointsAgainst;
    }

    public void addWin(int pointsScored, int pointsAllowed) {
        wins++;
        addCareerWin();
        pointsFor += pointsScored;
        pointsAgainst += pointsAllowed;
        streak = (streak >= 0) ? streak + 1 : 1;
    }

    public void addLoss(int pointsScored, int pointsAllowed) {
        losses++;
        addCareerLoss();
        pointsFor += pointsScored;
        pointsAgainst += pointsAllowed;
        streak = (streak <= 0) ? streak - 1 : -1;
    }

    public void addCareerWin() {
        careerWins++;
    }

    public void addCareerLoss() {
        careerLosses++;
    }

    public int getCareerWins() {
        return careerWins;
    }

    public int getCareerLosses() {
        return careerLosses;
    }

    public void setOvr(int ovrChange) {
        this.ovr += ovrChange;

        if (ovr < 50) ovr = 50;
        if (ovr > 99) ovr = 99;
    }

    public void addPlayoffAppearance() {
        playoffAppearance = 1;
        careerPlayoffAppearances++;
    }

    public void addChampionshipAppearance() {
        championshipAppearance = 1;
        careerChampionshipAppearances++;
    }

    public void addChampionship() {
        championship = 1;
        careerChampionships++;
    }

    public void resetSeasonStats() {
        wins = 0;
        losses = 0;
        pointsFor = 0;
        pointsAgainst = 0;
        streak = 0;
        championship = 0;
        playoffAppearance = 0;
        championshipAppearance = 0;
    }
}

