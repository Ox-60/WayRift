package fr.wayrift.groups.domain;

public enum GroupPermission {
    INVITE("inviter"), KICK("exclure"), ASSIGN_TITLE("attribuer-titre"),
    MANAGE_PERMISSIONS("gerer-permissions-acquises"), RESPONSIBILITY("responsabilite"),
    BUILD("poser-blocs"), BREAK("casser-blocs"), FIRE("poser-feu"), EXPLOSIVES("explosifs"),
    DOORS("portes"), TRAPDOORS("trappes"), BUTTONS("boutons"), LEVERS("leviers"),
    PRESSURE_PLATES("plaques"), REDSTONE("redstone"), FURNACES("fourneaux"),
    CRAFTING("etablis"), NPC("pnj"), ANIMALS("animaux"), MOUNTS("montures"), HARVEST("recoltes"),
    SPEND("payer-faction"), MANAGE_TAX("gerer-impots"), VIEW_TAX("voir-impots"),
    CLAIM("claim"), UNCLAIM("unclaim"), SUBZONE("sous-zone"), TEMPORARY_ACCESS("acces-temporaire"),
    BANK_ACCESS("ouvrir-coffre-faction"), BANK_BREAK("casser-coffre-faction");

    private final String key;

    GroupPermission(String key) { this.key = key; }
    public String key() { return key; }

    public static GroupPermission parse(String key) {
        for (GroupPermission permission : values()) {
            if (permission.key.equalsIgnoreCase(key)) return permission;
        }
        throw new GroupException("permission-unknown", "Permission inconnue : " + key);
    }
}
