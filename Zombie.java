public class Zombie extends Entity {
    private int health;

    public Zombie(int x, int y) {
        super(x, y, 'Z');
        this.health = 30;
    }

    public int getHealth() {
        return health;
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    public void attack(Player target) {
        target.takeDamage(20);
    }
}