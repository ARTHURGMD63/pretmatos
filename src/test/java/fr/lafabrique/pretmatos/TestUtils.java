package fr.lafabrique.pretmatos;

import java.lang.reflect.Field;

public final class TestUtils {

    private TestUtils() {
    }

    public static <T> T avecId(T entite, Long id) {
        try {
            Field champ = entite.getClass().getDeclaredField("id");
            champ.setAccessible(true);
            champ.set(entite, id);
            return entite;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
