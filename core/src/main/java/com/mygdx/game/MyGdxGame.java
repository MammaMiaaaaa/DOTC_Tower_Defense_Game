package com.mygdx.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.SkinLoader;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.mygdx.game.screen.LoadingScreen;
import com.mygdx.game.sprites.SpriteAnimation;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MyGdxGame extends Game implements InputProcessor {
	public static final int WORLD_WIDTH = 1920;
	public static final int WORLD_HEIGHT = 1080;

	public static BitmapFont font,font2,font3,font30px;
	BitmapFontCache fontCache;

	AssetManager assetManager;

	Music menuMusic = null;
	Music ingameMusic = null;


	private static class LazyAssetManager extends AssetManager {
		@Override
		public synchronized <T> T get(String fileName, Class<T> type) {
			if (!isLoaded(fileName, type)) {
				load(fileName, type);
				return finishLoadingAsset(fileName);
			}
			return super.get(fileName, type);
		}
	}

	public AssetManager getAssetManager() {
		return assetManager;
	}

	@Override
	public void create () {
		assetManager = new LazyAssetManager();




//		assetManager.load("Roboto.ttf", BitmapFont.class);


		FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("ARCADE_N.TTF"));
		FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter.size = 25;
		parameter.color = Color.WHITE;
		parameter.flip = false;
		font = generator.generateFont(parameter); // font size 12 pixels
		FreeTypeFontGenerator.FreeTypeFontParameter parameter1 = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter1.size = 20;
		parameter1.color = Color.WHITE;
		parameter1.flip = false;
		font2 = generator.generateFont(parameter1);
		FreeTypeFontGenerator.FreeTypeFontParameter parameter2 = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter2.size = 50;
		parameter2.color = Color.WHITE;
		parameter2.flip = false;
		font3 = generator.generateFont(parameter2);
		FreeTypeFontGenerator.FreeTypeFontParameter parameter3 = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter3.size = 30;
		parameter3.color = Color.WHITE;
		parameter3.flip = false;
		font30px =generator.generateFont(parameter3);
		generator.dispose();


		FileHandleResolver resolver = new InternalFileHandleResolver();
		assetManager.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
		assetManager.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));

		// First, let's define the params and then load our smaller font
		FreetypeFontLoader.FreeTypeFontLoaderParameter mySmallFont = new FreetypeFontLoader.FreeTypeFontLoaderParameter();
		mySmallFont.fontFileName = "ARCADE_N.TTF";
		mySmallFont.fontParameters.size = 16;
		mySmallFont.fontParameters.flip = true;

		FreetypeFontLoader.FreeTypeFontLoaderParameter bigFontUI = new FreetypeFontLoader.FreeTypeFontLoaderParameter();
		bigFontUI.fontFileName = "ARCADE_N.TTF";
		bigFontUI.fontParameters.size = 32;
		bigFontUI.fontParameters.flip = false;
		assetManager.load("bigfontui.ttf", BitmapFont.class, bigFontUI);

		SkinLoader.SkinParameter skinParam = new SkinLoader.SkinParameter("uiskin.atlas");
		assetManager.load("uiskin.json", Skin.class, skinParam);

		this.setScreen(new LoadingScreen(this));
	}
	@Override
	public void resize(int width, int height) {
		super.resize(width, height);

	}
	@Override
	public void render () {
		super.render();
	}

	@Override
	public void dispose () {

		assetManager.dispose();
	}
	//	public void update() throws InterruptedException {
//
////		for (Enemy e: enemyList) {
////			e.update();
////		}
//
//	}
	public static TextureRegion[] CreateAnimationFrames(Texture tex, int frameCount, boolean flipx, boolean flipy)
	{
		int frameWidth = tex.getWidth() / frameCount;
		int frameHeight = tex.getHeight();
		TextureRegion[][] tmp = TextureRegion.split(tex, frameWidth, frameHeight);
		TextureRegion[] frames = new TextureRegion[frameCount];
		for (int i = 0; i < frameCount; i++) {
			frames[i] = tmp[0][i];
			frames[i].flip(flipx, flipy);
		}
		return frames;
	}

	private static Properties spriteOffsets;

	private static Properties getSpriteOffsets() {
		if (spriteOffsets == null) {
			spriteOffsets = new Properties();
			try (InputStream input = Gdx.files.internal("sprite_offsets.properties").read()) {
				spriteOffsets.load(input);
			} catch (IOException | RuntimeException e) {
				Gdx.app.error("DOTC", "Unable to load sprite offsets", e);
			}
		}
		return spriteOffsets;
	}

	public static SpriteAnimation createSpriteAnimation(AssetManager assetManager, String fileName,
													 int frameCount, float frameDuration,
													 boolean flipX, boolean flipY,
													 float targetWidth, float targetHeight) {
		Texture texture = assetManager.get(fileName, Texture.class);
		TextureRegion[] frames = CreateAnimationFrames(texture, frameCount, flipX, flipY);
		int frameWidth = texture.getWidth() / frameCount;
		int frameHeight = texture.getHeight();
		float cropX = 0;
		float cropY = 0;
		float cropWidth = frameWidth;
		float cropHeight = frameHeight;
		float originalWidth = frameWidth;
		float originalHeight = frameHeight;

		String metadata = getSpriteOffsets().getProperty(fileName);
		if (metadata != null) {
			String[] values = metadata.split(",");
			if (values.length >= 6) {
				cropX = Float.parseFloat(values[0]);
				cropY = Float.parseFloat(values[1]);
				cropWidth = Float.parseFloat(values[2]);
				cropHeight = Float.parseFloat(values[3]);
				originalWidth = Float.parseFloat(values[4]);
				originalHeight = Float.parseFloat(values[5]);
			}
		}

		return new SpriteAnimation(new Animation<>(frameDuration, frames), cropX, cropY,
				cropWidth, cropHeight, originalWidth, originalHeight, targetWidth, targetHeight);
	}

	public void PlayMenuMusic(){
		if(menuMusic == null)
			menuMusic = assetManager.get("MainMenuMusic.ogg", Music.class);
		menuMusic.setLooping(true);
		if(!menuMusic.isPlaying())
			menuMusic.play();
	}
	public void StopMenuMusic(){
		if (menuMusic.isPlaying())
			menuMusic.stop();
	}
	public void PlayInGameMusic(){
		if(ingameMusic == null)
			ingameMusic = assetManager.get("InGameMusic.ogg", Music.class);
		ingameMusic.setLooping(true);
		if(!ingameMusic.isPlaying())
			ingameMusic.play();
	}
	public void StopInGameMusic(){
			ingameMusic.stop();
	}
	public void PauseInGameMusic(){
		ingameMusic.pause();

	}
	@Override
	public boolean keyDown(int keycode) {
		return false;
	}

	@Override
	public boolean keyUp(int keycode) {
		return false;
	}

	@Override
	public boolean keyTyped(char character) {
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
		return false;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		return false;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		return false;
	}

	@Override
	public boolean scrolled(float amountX, float amountY) {
		return false;
	}

}
