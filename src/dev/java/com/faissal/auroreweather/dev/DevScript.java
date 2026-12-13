package com.faissal.auroreweather.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * DEV ONLY (never in the released jar): plays run/aw-test.txt once the world is loaded.
 * Lines: "/command" (run as the player with full rights), "wait <ticks>", "shot <name>", "gui on|off", "quit".
 * {X} and {Z} are the player's block position when the script starts.
 */
@Mixin(Minecraft.class)
public abstract class DevScript {
	private static List<String> lines;
	private static int pc, waitTicks, worldTicks;
	private static int ax, az;

	@Inject(method = "tick", at = @At("TAIL"))
	private void auroreWeather$devScript(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.level == null || mc.player == null) return;
		if (++worldTicks < 100) return; // let the world settle
		try {
			if (lines == null) {
				File f = new File(mc.gameDirectory, "aw-test.txt");
				if (!f.exists()) { lines = List.of(); return; }
				lines = new ArrayList<>(Files.readAllLines(f.toPath()));
				ax = mc.player.blockPosition().getX();
				az = mc.player.blockPosition().getZ();
				System.out.println("[aw-test] start at " + ax + " " + az);
			}
			if (waitTicks > 0) { waitTicks--; return; }
			while (pc < lines.size()) {
				String l = lines.get(pc++).trim().replace("{X}", "").replace("{Z}", "");
				l = expand(lines.get(pc - 1).trim());
				if (l.isEmpty() || l.startsWith("#")) continue;
				System.out.println("[aw-test] " + l);
				if (l.startsWith("/")) {
					IntegratedServer server = mc.getSingleplayerServer();
					String cmd = l.substring(1);
					server.execute(() -> {
						ServerPlayer p = server.getPlayerList().getPlayers().get(0);
						server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(p).withPosition(p.position()).withLevel(p.level()), cmd);
					});
					return; // one command per tick
				} else if (l.startsWith("wait ")) {
					waitTicks = Integer.parseInt(l.substring(5).trim());
					return;
				} else if (l.startsWith("shot ")) {
					Screenshot.grab(mc.gameDirectory, "aw-" + l.substring(5).trim() + ".png", mc.gameRenderer.mainRenderTarget(), 1, c -> {});
					waitTicks = 10;
					return;
				} else if (l.startsWith("gui ")) {
					if (mc.gui.hud.isHidden() != l.endsWith("off")) mc.gui.hud.toggle();
				} else if (l.equals("tpocean")) {
					// teleport to the nearest ocean, onto a small glass platform 8 blocks above the sea
					IntegratedServer server = mc.getSingleplayerServer();
					server.execute(() -> {
						ServerPlayer p = server.getPlayerList().getPlayers().get(0);
						net.minecraft.server.level.ServerLevel lv = (net.minecraft.server.level.ServerLevel) p.level();
						var found = lv.findClosestBiome3d(h -> h.is(net.minecraft.tags.BiomeTags.IS_OCEAN) && !h.getRegisteredName().contains("frozen") && !h.getRegisteredName().contains("cold"), p.blockPosition(), 6400, 32, 64);
						if (found == null) found = lv.findClosestBiome3d(h -> h.is(net.minecraft.tags.BiomeTags.IS_OCEAN), p.blockPosition(), 6400, 32, 64);
						if (found == null) { System.out.println("[aw-test] no ocean found"); return; }
						int x = found.getFirst().getX(), z = found.getFirst().getZ();
						for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++)
							lv.setBlockAndUpdate(new net.minecraft.core.BlockPos(x + i, 70, z + j), net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState());
						p.teleportTo(x + 0.5, 71, z + 0.5);
						ax = x; az = z;
						System.out.println("[aw-test] ocean at " + x + " " + z);
					});
					waitTicks = 80;
					return;
				} else if (l.startsWith("view ")) {
					mc.options.setCameraType(net.minecraft.client.CameraType.values()[Integer.parseInt(l.substring(5).trim())]);
				} else if (l.equals("stats")) {
					System.out.println("[aw-test] distant bolts=" + com.faissal.auroreweather.client.ClientWeather.distantBolts + " cloud flashes=" + com.faissal.auroreweather.client.ClientWeather.cloudFlashes);
				} else if (l.equals("quit")) {
					mc.stop();
					return;
				}
			}
		} catch (Exception e) {
			System.out.println("[aw-test] error " + e);
			pc++;
		}
	}

	private static String expand(String s) {
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{([XZ])([+-]\\d+)?\\}").matcher(s);
		StringBuilder b = new StringBuilder();
		while (m.find()) {
			int base = m.group(1).equals("X") ? ax : az;
			int off = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
			m.appendReplacement(b, Integer.toString(base + off));
		}
		m.appendTail(b);
		return b.toString();
	}
}
