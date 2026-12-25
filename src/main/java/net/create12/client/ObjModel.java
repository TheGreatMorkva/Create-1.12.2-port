package net.create12.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.create12.Create12;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

/**
 * Минимальный загрузчик и рендерер OBJ-моделей для TESR (обходит систему моделей Forge).
 * Поддерживает v/vt/vn, грани из 3 и 4 вершин и материалы (usemtl), сопоставленные с текстурами блочного атласа.
 */
public class ObjModel {

	private static class Face {
		int[] v, vt, vn;
		String material;
	}

	private final List<float[]> vertices = new ArrayList<>();
	private final List<float[]> uvs = new ArrayList<>();
	private final List<float[]> normals = new ArrayList<>();
	private final List<Face> faces = new ArrayList<>();
	private final Map<String, String> materialTextures;

	private ObjModel(Map<String, String> materialTextures) {
		this.materialTextures = materialTextures;
	}

	/**
	 * @param location например create:models/block/water_wheel/water_wheel.obj
	 * @param materialTextures имя материала -> имя спрайта в блочном атласе (create:block/axis)
	 */
	public static ObjModel load(ResourceLocation location, Map<String, String> materialTextures) {
		ObjModel model = new ObjModel(materialTextures);
		try (InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String material = null;
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#"))
					continue;
				String[] p = line.split("\\s+");
				switch (p[0]) {
				case "v":
					model.vertices.add(new float[] { Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3]) });
					break;
				case "vt":
					model.uvs.add(new float[] { Float.parseFloat(p[1]), Float.parseFloat(p[2]) });
					break;
				case "vn":
					model.normals.add(new float[] { Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3]) });
					break;
				case "usemtl":
					material = p.length > 1 ? p[1] : null;
					break;
				case "f":
					model.faces.add(parseFace(p, material));
					break;
				default:
					break;
				}
			}
		} catch (IOException | RuntimeException e) {
			Create12.LOGGER.error("Не удалось загрузить OBJ-модель " + location, e);
		}
		return model;
	}

	private static Face parseFace(String[] p, String material) {
		int n = p.length - 1;
		Face face = new Face();
		face.material = material;
		face.v = new int[n];
		face.vt = new int[n];
		face.vn = new int[n];
		for (int i = 0; i < n; i++) {
			String[] idx = p[i + 1].split("/", -1);
			face.v[i] = Integer.parseInt(idx[0]) - 1;
			face.vt[i] = idx.length > 1 && !idx[1].isEmpty() ? Integer.parseInt(idx[1]) - 1 : -1;
			face.vn[i] = idx.length > 2 && !idx[2].isEmpty() ? Integer.parseInt(idx[2]) - 1 : -1;
		}
		return face;
	}

	/** Все спрайты, нужные модели (для регистрации в атласе). */
	public static void registerSprites(TextureMap map, Map<String, String> materialTextures) {
		for (String sprite : materialTextures.values())
			map.registerSprite(new ResourceLocation(sprite));
	}

	/**
	 * Добавляет все грани в буфер (формат BLOCK, режим QUADS).
	 *
	 * @param skyLight, blockLight значения lightmap (0..240)
	 */
	public void render(BufferBuilder buffer, int skyLight, int blockLight) {
		TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
		Map<String, TextureAtlasSprite> sprites = new HashMap<>();

		for (Face face : faces) {
			TextureAtlasSprite sprite = sprites.get(face.material);
			if (sprite == null) {
				String name = materialTextures.get(face.material);
				sprite = name == null ? atlas.getMissingSprite() : atlas.getAtlasSprite(name);
				sprites.put(face.material, sprite);
			}

			int count = Math.max(face.v.length, 4);
			for (int i = 0; i < count; i++) {
				int k = Math.min(i, face.v.length - 1);
				float[] pos = vertices.get(face.v[k]);

				float u = 0, v = 0;
				if (face.vt[k] >= 0) {
					float[] uv = uvs.get(face.vt[k]);
					u = sprite.getInterpolatedU(uv[0] * 16);
					v = sprite.getInterpolatedV((1 - uv[1]) * 16);
				}

				float shade = 1;
				if (face.vn[k] >= 0) {
					float[] n = normals.get(face.vn[k]);
					float ny = n[1];
					shade = n[0] * n[0] * .6f + n[2] * n[2] * .8f + ny * ny * (ny > 0 ? 1f : .5f);
				}

				buffer.pos(pos[0], pos[1], pos[2]).color(shade, shade, shade, 1f).tex(u, v)
					.lightmap(skyLight, blockLight).endVertex();
			}
		}
	}
}
