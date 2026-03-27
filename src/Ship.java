
public class Ship {
    private final String name;
    private final int size;
    private int hits;

    public Ship(String name, int size) {
        this.name = name;
        this.size = size;
        this.hits = 0;
    }

    public String getName() { return name; }
    public int getSize()    { return size; }

    //impacto en un barco
    public void hit() { hits++; }

    //true si se ha hundido barco
    public boolean isSunk() { return hits >= size; }
}