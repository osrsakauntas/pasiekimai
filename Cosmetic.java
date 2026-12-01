package lt.kodari.pasiekimai;

public enum Cosmetic {
    GRAY("gray", "Pilkas vardas", "IRON_INGOT", 15, "Pilka vardo spalva", Category.COLOR, "&7"),
    DARK_GREEN("dark-green", "Tamsiai žalias vardas", "FERN", 25, "Tamsiai žalia vardo spalva", Category.COLOR, "&2"),
    GREEN("green", "Žalias vardas", "EMERALD", 35, "Žalia vardo spalva", Category.COLOR, "&a"),
    DARK_AQUA("dark-aqua", "Tamsiai žydras vardas", "PRISMARINE_CRYSTALS", 45, "Tamsiai žydra vardo spalva", Category.COLOR, "&3"),
    BLUE("blue", "Mėlynas vardas", "LAPIS_LAZULI", 60, "Mėlyna vardo spalva", Category.COLOR, "&9"),
    AQUA("aqua", "Žydras vardas", "DIAMOND", 75, "Žydra vardo spalva", Category.COLOR, "&b"),
    YELLOW("yellow", "Geltonas vardas", "GLOWSTONE_DUST", 90, "Ryški geltona vardo spalva", Category.COLOR, "&e"),
    RED("red", "Raudonas vardas", "RED_DYE", 105, "Ryški raudona vardo spalva", Category.COLOR, "&c"),
    PINK("pink", "Rožinis vardas", "PINK_DYE", 120, "Rožinė vardo spalva", Category.COLOR, "&d"),
    PURPLE("purple", "Violetinis vardas", "PURPLE_DYE", 140, "Violetinė vardo spalva", Category.COLOR, "&5"),
    DARK_RED("dark-red", "Tamsiai raudonas vardas", "REDSTONE", 160, "Tamsiai raudona vardo spalva", Category.COLOR, "&4"),
    GOLD("gold", "Auksinis vardas", "GOLD_INGOT", 180, "Auksinė vardo spalva", Category.COLOR, "&6");

    public enum Category {
        COLOR
    }

    private final String id;
    private final String displayName;
    private final String icon;
    private final int price;
    private final String description;
    private final Category category;
    private final String chatValue;

    Cosmetic(String id, String displayName, String icon, int price, String description,
             Category category, String chatValue) {
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.price = price;
        this.description = description;
        this.category = category;
        this.chatValue = chatValue;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public int getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public String getChatValue() {
        return chatValue;
    }
}