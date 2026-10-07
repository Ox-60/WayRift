package fr.wayrift.paper;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GroupCommandSyntaxTest {
    @Test void frenchAliasesNormalizeWithoutChangingNames() {
        assertArrayEquals(new String[]{"create", "Étoile du Matin"},
                GroupCommandSyntax.normalize(new String[]{"créer", "Étoile du Matin"}));
        assertArrayEquals(new String[]{"title", "create", "officier", "Officier supérieur"},
                GroupCommandSyntax.normalize(new String[]{"rôle", "créer", "officier", "Officier supérieur"}));
    }
    @Test void assignmentsAndPermissionStatesHaveFrenchAliases() {
        assertArrayEquals(new String[]{"title", "give", "Alice", "officier"},
                GroupCommandSyntax.normalize(new String[]{"role", "attribuer", "Alice", "officier"}));
        assertArrayEquals(new String[]{"permission", "officier", "inviter", "off"},
                GroupCommandSyntax.normalize(new String[]{"permission", "officier", "inviter", "désactiver"}));
    }
    @Test void originalArgumentsAndLegacyCommandsArePreserved() {
        String[] original = {"title", "give", "Alice", "officier"};
        assertArrayEquals(original, GroupCommandSyntax.normalize(original));
        assertNotSame(original, GroupCommandSyntax.normalize(original));
        assertArrayEquals(new String[0], GroupCommandSyntax.normalize(new String[0]));
    }
}
