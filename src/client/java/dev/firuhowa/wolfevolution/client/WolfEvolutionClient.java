package dev.firuhowa.wolfevolution.client;

import dev.firuhowa.wolfevolution.WolfEvolution;
import net.fabricmc.api.ClientModInitializer;

public class WolfEvolutionClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

		WolfEvolution.LOGGER.info(
				"WolfEvolution client systems initialized."
		);

		// 口笛キーを登録
		WhistleKeyBindings.initialize();

		// プレイヤー自身の移動・視点操作を検知
		PlayerActivityTracker.initialize();

		WolfEvolution.LOGGER.info(
				"WolfEvolution whistle key registered."
		);
	}
}