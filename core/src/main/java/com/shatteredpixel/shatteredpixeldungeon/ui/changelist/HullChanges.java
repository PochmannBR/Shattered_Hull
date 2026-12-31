/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 *
 * Shattered Hull
 * Copyright (C) 2026 Pablo Pochmann / Insane Goblin
 */


package com.shatteredpixel.shatteredpixeldungeon.ui.changelist;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BeeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM300Sprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FabricatorSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KingSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MonkSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;

//Shattered Hull: histórico de versões do próprio jogo
public class HullChanges {

	public static void addAllChanges( ArrayList<ChangeInfo> changeInfos ){
		add( changeInfos, "v0.9.7", new ChangeButton[]{
				new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TrajeExo.Sprite(), msg("v097_pilot_title"), msg("v097_pilot")),
				new ChangeButton(Icons.get(Icons.BADGES), msg("v097_badges_title"), msg("v097_badges")),
		});

		add( changeInfos, "v0.9.6", new ChangeButton[]{
				new ChangeButton(new ItemSprite(ItemSpriteSheet.HOLDER), msg("v096_icons_title"), msg("v096_icons")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.LONGSWORD), msg("v096_weapons_title"), msg("v096_weapons")),
				new ChangeButton(Icons.get(Icons.DISPLAY_LAND), msg("v096_title_title"), msg("v096_title")),
				new ChangeButton(Icons.get(Icons.AUDIO), msg("v096_sounds_title"), msg("v096_sounds")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.BEACON), msg("v096_music_title"), msg("v096_music")),
		});

		add( changeInfos, "v0.9.5", new ChangeButton[]{
				new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TrajeExo.Sprite(), msg("v095_pilot_title"), msg("v095_pilot")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v095_ducts_title"), msg("v095_ducts")),
				new ChangeButton(new FabricatorSprite(), msg("v095_fab_title"), msg("v095_fab")),
		});

		add( changeInfos, "v0.9.4", new ChangeButton[]{
				new ChangeButton(new ItemSprite(ItemSpriteSheet.SERVICE_RIFLE), msg("v094_rifle_title"), msg("v094_rifle")),
				new ChangeButton(new KingSprite(), msg("v094_bosses_title"), msg("v094_bosses")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v094_art_title"), msg("v094_art")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.WOOLY_BOMB), msg("v094_names_title"), msg("v094_names")),
		});
		add( changeInfos, "v0.9.3", new ChangeButton[]{
				new ChangeButton(new FabricatorSprite(), msg("v093_fab_title"), msg("v093_fab")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v093_art_title"), msg("v093_art")),
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.CLERIC), msg("v093_sint_title"), msg("v093_sint")),
		});
		add( changeInfos, "v0.9.2", new ChangeButton[]{
				new ChangeButton(Icons.get(Icons.WARNING), msg("v092_fixes_title"), msg("v092_fixes")),
		});
		add( changeInfos, "v0.9.1", new ChangeButton[]{
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.MAGE), msg("v091_mage_title"), msg("v091_mage")),
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.CLERIC), msg("v091_classes_title"), msg("v091_classes")),
				new ChangeButton(Icons.get(Icons.WARNING), msg("v091_fixes_title"), msg("v091_fixes")),
		});
		add( changeInfos, "v0.9.0", new ChangeButton[]{
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.MAGE), msg("v090_mage_title"), msg("v090_mage")),
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.CLERIC), msg("v090_cleric_title"), msg("v090_cleric")),
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.DUELIST), msg("v090_duelist_title"), msg("v090_duelist")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v090_terminals_title"), msg("v090_terminals")),
		});
		add( changeInfos, "v0.8.2", new ChangeButton[]{
				new ChangeButton(new ItemSprite(ItemSpriteSheet.ANKH), msg("v082_texts_title"), msg("v082_texts")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v082_terrain_title"), msg("v082_terrain")),
				new ChangeButton(Icons.get(Icons.BADGES), msg("v082_badges_title"), msg("v082_badges")),
				new ChangeButton(Icons.get(Icons.GOLD), msg("v082_support_title"), msg("v082_support")),
		});
		add( changeInfos, "v0.8.1", new ChangeButton[]{
				new ChangeButton(Icons.get(Icons.ALCHEMY), msg("v081_names_title"), msg("v081_names")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.CURSE_INFUSE), msg("v081_corrupt_title"), msg("v081_corrupt")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.SUPPRESSED_PISTOL), msg("v081_recon_title"), msg("v081_recon")),
				new ChangeButton(new DM300Sprite(), msg("v081_caves_title"), msg("v081_caves")),
				new ChangeButton(new FabricatorSprite(), msg("v081_fab_title"), msg("v081_fab")),
		});

		add( changeInfos, "v0.8.0", new ChangeButton[]{
				new ChangeButton(Icons.get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.ROGUE), msg("v080_class_title"), msg("v080_class")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.SUPPRESSED_PISTOL), msg("v080_stealth_title"), msg("v080_stealth")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.SERVICE_RIFLE), msg("v080_noise_title"), msg("v080_noise")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.MASTERY), msg("v080_manual_title"), msg("v080_manual")),
				new ChangeButton(new com.shatteredpixel.shatteredpixeldungeon.sprites.ScorpioSprite(), msg("v080_art_title"), msg("v080_art")),
		});

		add( changeInfos, "v0.7.0", new ChangeButton[]{
				new ChangeButton(new MonkSprite(), msg("v070_art_title"), msg("v070_art")),
				new ChangeButton(new BeeSprite(), msg("v070_names_title"), msg("v070_names")),
				new ChangeButton(Icons.get(Icons.GOLD), msg("v070_store_title"), msg("v070_store")),
				new ChangeButton(Icons.get(Icons.WARNING), msg("v070_continue_title"), msg("v070_continue")),
				new ChangeButton(Icons.get(Icons.PREFS), msg("v070_balance_title"), msg("v070_balance")),
		});
		add( changeInfos, "v0.6.0", new ChangeButton[]{
				new ChangeButton(new DM300Sprite(), msg("v060_caves_title"), msg("v060_caves")),
				new ChangeButton(new KingSprite(), msg("v060_city_title"), msg("v060_city")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.AMULET), msg("v060_halls_title"), msg("v060_halls")),
				new ChangeButton(Icons.get(Icons.JOURNAL), msg("v060_logs_title"), msg("v060_logs")),
				new ChangeButton(new WandmakerSprite(), msg("v060_art_title"), msg("v060_art")),
				new ChangeButton(Icons.get(Icons.LANGS), msg("v060_english_title"), msg("v060_english")),
		});
		add( changeInfos, "v0.5.0", new ChangeButton[]{
				new ChangeButton(Icons.get(Icons.STAIRS), msg("v050_story_title"), msg("v050_story")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.WAND_MAGIC_MISSILE), msg("v050_items_title"), msg("v050_items")),
				new ChangeButton(Icons.get(Icons.TALENT), msg("v050_marine_title"), msg("v050_marine")),
				new ChangeButton(new GhostSprite(), msg("v050_npcs_title"), msg("v050_npcs")),
				new ChangeButton(new FabricatorSprite(), msg("v040_recycle_title"), msg("v040_recycle")),
		});
		add( changeInfos, "v0.4.0", new ChangeButton[]{
				new ChangeButton(new GooSprite(), msg("v040_boss_title"), msg("v040_boss")),
				new ChangeButton(Icons.get(Icons.TALENT), msg("v040_enemies_title"), msg("v040_enemies")),
				new ChangeButton(Icons.get(Icons.WARNING), msg("v040_continue_title"), msg("v040_continue")),
				new ChangeButton(Icons.get(Icons.PREFS), msg("v040_balance_title"), msg("v040_balance")),
				new ChangeButton(Icons.get(Icons.ENTER), msg("v040_classes_title"), msg("v040_classes")),
		});
		add( changeInfos, "v0.3.0", new ChangeButton[]{
				new ChangeButton(new FabricatorSprite(), msg("v030_fab_title"), msg("v030_fab")),
				new ChangeButton(Icons.get(Icons.INFO), msg("v030_credits_title"), msg("v030_credits")),
		});
		add( changeInfos, "v0.2.0", new ChangeButton[]{
				new ChangeButton(new ItemSprite(ItemSpriteSheet.SERVICE_RIFLE), msg("v020_rifle_title"), msg("v020_rifle")),
				new ChangeButton(new ItemSprite(ItemSpriteSheet.GOLD), msg("v020_laztro_title"), msg("v020_laztro")),
				new ChangeButton(Icons.get(Icons.JOURNAL), msg("v020_story_title"), msg("v020_story")),
				new ChangeButton(Icons.get(Icons.DEPTH), msg("v020_env_title"), msg("v020_env")),
		});
		add( changeInfos, "v0.1.0", new ChangeButton[]{
				new ChangeButton(Icons.get(Icons.SHPX), msg("v010_base_title"), msg("v010_base")),
		});
	}

	private static void add( ArrayList<ChangeInfo> changeInfos, String version, ChangeButton[] buttons ){
		ChangeInfo changes = new ChangeInfo(version, true, "");
		changes.hardlight(Window.TITLE_COLOR);
		changeInfos.add(changes);
		for (ChangeButton b : buttons){
			changes.addButton(b);
		}
	}

	private static String msg( String key ){
		return Messages.get(ChangesScene.class, "hull_" + key);
	}
}
