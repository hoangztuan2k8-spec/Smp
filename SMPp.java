package vn.smpp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class SMPp extends JavaPlugin implements Listener {
    private final Map<UUID, Long> balances = new HashMap<>();
    private final Map<UUID, String> dailyClaims = new HashMap<>();
    private final Map<UUID, Integer> fishCaught = new HashMap<>();
    private boolean fishingEvent = false;
    private NamespacedKey fishKey;

    private static final String MAIN = "§8SMP_p » Menu";
    private static final String SHOP = "§8SMP_p » Shop";
    private static final String FISH = "§8SMP_p » Fishing";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        fishKey = new NamespacedKey(this, "event_fish");
        loadData();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("SMP_p v0.1.0 enabled.");
        getLogger().warning("Offline-mode servers need a trusted authentication plugin such as AuthMe; SMP_p does not replace account authentication.");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    private void loadData() {
        var section = getConfig().getConfigurationSection("balances");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try { balances.put(UUID.fromString(key), section.getLong(key)); }
                catch (IllegalArgumentException ignored) {}
            }
        }
        section = getConfig().getConfigurationSection("daily");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try { dailyClaims.put(UUID.fromString(key), section.getString(key, "")); }
                catch (IllegalArgumentException ignored) {}
            }
        }
        section = getConfig().getConfigurationSection("fish-caught");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try { fishCaught.put(UUID.fromString(key), section.getInt(key)); }
                catch (IllegalArgumentException ignored) {}
            }
        }
        fishingEvent = getConfig().getBoolean("fishing-event.active", false);
    }

    private void saveData() {
        getConfig().set("balances", null);
        balances.forEach((id, amount) -> getConfig().set("balances." + id, amount));
        getConfig().set("daily", null);
        dailyClaims.forEach((id, date) -> getConfig().set("daily." + id, date));
        getConfig().set("fish-caught", null);
        fishCaught.forEach((id, amount) -> getConfig().set("fish-caught." + id, amount));
        getConfig().set("fishing-event.active", fishingEvent);
        saveConfig();
    }

    private long balance(UUID id) { return balances.getOrDefault(id, 0L); }
    private void addMoney(UUID id, long amount) { balances.put(id, Math.max(0, balance(id) + amount)); }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(name, NamedTextColor.GOLD));
        if (lore.length > 0) {
            List<Component> lines = new ArrayList<>();
            for (String line : lore) lines.add(Component.text(line, NamedTextColor.GRAY));
            meta.lore(lines);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private void openMain(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(MAIN));
        inv.setItem(10, item(Material.EMERALD, "§aShop", "Mua vật phẩm"));
        inv.setItem(12, item(Material.GOLD_INGOT, "§6Sell", "Bán cá sự kiện trong túi đồ"));
        inv.setItem(14, item(Material.FISHING_ROD, "§bFishing Event", fishingEvent ? "§aĐang diễn ra" : "§cĐang đóng"));
        inv.setItem(16, item(Material.CLOCK, "§eDaily Reward", "Nhận quà mỗi ngày"));
        inv.setItem(22, item(Material.PLAYER_HEAD, "§fProfile", "Số dư: " + balance(player.getUniqueId()) + "$",
                "Cá sự kiện: " + fishCaught.getOrDefault(player.getUniqueId(), 0)));
        player.openInventory(inv);
    }

    private void openShop(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(SHOP));
        inv.setItem(11, item(Material.BREAD, "§fBread", "Giá: 10$", "Nhấn để mua 1"));
        inv.setItem(13, item(Material.COOKED_BEEF, "§fCooked Beef", "Giá: 20$", "Nhấn để mua 1"));
        inv.setItem(15, item(Material.FISHING_ROD, "§bFishing Rod", "Giá: 100$", "Nhấn để mua 1"));
        inv.setItem(22, item(Material.ARROW, "§cQuay lại"));
        player.openInventory(inv);
    }

    private void openFishing(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(FISH));
        inv.setItem(11, item(Material.COD, "§fCommon Fish", "Giá bán: 10$"));
        inv.setItem(12, item(Material.SALMON, "§aUncommon Fish", "Giá bán: 25$"));
        inv.setItem(13, item(Material.TROPICAL_FISH, "§9Rare Fish", "Giá bán: 60$"));
        inv.setItem(14, item(Material.PUFFERFISH, "§5Epic Fish", "Giá bán: 150$"));
        inv.setItem(15, item(Material.GOLDEN_CARROT, "§6Legendary Fish", "Giá bán: 500$"));
        inv.setItem(22, item(Material.ARROW, "§cQuay lại"));
        player.openInventory(inv);
    }

    private ItemStack createFish(String rarity, Material icon, long price) {
        ItemStack stack = new ItemStack(icon);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text(rarity + " Event Fish", NamedTextColor.GOLD));
        meta.lore(List.of(Component.text("SMP_p Fishing Event", NamedTextColor.GRAY),
                Component.text("Giá bán: " + price + "$", NamedTextColor.YELLOW)));
        meta.getPersistentDataContainer().set(fishKey, PersistentDataType.STRING, rarity + ":" + price);
        stack.setItemMeta(meta);
        return stack;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        if (cmd.equals("fishing") && args.length > 0 && args[0].equalsIgnoreCase("event")) {
            if (!sender.hasPermission("smpp.admin")) {
                sender.sendMessage("§cBạn không có quyền.");
                return true;
            }
            if (args.length < 2 || !(args[1].equalsIgnoreCase("start") || args[1].equalsIgnoreCase("stop"))) {
                sender.sendMessage("§e/fishing event <start|stop>");
                return true;
            }
            fishingEvent = args[1].equalsIgnoreCase("start");
            saveData();
            Bukkit.broadcastMessage(fishingEvent ? "§b§lSMP_p §fSự kiện câu cá đã bắt đầu!" : "§b§lSMP_p §fSự kiện câu cá đã kết thúc.");
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Lệnh này chỉ dành cho người chơi.");
            return true;
        }
        UUID id = player.getUniqueId();
        switch (cmd) {
            case "smp" -> openMain(player);
            case "shop" -> openShop(player);
            case "balance" -> player.sendMessage("§aSố dư SMP_p: §e" + balance(id) + "$");
            case "daily" -> claimDaily(player);
            case "sell" -> sellFish(player);
            case "fishing" -> {
                player.sendMessage(fishingEvent ? "§bSự kiện câu cá đang diễn ra! Hãy câu cá." : "§cHiện không có sự kiện câu cá.");
                openFishing(player);
            }
            case "pay" -> {
                if (args.length != 2) { player.sendMessage("§e/pay <người_chơi> <số_tiền>"); return true; }
                Player target = Bukkit.getPlayerExact(args[0]);
                long amount;
                try { amount = Long.parseLong(args[1]); }
                catch (NumberFormatException ex) { player.sendMessage("§cSố tiền không hợp lệ."); return true; }
                if (target == null || target.equals(player) || amount < 1) { player.sendMessage("§cNgười chơi hoặc số tiền không hợp lệ."); return true; }
                if (balance(id) < amount) { player.sendMessage("§cBạn không đủ tiền."); return true; }
                addMoney(id, -amount); addMoney(target.getUniqueId(), amount); saveData();
                player.sendMessage("§aĐã gửi " + amount + "$ cho " + target.getName() + ".");
                target.sendMessage("§aBạn nhận được " + amount + "$ từ " + player.getName() + ".");
            }
        }
        return true;
    }

    private void claimDaily(Player player) {
        String today = java.time.LocalDate.now(java.time.ZoneOffset.UTC).toString();
        UUID id = player.getUniqueId();
        if (today.equals(dailyClaims.get(id))) {
            player.sendMessage("§cBạn đã nhận Daily Reward hôm nay rồi.");
            return;
        }
        dailyClaims.put(id, today);
        addMoney(id, 100);
        saveData();
        player.sendMessage("§aBạn nhận được Daily Reward: §e100$");
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
    }

    private void sellFish(Player player) {
        long total = 0;
        int count = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || !stack.hasItemMeta()) continue;
            String data = stack.getItemMeta().getPersistentDataContainer().get(fishKey, PersistentDataType.STRING);
            if (data == null) continue;
            String[] parts = data.split(":");
            if (parts.length != 2) continue;
            long price;
            try { price = Long.parseLong(parts[1]); } catch (NumberFormatException ex) { continue; }
            total += price * stack.getAmount();
            count += stack.getAmount();
            stack.setAmount(0);
        }
        if (count == 0) player.sendMessage("§cBạn không có cá sự kiện để bán.");
        else {
            addMoney(player.getUniqueId(), total);
            player.sendMessage("§aĐã bán " + count + " cá, nhận §e" + total + "$");
            saveData();
        }
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        if (!fishingEvent || event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        if (!(event.getCaught() instanceof Item caught)) return;
        event.setCancelled(true);
        caught.remove();
        int roll = ThreadLocalRandom.current().nextInt(1000);
        String rarity; Material icon; long price;
        if (roll < 5) { rarity = "Legendary"; icon = Material.GOLDEN_CARROT; price = 500; }
        else if (roll < 35) { rarity = "Epic"; icon = Material.PUFFERFISH; price = 150; }
        else if (roll < 150) { rarity = "Rare"; icon = Material.TROPICAL_FISH; price = 60; }
        else if (roll < 400) { rarity = "Uncommon"; icon = Material.SALMON; price = 25; }
        else { rarity = "Common"; icon = Material.COD; price = 10; }
        Player player = event.getPlayer();
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(createFish(rarity, icon, price));
        overflow.values().forEach(stack -> player.getWorld().dropItemNaturally(player.getLocation(), stack));
        fishCaught.merge(player.getUniqueId(), 1, Integer::sum);
        player.sendMessage("§bSMP_p §7Bạn câu được cá §e" + rarity + "§7!");
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.4f);
        saveData();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (!title.equals(MAIN) && !title.equals(SHOP) && !title.equals(FISH)) return;
        event.setCancelled(true);
        if (event.getRawSlot() < 0 || event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        int slot = event.getRawSlot();
        if (title.equals(MAIN)) {
            switch (slot) {
                case 10 -> openShop(player);
                case 12 -> sellFish(player);
                case 14 -> openFishing(player);
                case 16 -> claimDaily(player);
                case 22 -> player.sendMessage("§aSố dư: §e" + balance(player.getUniqueId()) + "$");
            }
        } else if (title.equals(SHOP)) {
            Material material = null; long price = 0;
            if (slot == 11) { material = Material.BREAD; price = 10; }
            if (slot == 13) { material = Material.COOKED_BEEF; price = 20; }
            if (slot == 15) { material = Material.FISHING_ROD; price = 100; }
            if (slot == 22) { openMain(player); return; }
            if (material != null) {
                if (balance(player.getUniqueId()) < price) player.sendMessage("§cBạn không đủ tiền.");
                else {
                    addMoney(player.getUniqueId(), -price);
                    player.getInventory().addItem(new ItemStack(material));
                    player.sendMessage("§aĐã mua " + material.name() + " với giá " + price + "$.");
                    saveData();
                }
            }
        } else if (title.equals(FISH) && slot == 22) openMain(player);
    }
}
