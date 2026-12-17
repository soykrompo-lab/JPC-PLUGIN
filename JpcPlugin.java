package dev.jpc;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class JpcPlugin extends JavaPlugin {

    private BodyManager bodies;

    @Override
    public void onEnable() {
        bodies = new BodyManager(this);
        bodies.load();

        Bukkit.getPluginManager().registerEvents(new JpcListener(this, bodies), this);

        JpcCommand command = new JpcCommand(bodies);
        getCommand("jpc").setExecutor(command);
        getCommand("jpc").setTabCompleter(command);

        warnIfServerPausesWhenEmpty();

        // Recrea los cuerpos guardados cuando el servidor ya esta listo
        Bukkit.getScheduler().runTask(this, bodies::respawnAll);
        // Tick de los cuerpos falsos
        Bukkit.getScheduler().runTaskTimer(this, bodies::tick, 1L, 1L);
    }

    /**
     * Desde Minecraft 1.21.2 el servidor se "duerme" (pausa los ticks) cuando no hay jugadores
     * conectados. Con el servidor pausado el cuerpo falso no se actualiza. Se desactiva con
     * pause-when-empty-seconds=-1 en server.properties (hay que reiniciar el servidor).
     */
    private void warnIfServerPausesWhenEmpty() {
        java.io.File props = new java.io.File("server.properties");
        String value = "60"; // valor por defecto de Minecraft
        if (props.exists()) {
            try {
                for (String line : java.nio.file.Files.readAllLines(props.toPath())) {
                    if (line.startsWith("pause-when-empty-seconds=")) {
                        value = line.substring("pause-when-empty-seconds=".length()).trim();
                    }
                }
            } catch (java.io.IOException ignored) {
            }
        }
        if (!value.equals("-1")) {
            getLogger().warning("server.properties tiene pause-when-empty-seconds=" + value + ". "
                    + "Ponlo en -1 y reinicia, o el servidor se pausara cuando no haya jugadores reales.");
        }
    }

    @Override
    public void onDisable() {
        if (bodies != null) bodies.shutdown();
    }
}
