package me.zhanshi123.globalprefix;

import com.google.gson.Gson;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Method;
import java.util.function.Consumer;

public class UpdateCheckTask implements Runnable {
    public static void schedule() {
        UpdateCheckTask task = new UpdateCheckTask();
        if (hasFoliaAsyncScheduler()) {
            runWithFoliaAsync(task);
        } else {
            Bukkit.getScheduler().runTaskAsynchronously(GlobalPrefix.getInstance(), task);
        }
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
        if (hasFoliaGlobalScheduler()) {
            runWithFoliaGlobalScheduler(() -> Bukkit.getConsoleSender().sendMessage(message));
        } else {
            Bukkit.getScheduler().runTask(GlobalPrefix.getInstance(), () -> Bukkit.getConsoleSender().sendMessage(message));
        }
    }

    private static boolean hasFoliaAsyncScheduler() {
        return hasMethod(Bukkit.class, "getAsyncScheduler");
    }

    private static boolean hasFoliaGlobalScheduler() {
        return hasMethod(Bukkit.class, "getGlobalRegionScheduler");
    }

    private static boolean hasMethod(Class<?> type, String name) {
        try {
            type.getMethod(name);
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    private static void runWithFoliaAsync(UpdateCheckTask task) {
        try {
            Method getAsyncScheduler = Bukkit.class.getMethod("getAsyncScheduler");
            Object asyncScheduler = getAsyncScheduler.invoke(null);
            Method runNow = asyncScheduler.getClass().getMethod("runNow", Plugin.class, Consumer.class);
            runNow.invoke(asyncScheduler, GlobalPrefix.getInstance(), (Consumer<Object>) scheduledTask -> task.run());
        } catch (ReflectiveOperationException e) {
            Bukkit.getScheduler().runTaskAsynchronously(GlobalPrefix.getInstance(), task);
        }
    }

    private static void runWithFoliaGlobalScheduler(Runnable runnable) {
        try {
            Method getGlobalScheduler = Bukkit.class.getMethod("getGlobalRegionScheduler");
            Object globalScheduler = getGlobalScheduler.invoke(null);
            Method run = globalScheduler.getClass().getMethod("run", Plugin.class, Consumer.class);
            run.invoke(globalScheduler, GlobalPrefix.getInstance(), (Consumer<Object>) scheduledTask -> runnable.run());
        } catch (ReflectiveOperationException e) {
            Bukkit.getScheduler().runTask(GlobalPrefix.getInstance(), runnable);
        }
    }
}
