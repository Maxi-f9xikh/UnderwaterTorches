package de.maxi.underwatertorches.selftest;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;

/**
 * Das Testfenster nimmt nie Maus oder Fokus weg (Tests laufen nebenher, während Maxi am PC ist).
 * Bis 26.2 läuft das Fenster über GLFW: Fokus- und Maus-Meldungen werden abgeklemmt.
 * Ab 26.3 läuft es über SDL: das Fenster wird „nicht fokussierbar“ gestellt.
 * Alles per Reflection, damit derselbe Code gegen jede 26.x-Version kompiliert.
 */
final class Unsichtbar {
    private Unsichtbar() {
    }

    static void an(Minecraft mc) {
        long window = handle(mc.getWindow());
        if (window == 0) return;
        try {
            Class<?> glfw = Class.forName("org.lwjgl.glfw.GLFW");
            for (String name : new String[] {"glfwSetWindowFocusCallback", "glfwSetCursorPosCallback", "glfwSetMouseButtonCallback"}) {
                for (Method m : glfw.getMethods()) {
                    if (m.getName().equals(name) && m.getParameterCount() == 2
                            && m.getParameterTypes()[0] == long.class && !m.getParameterTypes()[1].isPrimitive()) {
                        m.invoke(null, window, null);
                        break;
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            sdlNichtFokussierbar(window);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // der versteckte Desktop schützt ohnehin
        }
        try {
            Minecraft.class.getMethod("setWindowActive", boolean.class).invoke(mc, false);
        } catch (ReflectiveOperationException ignored) {
            // gibt es ab 26.3 nicht mehr
        }
    }

    private static void sdlNichtFokussierbar(long window) {
        try {
            Class.forName("org.lwjgl.sdl.SDLVideo").getMethod("SDL_SetWindowFocusable", long.class, boolean.class)
                    .invoke(null, window, false);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // der versteckte Desktop schützt ohnehin
        }
    }

    private static long handle(Object window) {
        for (String name : new String[] {"handle", "getWindow"}) {
            try {
                return (Long) window.getClass().getMethod(name).invoke(window);
            } catch (ReflectiveOperationException | ClassCastException ignored) {
                // nächsten Namen probieren
            }
        }
        return 0;
    }
}
