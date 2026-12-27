/*
 * #%L
 * PistonQueue
 * %%
 * Copyright (C) 2021 AlexProgrammerDE
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package net.pistonmaster.pistonqueue.velocity.listeners;

import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import net.pistonmaster.pistonqueue.shared.config.Config;
import net.pistonmaster.pistonqueue.shared.utils.StorageTool;
import net.pistonmaster.pistonqueue.shared.wrapper.PlayerWrapper;
import net.pistonmaster.pistonqueue.velocity.PistonQueueVelocity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QueueListenerVelocityTest {
  private final Config config = new Config();
  private final Player player = mock(Player.class);
  private final PlayerWrapper wrapped = mock(PlayerWrapper.class);
  private final UUID playerId = UUID.randomUUID();
  private final RegisteredServer main = server("main");
  private final RegisteredServer queue = server("queue");
  private final RegisteredServer lobby = server("lobby");
  private QueueListenerVelocity listener;

  private static RegisteredServer server(String name) {
    var server = mock(RegisteredServer.class);
    when(server.getServerInfo()).thenReturn(new ServerInfo(name, new InetSocketAddress(InetAddress.getLoopbackAddress(), 25565)));
    return server;
  }

  @BeforeEach
  void setUp(@TempDir Path data) {
    StorageTool.setupTool(data);
    config.copyFrom(new Config());
    config.setEnableSourceServer(true);
    config.setAlwaysQueue(true);
    config.setMinOnlineChecks(1);
    var plugin = mock(PistonQueueVelocity.class);
    var proxy = mock(ProxyServer.class);
    when(plugin.getConfiguration()).thenReturn(config);
    when(plugin.getProxyServer()).thenReturn(proxy);
    when(plugin.wrapPlayer(player)).thenReturn(wrapped);
    when(wrapped.getUniqueId()).thenReturn(playerId);
    when(wrapped.getName()).thenReturn("Example");
    when(proxy.getServer("queue")).thenReturn(Optional.of(queue));
    when(proxy.getServer("main")).thenReturn(Optional.of(main));
    listener = new QueueListenerVelocity(plugin);
  }

  @Test
  void initialConnectionIsNotACompletedSourceTransfer() {
    var event = new ServerPreConnectEvent(player, lobby, null);
    listener.onSend(event);
    assertSame(lobby, event.getResult().getServer().orElseThrow());
    assertTrue(config.getQueueType(wrapped).getQueueMap().isEmpty());
  }

  @Test
  void routesAnAllowedTransferUsingTheEventSourceEvenAfterDetachment() {
    var event = new ServerPreConnectEvent(player, main, lobby);
    listener.onSend(event);
    assertSame(queue, event.getResult().getServer().orElseThrow());
    var entries = config.getQueueType(wrapped).getQueueMap();
    assertEquals(1, entries.size());
    assertEquals("main", entries.get(playerId).targetServer());
  }

  @Test
  void unavailableQueueDeniesTheTransferAndReconnectCreatesJustOneEntry() {
    config.setKickWhenDown(true);
    config.setRawKickWhenDownServers(List.of("%TARGET_SERVER%"));
    var status = listener.getServerStatusManager();
    status.online("main");
    var blocked = new ServerPreConnectEvent(player, main, lobby);
    listener.onSend(blocked);
    assertFalse(blocked.getResult().isAllowed());
    verify(wrapped).disconnect(config.queueUnavailableMessage());
    assertTrue(config.getQueueType(wrapped).getQueueMap().isEmpty());

    status.online("queue");
    var retry = new ServerPreConnectEvent(player, main, lobby);
    listener.onSend(retry);
    assertSame(queue, retry.getResult().getServer().orElseThrow());
    assertEquals(1, config.getQueueType(wrapped).getQueueMap().size());
    verify(wrapped, times(1)).disconnect(anyString());
  }

  @Test
  void ignoresADeniedConnectInEitherMode() {
    for (boolean sourceMode : new boolean[]{true, false}) {
      config.setEnableSourceServer(sourceMode);
      var event = new ServerPreConnectEvent(player, main, null);
      event.setResult(ServerPreConnectEvent.ServerResult.denied());
      listener.onSend(event);
      assertFalse(event.getResult().isAllowed());
      assertTrue(config.getQueueType(wrapped).getQueueMap().isEmpty());
    }
  }

  @Test
  void anUnrelatedSourceDoesNotEnterTheQueue() {
    when(wrapped.getCurrentServer()).thenReturn(Optional.of("lobby"));
    var event = new ServerPreConnectEvent(player, main, server("other"));
    listener.onSend(event);
    assertSame(main, event.getResult().getServer().orElseThrow());
    assertTrue(config.getQueueType(wrapped).getQueueMap().isEmpty());
  }
}
