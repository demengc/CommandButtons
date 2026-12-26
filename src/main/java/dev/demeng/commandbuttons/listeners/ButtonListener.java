/*
 * MIT License
 *
 * Copyright (c) 2026 Demeng Chen
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.demeng.commandbuttons.listeners;

import dev.demeng.commandbuttons.CommandButtons;
import dev.demeng.commandbuttons.model.CommandButton;
import dev.demeng.pluginbase.Events;
import dev.demeng.pluginbase.cooldown.Cooldown;
import dev.demeng.pluginbase.cooldown.CooldownMap;
import dev.demeng.pluginbase.terminable.TerminableConsumer;
import dev.demeng.pluginbase.terminable.module.TerminableModule;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

/**
 * The listener responsible for listening for command button interactions.
 */
@RequiredArgsConstructor
public class ButtonListener implements TerminableModule {

  private final CommandButtons i;
  private final CooldownMap<UUID> interactionTimeouts =
      CooldownMap.create(Cooldown.of(500, TimeUnit.MILLISECONDS));

  @Override
  public void setup(@NotNull TerminableConsumer consumer) {

    Events.subscribe(PlayerInteractEvent.class, EventPriority.HIGH)
        .handler(e -> {
          if (e.getClickedBlock() == null
              || (e.getAction() != Action.RIGHT_CLICK_BLOCK && e.getAction() != Action.PHYSICAL)
              || e.getHand() == EquipmentSlot.OFF_HAND) {
            return;
          }

          final CommandButton button = i.getButtonsManager()
              .getButtonByLocation(e.getClickedBlock().getLocation());

          if (button == null) {
            return;
          }

          if (!interactionTimeouts.test(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
            return;
          }

          final boolean success = button.use(e.getPlayer());

          // If the command button use was successful.
          if (success) {

            // Cancel interaction if material is on the "disable interaction" list.
            if (i.getSettings().getStringList("disable-interaction").stream()
                .anyMatch(str -> str.equalsIgnoreCase(e.getClickedBlock().getType().name()))) {
              e.setCancelled(true);
            }

            return;
          }

          // Cancel interaction if unsuccessful.
          e.setCancelled(true);
        })
        .bindWith(consumer);
  }
}
