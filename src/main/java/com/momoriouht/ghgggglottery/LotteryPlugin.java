package com.momoriouht.ghgggglottery;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class LotteryPlugin extends JavaPlugin implements CommandExecutor {

    private boolean rolling = false;
    private boolean randomRollingStatus = false;

    @Override
    public void onEnable() {
        this.getCommand("random").setExecutor(this);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (randomRollingStatus) {
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2.0f);
                    }
                }
            }
        }.runTaskTimer(this, 0L, 1L);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!rolling) {
            startLottery();
            return true;
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&8❘ &a&lKongSalark &8❘ &cPlease wait until Huay ook!"));
            return true;
        }
    }

    private void startLottery() {
        rolling = true;
        Random r = new Random();
        int[] d = new int[6];
        for (int i = 0; i < 6; i++) d[i] = r.nextInt(10);

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                switch (step) {
                    case 0 -> broadcastTitle("&a③", "");
                    case 20 -> broadcastTitle("&e②", "");
                    case 40 -> broadcastTitle("&c①", "");
                    case 60 -> {
                        broadcastSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);
                        randomRollingStatus = true;
                        broadcastLotteryTitle(d, 0); // โชว์แต่ตัวหลอก
                    }
                    case 120 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 1); // โชว์เลขที่ 1
                    }
                    case 180 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 2); // โชว์เลขที่ 2
                    }
                    case 240 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 3);
                    }
                    case 300 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 4);
                    }
                    case 360 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 5);
                    }
                    case 420 -> {
                        broadcastSound(Sound.ENTITY_BLAZE_HURT, 0.5f, 1.0f);
                        broadcastSound(Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.5f, 1.0f);
                        broadcastLotteryTitle(d, 6);
                        sendFinalMessage(d);
                        rolling = false;
                        randomRollingStatus = false;
                        this.cancel();
                    }
                }

                if (step == 0 || step == 20 || step == 40) {
                    broadcastSound(Sound.BLOCK_NOTE_BLOCK_HAT, 0.5f, 1.0f);
                }

                step += 20;
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    private void broadcastTitle(String title, String sub) {
        String t = ChatColor.translateAlternateColorCodes('&', title);
        String s = ChatColor.translateAlternateColorCodes('&', sub);
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(t, s, 10, 60, 10);
        }
    }

    private void broadcastLotteryTitle(int[] d, int revealCount) {
        StringBuilder sb = new StringBuilder("&e∘₊✧ ");
        for (int i = 0; i < 6; i++) {
            if (i < revealCount) sb.append("&b").append(d[i]).append(" ");
            else sb.append("&b§kx&f ");
        }
        sb.append("&e✧₊∘");
        broadcastTitle(sb.toString(), "&a──── ୨୧ ────");
    }

    private void broadcastSound(Sound sound, float vol, float pitch) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), sound, vol, pitch);
        }
    }

    private void sendFinalMessage(int[] d) {
        String result = "" + d[0] + d[1] + d[2] + d[3] + d[4] + d[5];
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String[] msg = {
                "&7&m---*------------------*---",
                "",
                "&eToday's lottery number is",
                "",
                "&e⇨ &b" + result + " &e⇦",
                "",
                "&aAt " + now,
                "",
                "&7&m---*------------------*---"
        };

        for (String s : msg) {
            Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', s));
        }
    }
}