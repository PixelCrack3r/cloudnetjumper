package me.pixelgames.pixelcrack3r.cloudnetjumper.listeners;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import eu.cloudnetservice.driver.provider.CloudServiceProvider;
import eu.cloudnetservice.driver.service.ServiceInfoSnapshot;
import me.pixelgames.pixelcrack3r.cloudnetjumper.CloudNetJumper;
import net.kyori.adventure.text.Component;

import java.util.Optional;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class OnPlayerConnectionListener {

    private final CloudServiceProvider cloudServiceProvider;
    private final ProxyServer server;

    public OnPlayerConnectionListener(ProxyServer server, CloudServiceProvider cloudServiceProvider) {
        this.cloudServiceProvider = cloudServiceProvider;
        this.server = server;
    }

    @Subscribe(order = PostOrder.LATE)
    public void onPlayerLogin(PlayerChooseInitialServerEvent e) {
        if(!CloudNetJumper.getInstance().getConfig().get("enabled").getAsBoolean()) return;
        // if(e.getReason() != ServerConnectEvent.Reason.JOIN_PROXY && e.getReason() != ServerConnectEvent.Reason.LOBBY_FALLBACK) return;
        ServiceInfoSnapshot fallback = this.cloudServiceProvider.serviceByName(CloudNetJumper.getInstance().getConfig().get("forceFallbackService").getAsString());
        if(fallback != null) {
            info("Forcing player " + e.getPlayer().getUsername() + " to join on " + fallback.name());
            Optional<RegisteredServer> fallbackServer = this.server.getServer(fallback.name());
            if(!fallbackServer.isPresent()) {
                warning("No matching fallback for " + fallback.name() + " found.");
                this.evadeIfSet(e);
                return;
            }

            e.setInitialServer(fallbackServer.get());
            return;
        }
        this.evadeIfSet(e);

    }

    private void evadeIfSet(PlayerChooseInitialServerEvent e) {
        if(!CloudNetJumper.getInstance().getConfig().get("emergencyEvade").getAsBoolean()) {
            e.getPlayer().disconnect(Component.text("§cWe are sorry, but we couldn't connect you to a valid fallback"));
            e.setInitialServer(null);
        }
    }

    public void info(String message) {
        this.server.getConsoleCommandSource().sendPlainMessage("[INFO] " + message);
    }

    public void warning(String message) {
        this.server.getConsoleCommandSource().sendPlainMessage("[WARN] " + message);
    }
}
