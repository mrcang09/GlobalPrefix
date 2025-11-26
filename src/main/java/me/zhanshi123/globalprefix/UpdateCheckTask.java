package me.zhanshi123.globalprefix;

import com.google.gson.Gson;
import org.bukkit.Bukkit;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class UpdateCheckTask implements Runnable {
    public static void schedule() {
        Bukkit.getAsyncScheduler().runNow(GlobalPrefix.getInstance(), task -> new UpdateCheckTask().run());
    }

    @Override
    public void run() {
        try {
            URL url = new URL("http://service.zhanshi123.me/update/index.php?name=GlobalPrefix");
            try (BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {
                String json = br.readLine();
                Update update = new Gson().fromJson(json, Update.class);
                if (!String.valueOf(update.getVersion()).equalsIgnoreCase(GlobalPrefix.getInstance().getDescription().getVersion())) {
                    sendMessage("§6§lGlobalPrefix §7>>> §a插件有新版本" + update.getVersion() + "了，更新内容为: §7" + update.getMessage() + " §a赶快去下载吧!");
                    return;
                }
                sendMessage("§6§lGlobalPrefix §7>>> §a插件你目前使用的是最新版本");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessage(String message) {
        Bukkit.getGlobalRegionScheduler().run(GlobalPrefix.getInstance(), scheduledTask -> Bukkit.getConsoleSender().sendMessage(message));
    }
}
