package dungeonforge.items;

public class Hourglass implements Item {

    private final String name;
    private final double weight;
    private final int value;
    private int charges;

    public Hourglass(String name, double weight, int value, int charges) {
        this.name = name;
        this.weight = weight;
        this.value = value;
        this.charges = Math.max(0, charges);
    }

    public int getCharges() {
        return charges;
    }

    public boolean hasCharges() {
        return charges > 0;
    }

    public boolean spendCharge() {
        if (charges <= 0) {
            return false;
        }
        charges--;
        return true;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double getWeight() {
        return weight;
    }

    @Override
    public int getValue() {
        return value;
    }

    @Override
    public String describe() {
        return name + " [charges: " + charges + "] (" + String.format("%.1f", weight) + "kg, " + value + "g)";
    }
}