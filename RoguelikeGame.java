import java.util.Scanner;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public class RoguelikeGame {
    private static final int MAP_WIDTH = 40;
    private static final int MAP_HEIGHT = 20;
    private char[][] map;
    private Player player;
    private List<Zombie> zombies;
    private List<Graveyard> graveyards;
    private List<Chest> chests;
    private Scanner scanner;
    private boolean gameRunning;
    private Random rand;
    private int turnCount;
    private boolean isNight;

    public RoguelikeGame() {
        map = new char[MAP_HEIGHT][MAP_WIDTH];
        scanner = new Scanner(System.in);
        gameRunning = true;
        zombies = new ArrayList<>();
        graveyards = new ArrayList<>();
        chests = new ArrayList<>();
        rand = new Random();
        turnCount = 0;
        isNight = false;
        initializeMap();
    }

    private void initializeMap() {
        for (int y = 0; y < MAP_HEIGHT; y++) {
            for (int x = 0; x < MAP_WIDTH; x++) {
                if (y == 0 || y == MAP_HEIGHT - 1 || x == 0 || x == MAP_WIDTH - 1) {
                    map[y][x] = '#';
                } else {
                    map[y][x] = '.';
                }
            }
        }

        int centerX = MAP_WIDTH / 2;
        int centerY = MAP_HEIGHT / 2;
        player = new Player(centerX, centerY);
        zombies.add(new Zombie(MAP_WIDTH - 3, MAP_HEIGHT - 3));
        
        buildHouse();
        
        for (int i = 0; i < 8; i++) {
            int x = rand.nextInt(MAP_WIDTH - 2) + 1;
            int y = rand.nextInt(MAP_HEIGHT - 2) + 1;
            if (x != player.getX() && y != player.getY() && 
                !isOccupied(x, y) && map[y][x] != '#') {
                map[y][x] = '#';
            }
        }
        
        for (int i = 0; i < 5; i++) {
            int x = rand.nextInt(MAP_WIDTH - 2) + 1;
            int y = rand.nextInt(MAP_HEIGHT - 2) + 1;
            if (x != player.getX() && y != player.getY() && 
                !isOccupied(x, y) && map[y][x] != '#') {
                graveyards.add(new Graveyard(x, y));
            }
        }
        
        Chest treasureChest = new Chest(centerX - 2, centerY - 2);
        treasureChest.addItem(new StoneDagger());
        treasureChest.addItem(new Coins(50));
        treasureChest.addItem(new HealthPotion(30));
        chests.add(treasureChest);
    }

    private void buildHouse() {
        int centerX = MAP_WIDTH / 2;
        int centerY = MAP_HEIGHT / 2;
        int houseSize = 6;
        
        for (int y = centerY - houseSize/2; y <= centerY + houseSize/2; y++) {
            for (int x = centerX - houseSize/2; x <= centerX + houseSize/2; x++) {
                if (y == centerY - houseSize/2 || y == centerY + houseSize/2 || 
                    x == centerX - houseSize/2 || x == centerX + houseSize/2) {
                    map[y][x] = '#';
                } else {
                    map[y][x] = '.';
                }
            }
        }
        
        map[centerY][centerX + houseSize/2] = '.';
    }

    public void render() {
        System.out.print("\033[2J\033[H");
        
        char[][] displayMap = new char[MAP_HEIGHT][MAP_WIDTH];
        for (int y = 0; y < MAP_HEIGHT; y++) {
            for (int x = 0; x < MAP_WIDTH; x++) {
                displayMap[y][x] = map[y][x];
            }
        }

        displayMap[player.getY()][player.getX()] = player.getSymbol();
        
        for (Graveyard graveyard : graveyards) {
            displayMap[graveyard.getY()][graveyard.getX()] = graveyard.getSymbol();
        }
        
        for (Chest chest : chests) {
            displayMap[chest.getY()][chest.getX()] = chest.getSymbol();
        }
        
        for (Zombie zombie : zombies) {
            if (zombie.isAlive()) {
                displayMap[zombie.getY()][zombie.getX()] = zombie.getSymbol();
            }
        }

        for (int y = 0; y < MAP_HEIGHT; y++) {
            for (int x = 0; x < MAP_WIDTH; x++) {
                System.out.print(displayMap[y][x]);
            }
            System.out.println();
        }
        
        System.out.println("Use WASD to move, F to attack, E to interact, I for inventory, . to wait, Q to quit");
        System.out.println("@ = Player, Z = Zombie, # = Wall, . = Ground, G = Graveyard, C = Closed Chest, c = Open Chest");
        System.out.println("Player Health: " + player.getHealth() + "/" + player.getMaxHealth() + 
                          " | Level: " + player.getLevel() + " | XP: " + player.getExperience() + " | Coins: " + player.getCoins());
        
        String hungerBar = "";
        for (int i = 0; i < 20; i++) {
            if (i < player.getHunger()) {
                hungerBar += "=";
            } else {
                hungerBar += "-";
            }
        }
        System.out.println("Hunger: " + hungerBar + " (" + player.getHunger() + "/20)" + 
                          (player.hasHungerEffect() ? " [HUNGRY EFFECT]" : ""));
        
        System.out.println("Time: " + (isNight ? "Night" : "Day") + " | Turn: " + turnCount);
        if (player.getEquippedWeapon() != null) {
            System.out.println("Weapon: " + player.getEquippedWeapon().getName() + 
                              " (Damage: " + player.getEquippedWeapon().getDamage() + ")");
        }
    }

    public void handleInput() {
        System.out.print("Enter command: ");
        
        try {
            String input = scanner.nextLine().toLowerCase().trim();
            
            if (input.equals("q")) {
                gameRunning = false;
                return;
            }

            int newX = player.getX();
            int newY = player.getY();

            switch (input) {
                case "w":
                    newY--;
                    break;
                case "s":
                    newY++;
                    break;
                case "a":
                    newX--;
                    break;
                case "d":
                    newX++;
                    break;
                case "f":
                    attackZombie();
                    break;
                case "e":
                    interact();
                    break;
                case "i":
                    showInventory();
                    break;
                case ".":
                    System.out.println("You wait and do nothing.");
                    break;
                default:
                    System.out.println("Invalid command. Use WASD to move, F to attack, E to interact, I for inventory, . to wait, Q to quit.");
                    return;
            }

            if (!input.equals("f") && !input.equals("e") && !input.equals("i") && !input.equals(".") && isValidMove(newX, newY)) {
                player.move(newX, newY);
            }

            if (input.equals("w") || input.equals("s") || input.equals("a") || input.equals("d") || input.equals("f") || input.equals("e") || input.equals(".")) {
                moveZombies();
                checkCollisions();
                spawnZombiesFromGraveyards();
                updateDayNight();
                player.updateHunger();
            }
        } catch (Exception e) {
            System.out.println("Input error, exiting game.");
            gameRunning = false;
        }
    }

    private boolean isValidMove(int x, int y) {
        if (x < 0 || x >= MAP_WIDTH || y < 0 || y >= MAP_HEIGHT || map[y][x] == '#') {
            return false;
        }
        
        for (Chest chest : chests) {
            if (chest.getX() == x && chest.getY() == y) {
                return false;
            }
        }
        
        return true;
    }

    private void moveZombies() {
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive()) continue;
            
            int zombieX = zombie.getX();
            int zombieY = zombie.getY();
            int playerX = player.getX();
            int playerY = player.getY();
            
            double distance = Math.sqrt(Math.pow(playerX - zombieX, 2) + Math.pow(playerY - zombieY, 2));
            
            if (distance <= 3) {
                int newX = zombieX;
                int newY = zombieY;
                
                if (playerX > zombieX) {
                    newX++;
                } else if (playerX < zombieX) {
                    newX--;
                }
                
                if (playerY > zombieY) {
                    newY++;
                } else if (playerY < zombieY) {
                    newY--;
                }
                
                if (isValidMove(newX, newY) && !isZombieAt(newX, newY) && 
                    !(newX == player.getX() && newY == player.getY())) {
                    zombie.move(newX, newY);
                }
            } else {
                int direction = rand.nextInt(4);
                int newX = zombieX;
                int newY = zombieY;

                switch (direction) {
                    case 0: newY--; break;
                    case 1: newY++; break;
                    case 2: newX--; break;
                    case 3: newX++; break;
                }

                if (isValidMove(newX, newY) && !isZombieAt(newX, newY) && 
                    !(newX == player.getX() && newY == player.getY())) {
                    zombie.move(newX, newY);
                }
            }
        }
    }

    private void attackZombie() {
        int playerX = player.getX();
        int playerY = player.getY();
        
        boolean hitTarget = false;
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive()) continue;
            
            int zombieX = zombie.getX();
            int zombieY = zombie.getY();
            
            int deltaX = Math.abs(playerX - zombieX);
            int deltaY = Math.abs(playerY - zombieY);
            
            if (deltaX <= player.getAttackRange() && deltaY <= player.getAttackRange()) {
                player.attack(zombie);
                String weaponName = player.getEquippedWeapon() != null ? 
                    player.getEquippedWeapon().getName() : "fist";
                System.out.println("You attack with " + weaponName + "! Zombie health: " + zombie.getHealth());
                if (!zombie.isAlive()) {
                    System.out.println("You defeated a zombie!");
                    player.gainExperience(2);
                    System.out.println("You gained 2 XP!");
                    
                    int drops = rand.nextInt(4);
                    for (int i = 0; i < drops; i++) {
                        if (player.addItemToInventory(new RottenFlesh())) {
                            System.out.println("The zombie dropped rotten flesh!");
                        } else {
                            System.out.println("Your inventory is full! Rotten flesh falls to the ground.");
                            break;
                        }
                    }
                    if (drops == 0) {
                        System.out.println("The zombie didn't drop anything.");
                    }
                }
                hitTarget = true;
                break;
            }
        }
        
        if (!hitTarget) {
            System.out.println("No zombie in range to attack!");
        }
        
    }

    private void checkCollisions() {
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive()) continue;
            
            if (player.getX() == zombie.getX() && player.getY() == zombie.getY()) {
                zombie.attack(player);
                System.out.println("The zombie attacks you! Your health: " + player.getHealth());
                if (!player.isAlive()) {
                    System.out.println("Game Over! You died!");
                    gameRunning = false;
                    return;
                }
            }
        }
    }
    
    private boolean isOccupied(int x, int y) {
        for (Zombie zombie : zombies) {
            if (zombie.isAlive() && zombie.getX() == x && zombie.getY() == y) {
                return true;
            }
        }
        for (Graveyard graveyard : graveyards) {
            if (graveyard.getX() == x && graveyard.getY() == y) {
                return true;
            }
        }
        for (Chest chest : chests) {
            if (chest.getX() == x && chest.getY() == y) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isZombieAt(int x, int y) {
        for (Zombie zombie : zombies) {
            if (zombie.isAlive() && zombie.getX() == x && zombie.getY() == y) {
                return true;
            }
        }
        return false;
    }
    
    private int countAliveZombies() {
        int count = 0;
        for (Zombie zombie : zombies) {
            if (zombie.isAlive()) {
                count++;
            }
        }
        return count;
    }
    
    private void spawnZombiesFromGraveyards() {
        int spawnChance = isNight ? 10 : 2;
        for (Graveyard graveyard : graveyards) {
            if (rand.nextInt(100) < spawnChance) {
                int[][] directions = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
                
                for (int[] dir : directions) {
                    int spawnX = graveyard.getX() + dir[0];
                    int spawnY = graveyard.getY() + dir[1];
                    
                    if (isValidMove(spawnX, spawnY) && !isOccupied(spawnX, spawnY) && 
                        !(player.getX() == spawnX && player.getY() == spawnY)) {
                        zombies.add(new Zombie(spawnX, spawnY));
                        System.out.println("A zombie rises from the graveyard!");
                        break;
                    }
                }
            }
        }
    }

    private void interact() {
        int playerX = player.getX();
        int playerY = player.getY();
        
        for (Chest chest : chests) {
            int deltaX = Math.abs(playerX - chest.getX());
            int deltaY = Math.abs(playerY - chest.getY());
            
            if (deltaX <= 1 && deltaY <= 1) {
                if (chest.isEmpty()) {
                    System.out.println("This chest is empty.");
                    return;
                }
                
                chest.open();
                
                while (!chest.isEmpty()) {
                    System.out.println("\nYou open the chest and find:");
                    List<Item> items = chest.getItems();
                    for (int i = 0; i < items.size(); i++) {
                        System.out.println((i + 1) + ". " + items.get(i).getName() + " - " + items.get(i).getDescription());
                    }
                    
                    System.out.println("\nOptions:");
                    System.out.println("- Enter item numbers (e.g., '1 3' for items 1 and 3)");
                    System.out.println("- Enter 'all' to take everything");
                    System.out.println("- Enter '0' to close chest");
                    System.out.print("Choice: ");
                    
                    try {
                        String choiceInput = scanner.nextLine().trim().toLowerCase();
                        
                        if (choiceInput.equals("0")) {
                            System.out.println("You close the chest.");
                            return;
                        } else if (choiceInput.equals("all")) {
                            boolean tookAll = true;
                            List<Item> allItems = new ArrayList<>(chest.getItems());
                            for (Item item : allItems) {
                                chest.takeItem(0);
                                if (player.addItemToInventory(item)) {
                                    System.out.println("You took the " + item.getName() + "!");
                                } else {
                                    System.out.println("Your inventory is full! Cannot take " + item.getName());
                                    chest.addItem(item);
                                    tookAll = false;
                                    break;
                                }
                            }
                            if (tookAll) {
                                System.out.println("You took everything from the chest!");
                                return;
                            }
                        } else {
                            String[] choices = choiceInput.split("\\s+");
                            boolean validInput = true;
                            List<Integer> validChoices = new ArrayList<>();
                            
                            for (String choice : choices) {
                                try {
                                    int itemNum = Integer.parseInt(choice);
                                    if (itemNum >= 1 && itemNum <= items.size()) {
                                        validChoices.add(itemNum);
                                    } else {
                                        System.out.println("Invalid item number: " + itemNum);
                                        validInput = false;
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid input: " + choice);
                                    validInput = false;
                                }
                            }
                            
                            if (validInput && !validChoices.isEmpty()) {
                                validChoices.sort((a, b) -> b - a);
                                
                                for (int itemNum : validChoices) {
                                    if (itemNum <= chest.getItems().size()) {
                                        Item selectedItem = chest.takeItem(itemNum - 1);
                                        if (selectedItem != null) {
                                            if (player.addItemToInventory(selectedItem)) {
                                                System.out.println("You took the " + selectedItem.getName() + "!");
                                            } else {
                                                System.out.println("Your inventory is full! Cannot take " + selectedItem.getName());
                                                chest.addItem(selectedItem);
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid input.");
                    }
                }
                
                if (chest.isEmpty()) {
                    System.out.println("The chest is now empty and disappears.");
                    chests.remove(chest);
                }
                return;
            }
        }
        
        System.out.println("Nothing to interact with here.");
    }

    private void showInventory() {
        Inventory inventory = player.getInventory();
        System.out.println("\n=== INVENTORY ===");
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            System.out.println("Items (" + inventory.getSize() + "/" + inventory.getMaxSize() + "):");
            List<Item> items = inventory.getItems();
            for (int i = 0; i < items.size(); i++) {
                System.out.println((i + 1) + ". " + items.get(i).getName() + " - " + items.get(i).getDescription());
            }
            
            System.out.print("Use item (1-" + items.size() + "), drop item (d1, d2, etc), or press 0 to close: ");
            try {
                String input = scanner.nextLine().toLowerCase().trim();
                
                if (input.equals("0")) {
                    System.out.println("Inventory closed.");
                    return;
                } else if (input.startsWith("d")) {
                    String numberPart = input.substring(1);
                    try {
                        int dropChoice = Integer.parseInt(numberPart);
                        if (dropChoice >= 1 && dropChoice <= items.size()) {
                            Item droppedItem = inventory.removeItem(dropChoice - 1);
                            if (droppedItem != null) {
                                System.out.println("You dropped " + droppedItem.getName());
                            }
                        } else {
                            System.out.println("Invalid item number.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid drop command. Use d1, d2, etc.");
                    }
                } else {
                    try {
                        int choice = Integer.parseInt(input);
                        if (choice >= 1 && choice <= items.size()) {
                            Item selectedItem = items.get(choice - 1);
                            if (selectedItem != null) {
                                selectedItem.use(player);
                                if (!(selectedItem instanceof Weapon)) {
                                    inventory.removeItem(choice - 1);
                                }
                            }
                        } else {
                            System.out.println("Invalid choice.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Enter a number.");
                    }
                }
            } catch (Exception e) {
                System.out.println("Invalid input.");
            }
        }
        System.out.println("=================\n");
    }

    private void updateDayNight() {
        turnCount++;
        boolean wasNight = isNight;
        isNight = (turnCount / 20) % 2 == 1;
        
        if (isNight && !wasNight) {
            System.out.println("Night falls... Zombie spawn rate increased!");
        } else if (!isNight && wasNight) {
            System.out.println("Dawn breaks... Zombie spawn rate decreased.");
        }
    }

    public void run() {
        while (gameRunning) {
            render();
            handleInput();
        }
        scanner.close();
    }

    public static void main(String[] args) {
        RoguelikeGame game = new RoguelikeGame();
        game.run();
    }
}