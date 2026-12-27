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
package net.pistonmaster.pistonqueue.bungee.listeners;

import net.md_5.bungee.api.ServerConnectRequest;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.pistonmaster.pistonqueue.bungee.PistonQueueBungee;
import net.pistonmaster.pistonqueue.shared.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class QueueListenerBungeeTest {
  @Test
  void leavesCancelledTransfersAlone() {
    var plugin = mock(PistonQueueBungee.class);
    when(plugin.getConfiguration()).thenReturn(new Config());
    var listener = new QueueListenerBungee(plugin);
    var player = mock(ProxiedPlayer.class);
    var target = mock(ServerInfo.class);
    var reason = ServerConnectEvent.Reason.PLUGIN;
    var request = mock(ServerConnectRequest.class);
    var event = new ServerConnectEvent(player, target, reason, request);
    event.setCancelled(true);

    listener.onSend(event);

    assertTrue(event.isCancelled());
    assertSame(target, event.getTarget());
    verify(plugin, never()).wrapPlayer(player);
  }
}
