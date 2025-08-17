public class Coins extends Item {
    private int amount;

    public Coins(int amount) {
        super("Coins", amount + " gold coins");
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public void use(Player player) {
        player.addCoins(amount);
        System.out.println("You collected " + amount + " coins!");
    }
}