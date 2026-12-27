package com.ejemplo.freezeplugin;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FreezePlugin extends JavaPlugin implements Listener {

    private final Set<UUID> congelados = new HashSet<>();
    private final Set<UUID> yaRespondio = new HashSet<>();
    private final Map<UUID, String> objetivoSancionStaff = new HashMap<>();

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
                    "&eAcción: &fSanción reducida por admitir"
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
                    "&eAcción: &fRevisión / Sanción completa"
            );
        }
        inv.setItem(15, crearItem(Material.RED_WOOL, nombreRoja, loreRoja));

        jugador.openInventory(inv);
    }

    public void abrirMenuSancionesAdmitio(Player staff, String nombreObjetivo) {
        objetivoSancionStaff.put(staff.getUniqueId(), nombreObjetivo);
        String titulo = color("&8&lSanción (Admitió): &a" + nombreObjetivo);
        Inventory inv = Bukkit.createInventory(null, 27, titulo);

        ItemStack relleno = crearItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, relleno);
        }

        inv.setItem(11, crearItem(Material.FEATHER, "&b&lFly &7(Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &e5 días", "", "&aClic para sancionar")));
        inv.setItem(13, crearItem(Material.DIAMOND_ORE, "&3&lX-Ray &7(Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &e15 días", "", "&aClic para sancionar")));
        inv.setItem(15, crearItem(Material.IRON_SWORD, "&c&lHacks Evidentes &7(Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &e25 días", "", "&aClic para sancionar")));

        staff.openInventory(inv);
    }

    public void abrirMenuSancionesNoAdmitio(Player staff, String nombreObjetivo) {
        objetivoSancionStaff.put(staff.getUniqueId(), nombreObjetivo);
        String titulo = color("&8&lSanción (No Admitió): &c" + nombreObjetivo);
        Inventory inv = Bukkit.createInventory(null, 27, titulo);

        ItemStack relleno = crearItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, relleno);
        }

        inv.setItem(11, crearItem(Material.FEATHER, "&b&lFly &7(No Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &c15 días", "", "&cClic para sancionar")));
        inv.setItem(13, crearItem(Material.DIAMOND_ORE, "&3&lX-Ray &7(No Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &c30 días", "", "&cClic para sancionar")));
        inv.setItem(15, crearItem(Material.IRON_SWORD, "&4&lHacks Evidentes &7(No Admitido)",
                Arrays.asList("&7Jugador: &f" + nombreObjetivo, "&7Duración: &c60 días", "", "&cClic para sancionar")));

        staff.openInventory(inv);
    }

       private void avisarStaffAdmitio(String nombreJugador) {
        TextComponent texto = new TextComponent(color("&8[&bSS&8] &e" + nombreJugador + " &aha admitido el uso de hacks. "));
        TextComponent boton = new TextComponent(color("&a&l[ELEGIR SANCIÓN]"));
        boton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/freezesancion " + nombreJugador + " admitio"));
        boton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(color("&aClic para abrir sanciones reducidas para &f" + nombreJugador)).create()));
        texto.addExtra(boton);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("freezeplugin.use")) {
                staff.spigot().sendMessage(texto);
            }
        }
        getLogger().info("[SS] " + nombreJugador + " ha admitido el uso de hacks.");
    }

    private void avisarStaffNoAdmitio(String nombreJugador) {
        TextComponent texto = new TextComponent(color("&8[&bSS&8] &e" + nombreJugador + " &cno admite el uso de hacks. "));
        TextComponent boton = new TextComponent(color("&c&l[ELEGIR SANCIÓN]"));
        boton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/freezesancion " + nombreJugador + " noadmitio"));
        boton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(color("&cClic para abrir sanciones completas para &f" + nombreJugador)).create()));
        texto.addExtra(boton);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("freezeplugin.use")) {
                staff.spigot().sendMessage(texto);
            }
        }
        getLogger().info("[SS] " + nombreJugador + " no admite el uso de hacks.");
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
        if (command.getName().equalsIgnoreCase("freezesancion")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Este comando solo puede usarlo un jugador.");
                return true;
            }
            Player staff = (Player) sender;
            if (!staff.hasPermission("freezeplugin.use")) {
                staff.sendMessage(ChatColor.RED + "No tienes permiso para usar esto.");
                return true;
            }
            if (args.length < 2) {
                staff.sendMessage(ChatColor.RED + "Uso correcto: /freezesancion <jugador> <admitio|noadmitio>");
                return true;
            }
            if (args[1].equalsIgnoreCase("admitio")) {
                abrirMenuSancionesAdmitio(staff, args[0]);
            } else {
                abrirMenuSancionesNoAdmitio(staff, args[0]);
            }
            return true;
        }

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
            yaRespondio.remove(uuid);
            objetivo.closeInventory();
            objetivo.resetTitle();
            objetivo.sendMessage(ChatColor.GREEN + "¡Has sido descongelado! Ya puedes moverte.");
            sender.sendMessage(ChatColor.GREEN + "Has descongelado a " + ChatColor.YELLOW + objetivo.getName() + ChatColor.GREEN + ".");
        } else {
            congelados.add(uuid);
            yaRespondio.remove(uuid);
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

    private void ejecutarSancion(Player staff, String objetivoNombre, String tiempo, String motivo) {
        String plantilla = getConfig().getString("sanciones.comando", "tempban %player% %tiempo% %motivo% -s");
        String comando = plantilla
                .replace("%player%", objetivoNombre)
                .replace("%tiempo%", tiempo)
                .replace("%motivo%", motivo);

        objetivoSancionStaff.remove(staff.getUniqueId());
        staff.closeInventory();

        Player objetivoOnline = Bukkit.getPlayerExact(objetivoNombre);
        if (objetivoOnline != null) {
            congelados.remove(objetivoOnline.getUniqueId());
            yaRespondio.remove(objetivoOnline.getUniqueId());
            objetivoOnline.resetTitle();
        }

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), comando);
        staff.sendMessage(color("&aHas sancionado a &e" + objetivoNombre + " &apor &f" + motivo + " &7(" + tiempo + ")&a."));
    }

    @EventHandler
    public void alClickInventario(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player p = (Player) event.getWhoClicked();
        String tituloActual = event.getView().getTitle();

        if (objetivoSancionStaff.containsKey(p.getUniqueId())) {
            String objetivoNombre = objetivoSancionStaff.get(p.getUniqueId());
            int slot = event.getRawSlot();

            if (tituloActual.equals(color("&8&lSanción (Admitió): &a" + objetivoNombre))) {
                event.setCancelled(true);
                if (slot == 11) ejecutarSancion(p, objetivoNombre, "5d", "Fly (Admitido)");
                else if (slot == 13) ejecutarSancion(p, objetivoNombre, "15d", "X-Ray (Admitido)");
                else if (slot == 15) ejecutarSancion(p, objetivoNombre, "25d", "Hacks Evidentes (Admitido)");
                return;
            }

            if (tituloActual.equals(color("&8&lSanción (No Admitió): &c" + objetivoNombre))) {
                event.setCancelled(true);
                if (slot == 11) ejecutarSancion(p, objetivoNombre, "15d", "Fly");
                else if (slot == 13) ejecutarSancion(p, objetivoNombre, "30d", "X-Ray");
                else if (slot == 15) ejecutarSancion(p, objetivoNombre, "60d", "Hacks Evidentes");
                return;
            }
        }

        if (!congelados.contains(p.getUniqueId())) return;
        event.setCancelled(true);

        String tituloMenu = color(getConfig().getString("menu.titulo", "&8&l¿Admites el uso de hacks?"));
        if (!tituloActual.equals(tituloMenu)) return;

        int slot = event.getRawSlot();

        if (slot == 11) {
            yaRespondio.add(p.getUniqueId());
            p.closeInventory();
            p.sendMessage(color("&aHas admitido el uso de hacks. Espera a que el Staff decida tu sanción."));
            avisarStaffAdmitio(p.getName());
        } else if (slot == 15) {
            yaRespondio.add(p.getUniqueId());
            p.closeInventory();
            p.sendMessage(color("&cHas seleccionado que NO usas hacks. Sigue las instrucciones del Staff para la revisión."));
            avisarStaffNoAdmitio(p.getName());
        }
    }

    @EventHandler
    public void alCerrarInventario(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player p = (Player) event.getPlayer();

        objetivoSancionStaff.remove(p.getUniqueId());

        if (!congelados.contains(p.getUniqueId())) return;
        if (yaRespondio.contains(p.getUniqueId())) return;

        String tituloMenu = color(getConfig().getString("menu.titulo", "&8&l¿Admites el uso de hacks?"));
        if (event.getView().getTitle().equals(tituloMenu)) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (congelados.contains(p.getUniqueId()) && !yaRespondio.contains(p.getUniqueId()) && p.isOnline()) {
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
        yaRespondio.remove(p.getUniqueId());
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
