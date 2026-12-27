package net.pistonmaster.pistonqueue.shared.queue;

import net.pistonmaster.pistonqueue.shared.config.Config;
import net.pistonmaster.pistonqueue.shared.plugin.PistonQueuePlugin;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ServerStatusManager {
  private final Supplier<Config> configSupplier;

  private final Map<String, Integer> onlinePingCounts = new ConcurrentHashMap<>();
  private final Set<String> reportedOutages = ConcurrentHashMap.newKeySet();

  public ServerStatusManager(Supplier<Config> configSupplier) {
    this.configSupplier = configSupplier;
  }

  public void check(PistonQueuePlugin plugin, String server) {
    try {
      var registration = plugin.getServer(server);
      if (registration.isPresent() && registration.get().isOnline()) {
        online(server);
        reportedOutages.remove(server);
        return;
      }

      offline(server);
      if (reportedOutages.add(server)) {
        plugin.warning(registration.isEmpty()
          ? "Server '%s' is missing. Check the proxy server names in config.yml.".formatted(server)
          : "Server '%s' is offline. PistonQueue will keep checking it.".formatted(server));
      }
    } catch (RuntimeException failure) {
      offline(server);
      if (reportedOutages.add(server)) {
        plugin.error("Could not check server '%s': %s".formatted(server, failure.getMessage()));
      }
    }
  }

  public void online(String server) {
    onlinePingCounts.merge(server, 1, (oldValue, newValue) -> {
      //this prevents overflows, count never goes over the configured amount
      final int sum = Integer.sum(oldValue, newValue);
      if (sum > configSupplier.get().minOnlineChecks()) {
        return oldValue;
      }
      return sum;
    });
  }

  public void offline(String server) {
    onlinePingCounts.remove(server);
  }

  public Set<String> getOnlineServers() {
    return onlinePingCounts.entrySet().stream()
      .filter(entry -> entry.getValue() >= configSupplier.get().minOnlineChecks())
      .map(Map.Entry::getKey)
      .collect(Collectors.toSet());
  }

  public void retainServers(Set<String> servers) {
    onlinePingCounts.keySet().removeIf(server -> !servers.contains(server));
    reportedOutages.retainAll(servers);
  }

  // For testing purposes so we can assert there is no overflow risk
  public int getOnlinePingCount(String server) {
    return onlinePingCounts.getOrDefault(server, 0);
  }
}
