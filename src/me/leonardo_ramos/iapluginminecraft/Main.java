package me.leonardo_ramos.iapluginminecraft;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class Main extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("IAPlugin conectado à IA Python");
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {

        String msg = e.getMessage();

        // Só responde se começar com @ia
        if (!msg.toLowerCase().startsWith("@ia")) return;

        String pergunta = msg.replaceFirst("(?i)@ia", "").trim();

        e.setCancelled(true);

        // Executa async para não travar o servidor
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                String resposta = chamarIA(pergunta);
                e.getPlayer().sendMessage("§6§lWarriorsIA §8§l>> §b" + resposta);
            } catch (Exception ex) {
                e.getPlayer().sendMessage("§6§lWarriorsIA §8§l>> §cErro ao conectar com a IA.");
                ex.printStackTrace();
            }
        });
    }

    private String chamarIA(String mensagem) throws Exception {

        URL url = new URL("http://127.0.0.1:5000/chat");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setConnectTimeout(3000);
        con.setReadTimeout(3000);
        con.setDoOutput(true);

        String json = "{\"msg\":\"" + mensagem.replace("\"", "\\\"") + "\"}";

        OutputStream os = con.getOutputStream();
        os.write(json.getBytes("UTF-8"));
        os.close();

        BufferedReader br = new BufferedReader(
                new InputStreamReader(con.getInputStream(), "UTF-8")
        );

        String linha = br.readLine();
        br.close();

        // Resposta vem como {"resposta":"texto"}
        return linha.split(":")[1].replace("\"", "").replace("}", "");
    }
}
