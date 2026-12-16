package dungeonforge.items;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

public class EnchantmentRegistry {

    private static final Map<String, UnaryOperator<Weapon>> ENCHANTMENTS;

    static {
        Map<String, UnaryOperator<Weapon>> map = new LinkedHashMap<>();
        map.put("flaming", FlamingWeapon::new);
        map.put("frost", FrostWeapon::new);
        map.put("vampiric", VampiricWeapon::new);
        map.put("keen", KeenWeapon::new);
        ENCHANTMENTS = Collections.unmodifiableMap(map);
    }

    public static boolean isKnown(String name) {
        if (name == null) {
            return false;
        }
        return ENCHANTMENTS.containsKey(name.trim().toLowerCase());
    }

    public static Set<String> known() {
        return ENCHANTMENTS.keySet();
    }

    public static Weapon apply(String name, Weapon weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("weapon must not be null");
        }
        if (name == null) {
            throw new IllegalArgumentException("Unknown enchantment: null");
        }
        UnaryOperator<Weapon> spell = ENCHANTMENTS.get(name.trim().toLowerCase());
        if (spell == null) {
            throw new IllegalArgumentException("Unknown enchantment: " + name);
        }
        return spell.apply(weapon);
    }
}