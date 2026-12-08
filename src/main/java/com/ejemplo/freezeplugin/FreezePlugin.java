package com.ejemplo.freezeplugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FreezePlugin extends JavaPlugin implements Listener {

    private final Set<UUID> congelados = new HashSet<>();

    private String color(String texto) {
        return ChatColor.translateAlternateColorCodes('&', texto);
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            String titulo = color(getConfig().getString("titulo", "&c&l¡ESTÁS CONGELADO!"));
            String subtitulo = color(getConfig().getString("subtitulo", "&eNo te desconectes y espera al Staff"));
            String linea1 = color(getConfig().getString("linea1", "&c&l ¡HAS SIDO CONGELADO POR UN STAFF!"));
            String linea2 = color(getConfig().getString("linea2", "&e Sigue las instrucciones del Staff en el chat."));
            String linea3 = color(getConfig().getString("linea3", "&4 Si te desconectas serás sancionado."));

            for (UUID uuid : congelados) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline()) {
                    p.sendTitle(titulo, subtitulo, 0, 70, 10);
                    p.sendMessage(" ");
                    p.sendMessage(ChatColor.DARK_RED + "========================================");
                    p.sendMessage(linea1);
                    p.sendMessage(linea2);
                    p.sendMessage(linea3);
                    p.sendMessage(ChatColor.DARK_RED + "========================================");
                    p.sendMessage(" ");
                }
            }
        }, 20L, 60L);

        getLogger().info("FreezePlugin activado.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("freeze")) return false;

        if (!sender.hasPermission("freezeplugin.use")) {
            sender.sendMessage(ChatColor.RED + "No tienes permiso para usar este comando.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Uso correcto: /" + label + " <jugador>");
            return true;
        }

        String nombreObjetivo = Arrays.asList(args).get(0);
        Player objetivo = Bukkit.getPlayer(nombreObjetivo);

        if (objetivo == null) {
            sender.sendMessage(ChatColor.RED + "Ese jugador no está conectado.");
            return true;
        }

        UUID uuid = objetivo.getUniqueId();
        if (congelados.contains(uuid)) {
            congelados.remove(uuid);
            objetivo.resetTitle();
            objetivo.sendMessage(ChatColor.GREEN + "¡Has sido descongelado! Ya puedes moverte.");
            sender.sendMessage(ChatColor.GREEN + "Has descongelado a " + ChatColor.YELLOW + objetivo.getName() + ChatColor.GREEN + ".");
        } else {
            congelados.add(uuid);
            sender.sendMessage(ChatColor.AQUA + "Has congelado a " + ChatColor.YELLOW + objetivo.getName() + ChatColor.AQUA + ".");
        }

        return true;
    }

    @EventHandler
    public void alMoverse(PlayerMoveEvent event) {
        if (!congelados.contains(event.getPlayer().getUniqueId())) return;
        if (event.getTo() == null) return;

        if (event.getFrom().getX() != event.getTo().getX()
                || event.getFrom().getY() != event.getTo().getY()
                || event.getFrom().getZ() != event.getTo().getZ()) {
            event.setTo(event.getFrom());
        }
    }

    @EventHandler
    public void alRomper(BlockBreakEvent event) {
        if (congelados.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alPoner(BlockPlaceEvent event) {
        if (congelados.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alSoltarItem(PlayerDropItemEvent event) {
        if (congelados.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alClickInventario(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player p && congelados.contains(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alRecibirDano(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player p && congelados.contains(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alHacerDano(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player p && congelados.contains(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void alUsarComando(PlayerCommandPreprocessEvent event) {
        if (congelados.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.RED + "No puedes usar comandos mientras estás congelado.");
        }
    }

    @EventHandler
    public void alDesconectarse(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        if (congelados.remove(p.getUniqueId())) {
            String alerta = ChatColor.DARK_RED + "" + ChatColor.BOLD + "[ALERTA] "
                    + ChatColor.RED + "El jugador " + ChatColor.YELLOW + p.getName()
                    + ChatColor.RED + " se ha desconectado estando CONGELADO.";
            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (staff.hasPermission("freezeplugin.use")) {
                    staff.sendMessage(alerta);
                }
            }
            getLogger().warning(p.getName() + " se desconectó estando congelado.");
        }
    }
}
