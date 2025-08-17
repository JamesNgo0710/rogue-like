import java.util.Random;

public class RottenFlesh extends Item {
    private static Random rand = new Random();

    public RottenFlesh() {
        super("Rotten Flesh", "Foul-smelling zombie meat. Restores 4 hunger but may cause hunger effect.");
    }

    @Override
    public void use(Player player) {
        player.addHunger(4);
        player.addSaturation(0.8f);
        
        if (rand.nextInt(100) < 30) {
            player.applyHungerEffect(30);
            System.out.println("You ate rotten flesh. You feel sick! (Hunger drains 30% faster for 30 seconds)");
        } else {
            System.out.println("You ate rotten flesh. It tastes awful but fills you up.");
        }
    }
}