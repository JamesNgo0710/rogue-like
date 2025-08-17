public abstract class Weapon extends Item {
    protected int damage;
    protected int range;

    public Weapon(String name, String description, int damage, int range) {
        super(name, description);
        this.damage = damage;
        this.range = range;
    }

    public int getDamage() {
        return damage;
    }

    public int getRange() {
        return range;
    }

    @Override
    public void use(Player player) {
        player.equipWeapon(this);
    }
}