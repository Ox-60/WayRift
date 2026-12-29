package fr.wayrift.economy;

public enum CapitalMineral {
    COAL(10),
    REDSTONE(10),
    LAPIS_LAZULI(10),
    RAW_COPPER(19),
    RAW_IRON(76),
    RAW_GOLD(95),
    DIAMOND(95),
    EMERALD(380),
    ANCIENT_DEBRIS(1140);

    private final int unitPrice;

    CapitalMineral(int unitPrice) { this.unitPrice = unitPrice; }

    public int unitPrice() { return unitPrice; }

    public long total(int quantity) {
        if (quantity < 1 || quantity > 64) throw new IllegalArgumentException("La vente doit porter sur une pile de 1 à 64 unités.");
        return (long) quantity * unitPrice;
    }
}
