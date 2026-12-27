package com.ejemplo.freezeplugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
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
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class FreezePlugin extends JavaPlugin implements Listener {

    private final Set<UUID> congelados = new HashSet<>();

    private String color(String texto) {
        return ChatColor.translateAlternateColorCodes('&', texto);
    }

    private List<String> colorLista(List<String> lista) {
        List<String> coloreada = new ArrayList<>();
        for (String linea : lista) {
            coloreada.add(color(linea));
        }
        return coloreada;
    }

    private ItemStack crearItem(Material material, String nombre, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(nombre));
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(colorLista(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public void abrirMenuFreeze(Player jugador) {
        String tituloMenu = color(getConfig().getString("menu.titulo", "&8&l¿Admites el uso de hacks?"));
        Inventory inv = Bukkit.createInventory(null, 27, tituloMenu);

        ItemStack relleno = crearItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, relleno);
        }

        String nombreVerde = getConfig().getString("menu.admitir.nombre", "&a&l✔ ADMITIR HACKS");
        List<String> loreVerde = getConfig().getStringList("menu.admitir.lore");
        if (loreVerde.isEmpty()) {
            loreVerde = Arrays.asList(
                    "&7Haz clic aquí si aceptas tener",
                    "&7modificaciones ilegales.",
                    "",
                    "&eAcción: &fSanción reducida"
            );
        }
        inv.setItem(11, crearItem(Material.LIME_WOOL, nombreVerde, loreVerde));

        String nombreRoja = getConfig().getString("menu.no_admitir.nombre", "&c&l✖ NO ADMITIR HACKS");
        List<String> loreRoja = getConfig().getStringList("menu.no_admitir.lore");
        if (loreRoja.isEmpty()) {
            loreRoja = Arrays.asList(
                    "&7Haz clic aquí si niegas el uso",
                    "&7de hacks y pasarás a revisión (SS).",
                    "",
                    "&eAcción: &fSanción estándar / Revisión"
            );
        }
        inv.setItem(15, crearItem(Material.RED_WOOL, nombreRoja, loreRoja));

        jugador.openInventory(inv);
    }

    private void avisarStaff(String mensaje) {
        String formateado = color(mensaje);
        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("freezeplugin.use")) {
                staff.sendMessage(formateado);
            }
        }
        getLogger().info(ChatColor.stripColor(formateado));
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

        Player objetivo = Bukkit.getPlayer(args[0]);

        if (objetivo == null) {
            sender.sendMessage(ChatColor.RED + "Ese jugador no está conectado.");
            return true;
        }

        UUID uuid = objetivo.getUniqueId();
        if (congelados.contains(uuid)) {
            congelados.remove(uuid);
            objetivo.closeInventory();
            objetivo.resetTitle();
            objetivo.sendMessage(ChatColor.GREEN + "¡Has sido descongelado! Ya puedes moverte.");
            sender.sendMessage(ChatColor.GREEN + "Has descongelado a " + ChatColor.YELLOW + objetivo.getName() + ChatColor.GREEN + ".");
        } else {
            congelados.add(uuid);
            abrirMenuFreeze(objetivo);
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
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player p = (Player) event.getWhoClicked();
        if (!congelados.contains(p.getUniqueId())) return;

        event.setCancelled(true);

        String tituloMenu = color(getConfig().getString("menu.titulo", "&8&l¿Admites el uso de hacks?"));
        if (!event.getView().getTitle().equals(tituloMenu)) return;

        int slot = event.getRawSlot();

        if (slot == 11) {
            congelados.remove(p.getUniqueId());
            p.closeInventory();
            p.resetTitle();
            avisarStaff("&8[&bSS&8] &e" + p.getName() + " &aha admitido el uso de hacks.");

            String cmdAdmitir = getConfig().getString("menu.admitir.comando", "tempban %player% 7d Admitir hacks -s");
            if (!cmdAdmitir.isEmpty()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmdAdmitir.replace("%player%", p.getName()));
            }
        } else if (slot == 15) {
            congelados.remove(p.getUniqueId());
            p.closeInventory();
            p.resetTitle();
            avisarStaff("&8[&bSS&8] &e" + p.getName() + " &cno admite el uso de hacks.");

            String cmdNoAdmitir = getConfig().getString("menu.no_admitir.comando", "ban %player% No admitir hacks -s");
            if (!cmdNoAdmitir.isEmpty()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmdNoAdmitir.replace("%player%", p.getName()));
            }
        }
    }

    @EventHandler
    public void alCerrarInventario(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player p = (Player) event.getPlayer();
        if (!congelados.contains(p.getUniqueId())) return;

        String tituloMenu = color(getConfig().getString("menu.titulo", "&8&l¿Admites el uso de hacks?"));
        if (event.getView().getTitle().equals(tituloMenu)) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (congelados.contains(p.getUniqueId()) && p.isOnline()) {
                    abrirMenuFreeze(p);
                }
            }, 1L);
        }
    }

    @EventHandler
    public void alRecibirDano(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player p = (Player) event.getEntity();
            if (congelados.contains(p.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void alHacerDano(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player p = (Player) event.getDamager();
            if (congelados.contains(p.getUniqueId())) {
                event.setCancelled(true);
            }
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
