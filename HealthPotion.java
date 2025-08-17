public class HealthPotion extends Item {
    private int healAmount;

    public HealthPotion(int healAmount) {
        super("Health Potion", "Restores " + healAmount + " health points");
        this.healAmount = healAmount;
    }

    @Override
    public void use(Player player) {
        player.heal(healAmount);
        System.out.println("You used a health potion and restored " + healAmount + " health!");
    }
}