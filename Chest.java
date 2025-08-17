import java.util.List;
import java.util.ArrayList;

public class Chest extends Entity {
    private List<Item> items;
    private boolean opened;

    public Chest(int x, int y) {
        super(x, y, 'C');
        this.items = new ArrayList<>();
        this.opened = false;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public boolean isOpened() {
        return opened;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    public Item takeItem(int index) {
        if (index >= 0 && index < items.size()) {
            return items.remove(index);
        }
        return null;
    }

    public void open() {
        opened = true;
    }

    @Override
    public char getSymbol() {
        return opened ? 'c' : 'C';
    }
}