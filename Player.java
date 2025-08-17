public class Player extends Entity {
    private int health;
    private int maxHealth;
    private int experience;
    private int level;
    private Weapon equippedWeapon;
    private int coins;
    private Inventory inventory;
    private int hunger;
    private float saturation;
    private int hungerEffectTimer;
    private boolean hasHungerEffect;

    public Player(int x, int y) {
        super(x, y, '@');
        this.maxHealth = 100;
        this.health = maxHealth;
        this.experience = 0;
        this.level = 1;
        this.equippedWeapon = null;
        this.coins = 0;
        this.inventory = new Inventory(10);
        this.hunger = 20;
        this.saturation = 5.0f;
        this.hungerEffectTimer = 0;
        this.hasHungerEffect = false;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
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

    public int getExperience() {
        return experience;
    }

    public int getLevel() {
        return level;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    public void gainExperience(int xp) {
        experience += xp;
        checkLevelUp();
    }

    private void checkLevelUp() {
        int requiredXP = level * 10;
        if (experience >= requiredXP) {
            level++;
            experience -= requiredXP;
            maxHealth += 10;
            health = maxHealth;
            System.out.println("Level up! You are now level " + level + "! Health increased to " + maxHealth);
        }
    }

    public void equipWeapon(Weapon weapon) {
        this.equippedWeapon = weapon;
        System.out.println("You equipped " + weapon.getName() + "!");
    }

    public void attack(Zombie target) {
        int damage = equippedWeapon != null ? equippedWeapon.getDamage() : 10;
        target.takeDamage(damage);
    }

    public int getAttackRange() {
        return equippedWeapon != null ? equippedWeapon.getRange() : 1;
    }

    public int getCoins() {
        return coins;
    }

    public void addCoins(int amount) {
        coins += amount;
    }

    public void heal(int amount) {
        health += amount;
        if (health > maxHealth) {
            health = maxHealth;
        }
    }

    public Inventory getInventory() {
        return inventory;
    }

    public boolean addItemToInventory(Item item) {
        return inventory.addItem(item);
    }

    public int getHunger() {
        return hunger;
    }

    public float getSaturation() {
        return saturation;
    }

    public boolean hasHungerEffect() {
        return hasHungerEffect;
    }

    public void addHunger(int amount) {
        hunger = Math.min(20, hunger + amount);
    }

    public void addSaturation(float amount) {
        saturation = Math.min(hunger, saturation + amount);
    }

    public void applyHungerEffect(int duration) {
        hasHungerEffect = true;
        hungerEffectTimer = duration;
    }

    public void updateHunger() {
        hungerEffectTimer--;
        if (hungerEffectTimer <= 0) {
            hasHungerEffect = false;
            hungerEffectTimer = 0;
        }

        boolean shouldDecreaseHunger = false;
        
        if (saturation > 0) {
            float drainRate = hasHungerEffect ? 1.3f : 1.0f;
            saturation -= 0.1f * drainRate;
            if (saturation < 0) {
                saturation = 0;
            }
        } else {
            shouldDecreaseHunger = true;
        }

        if (shouldDecreaseHunger && rand.nextInt(100) < (hasHungerEffect ? 13 : 10)) {
            hunger--;
            if (hunger < 0) {
                hunger = 0;
            }
        }

        if (hunger <= 0) {
            takeDamage(1);
            System.out.println("You are starving! (-1 health)");
        } else if (hunger >= 18 && saturation > 0) {
            if (health < maxHealth && rand.nextInt(100) < 30) {
                heal(1);
                System.out.println("You feel well-fed! (+1 health)");
            }
        }
    }

    private static java.util.Random rand = new java.util.Random();
}