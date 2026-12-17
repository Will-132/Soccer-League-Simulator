public class LeagueConfig
{
    public double homeEloBonus = 3.0;      
    public double goalScale = 0.04;       
    public double eloScale = 25.0;         
    public double kFactor = 2;         
    public double baseGoals = 1.375;      
    public int maxGoals = 5;             

    public LeagueConfig() {}            
    
    public LeagueConfig(double homeEloBonus, double eloScale, double kFactor,
                        double baseGoals, double goalScale)
    {
        this.homeEloBonus = homeEloBonus;
        this.eloScale = eloScale;
        this.kFactor = kFactor;
        this.baseGoals = baseGoals;
        this.goalScale = goalScale;
    }
    
    public double odds(double eloA, double eloB)
    {
        return 1.0 / (1.0 + Math.pow(10, (eloB - eloA) / eloScale));
    }

    public double[] expectedGoals(double eloA, double eloB, boolean aHome)
    {
        double effA = eloA + (aHome ? homeEloBonus : 0);
        double effB = eloB + (aHome ? 0 : homeEloBonus);
        double gap = effA - effB;
        return new double[] {
            baseGoals + gap * goalScale,
            baseGoals - gap * goalScale
        };
    }

    public double eloChange(double expected, double actual)
    {
        return kFactor * (actual - expected);
    }

}
