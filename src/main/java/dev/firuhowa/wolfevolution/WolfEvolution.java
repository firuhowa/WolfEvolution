
package dev.firuhowa.wolfevolution;

import dev.firuhowa.wolfevolution.item.WolfCallItems;
import dev.firuhowa.wolfevolution.recipe.WolfCallRecipes;
import dev.firuhowa.wolfevolution.network.WhistlePayload;
import dev.firuhowa.wolfevolution.network.PlayerActivityPayload;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.wolf.Wolf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WolfEvolution implements ModInitializer {

	public static final String MOD_ID = "wolfevolution";
	public static final Logger LOGGER =
			LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		LOGGER.info("WolfEvolution is initializing...");

		// Sounds
		WolfEvolutionSounds.initialize();

		// Wolf Call item
		WolfCallItems.initialize();

		// Wolf Call crafting recipe
		WolfCallRecipes.initialize();

		// Wolf sleep data
		WolfSleepData.initialize();

		// Network payload registration
		PayloadTypeRegistry.serverboundPlay().register(
				WhistlePayload.TYPE,
				WhistlePayload.CODEC
		);

		PayloadTypeRegistry.serverboundPlay().register(
				PlayerActivityPayload.TYPE,
				PlayerActivityPayload.CODEC
		);

		// Wolf whistle receiver
		ServerPlayNetworking.registerGlobalReceiver(
				WhistlePayload.TYPE,
				(payload, context) ->
						WolfWhistleHandler.handle(context.player())
		);

		// Player activity receiver
		ServerPlayNetworking.registerGlobalReceiver(
				PlayerActivityPayload.TYPE,
				(payload, context) ->
						PlayerAfkTracker.markActive(context.player())
		);

		// Server tick
		ServerTickEvents.END_SERVER_TICK.register(server -> {

			server.getPlayerList().getPlayers().forEach(player -> {

				PlayerAfkTracker.update(player);

				WolfSleepManager.update(player);

			});

		});

		// Recover wolf sleep state after entity loading
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {

			if (entity instanceof Wolf wolf) {

				WolfSleepData.recoverAfterReload(wolf);

			}

		});

		// Cleanup when player disconnects
		ServerPlayConnectionEvents.DISCONNECT.register(
				(handler, server) -> {

					PlayerAfkTracker.remove(handler.player);

					WolfSleepManager.removeOwner(handler.player);

				}
		);

		LOGGER.info("WolfEvolution AFK tracker initialized.");
		LOGGER.info("WolfEvolution wolf sleep manager initialized.");
		LOGGER.info("WolfEvolution whistle system initialized.");
		LOGGER.info("WolfEvolution AI systems are ready!");
		LOGGER.info("WolfEvolution initialized successfully!");

	}

	public static Identifier id(String path) {

		return Identifier.fromNamespaceAndPath(
				MOD_ID,
				path
		);

	}
}
