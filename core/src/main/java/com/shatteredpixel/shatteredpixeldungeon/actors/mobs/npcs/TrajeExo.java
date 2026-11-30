/*
 * Shattered Hull
 * Copyright (C) 2026 Pablo Pochmann / Insane Goblin
 *
 * Baseado em Shattered Pixel Dungeon, Copyright (C) 2014-2025 Evan Debenham,
 * e Pixel Dungeon, Copyright (C) 2012-2015 Oleg Dobrokhotov.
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
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.hull.Piloto;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//Shattered Hull 0.9.5: o exoesqueleto vazio do Piloto. Fica parado no lugar e pode ser atacado.
//Com a integridade zerada entra em pane: os inimigos o ignoram e ele nunca é destruído de vez.
//No Mestre do Traje anda e luta sozinho, com as ordens do Eco do Sgt. Brandt.
public class TrajeExo extends DirectableAlly {

	{
		spriteClass = Sprite.class;
		HP = HT = 10;
		defenseSkill = 0;
		EXP = 0;
		properties.add(Property.INORGANIC);
		immunities.add(ToxicGas.class);
		immunities.add(CorrosiveGas.class);
		immunities.add(Poison.class);
		immunities.add(Bleeding.class);
		immunities.add(Charm.class);
		immunities.add(Terror.class);
		state = WANDERING;
	}

	public int tier = 1;
	private boolean pane = false;
	private float parcial = 0;

	private Hero hero(){
		return Dungeon.hero;
	}

	public boolean emPane(){
		return pane;
	}

	//ejeção controlada: o traje sai da pane mais cedo
	public float limitePane(){
		Hero h = hero();
		int p = h == null ? 0 : h.pointsInTalent(Talent.EJECAO_CONTROLADA);
		return Piloto.PANE_SAIDA - 0.05f * p;
	}

	public void entrarPane(){
		pane = true;
		HP = 0;
		alignment = Alignment.NEUTRAL;
		enemy = null;
		state = WANDERING;
		if (sprite != null) ((Sprite) sprite).atualizar(this);
	}

	private void sairPane(){
		pane = false;
		alignment = Alignment.ALLY;
		if (sprite != null) ((Sprite) sprite).atualizar(this);
		GLog.p(Messages.get(this, "pane_fim"));
	}

	private boolean autonomo(){
		return Piloto.mestre(hero());
	}

	private int sentinela(){
		Hero h = hero();
		return h == null ? 0 : h.pointsInTalent(Talent.MODO_SENTINELA);
	}

	private float fatorCanhao(){
		float f = 0;
		if (autonomo()) f = Piloto.DANO_AUTONOMO;
		int s = sentinela();
		if (s > 0) f = Math.max(f, 0.3f + 0.3f * s);
		return f;
	}

	@Override
	public boolean isAlive() {
		//o traje em pane continua no setor
		return true;
	}

	@Override
	protected boolean act() {
		Hero h = hero();
		if (h != null){
			int m = Piloto.traje(h).max();
			if (m != HT){
				HT = m;
				HP = Math.min(HP, HT);
			}
		}

		//parado e vazio, a integridade volta 3 vezes mais rápido
		if (HP < HT && Regeneration.regenOn()){
			parcial += Piloto.REGEN_PARADO;
			if (parcial >= 1){
				HP = Math.min(HT, HP + (int) parcial);
				parcial -= (int) parcial;
			}
		}
		if (pane && HP >= Math.ceil(HT * limitePane())) sairPane();

		if (pane){
			spend(TICK);
			return true;
		}

		if (autonomo()){
			return super.act();
		}

		//parado: só o modo sentinela dispara
		if (fatorCanhao() > 0){
			Char alvo = alvoSentinela();
			if (alvo != null){
				enemy = alvo;
				return doAttack(alvo);
			}
		}
		spend(TICK);
		return true;
	}

	private Char alvoSentinela(){
		Char melhor = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Alignment.ENEMY && m.isAlive() && m.invisible <= 0 && podeDisparar(m)){
				if (melhor == null || Dungeon.level.distance(pos, m.pos) < Dungeon.level.distance(pos, melhor.pos)) melhor = m;
			}
		}
		return melhor;
	}

	private boolean podeDisparar(Char c){
		if (Dungeon.level.distance(pos, c.pos) > 8) return false;
		Ballistica b = new Ballistica(pos, c.pos, Ballistica.PROJECTILE);
		return b.collisionPos == c.pos;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		if (pane) return false;
		if (Dungeon.level.adjacent(pos, enemy.pos)) return autonomo();
		return fatorCanhao() > 0 && podeDisparar(enemy);
	}

	@Override
	protected boolean getCloser(int target) {
		if (!autonomo() || pane) return false;
		return super.getCloser(target);
	}

	@Override
	protected boolean getFurther(int target) {
		if (!autonomo() || pane) return false;
		return super.getFurther(target);
	}

	@Override
	public int damageRoll() {
		Hero h = hero();
		if (enemy != null && !Dungeon.level.adjacent(pos, enemy.pos)){
			SpiritBow bow = Piloto.canhao(h);
			if (bow != null){
				return Math.round(Random.NormalIntRange(bow.min(), bow.max()) * fatorCanhao());
			}
			return Random.NormalIntRange(1, 4);
		}
		//punhos hidráulicos
		int lvl = h == null ? 1 : h.lvl;
		return Random.NormalIntRange(1 + lvl / 4, 4 + lvl / 2);
	}

	@Override
	public int attackSkill(Char target) {
		Hero h = hero();
		return h == null ? 10 : 9 + h.lvl;
	}

	@Override
	public int defenseSkill(Char enemy) {
		if (pane) return 0;
		Hero h = hero();
		if (!autonomo() || h == null) return 0;
		return (4 + h.lvl) / 2;
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll();
		Hero h = hero();
		Armor a = h == null ? null : h.belongings.armor;
		if (a != null) dr += Random.NormalIntRange(a.DRMin(), a.DRMax());
		return dr;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (pane) return;
		Hero h = hero();
		//blindagem autônoma: o traje do Mestre leva menos dano
		int ba = h == null ? 0 : h.pointsInTalent(Talent.BLINDAGEM_AUTONOMA);
		if (ba > 0) dmg = Math.round(dmg * (1f - 0.1f * ba));
		if (dmg >= HP){
			int v = HP;
			if (v > 0 && sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(v));
			entrarPane();
			GLog.w(Messages.get(this, "pane"));
			return;
		}
		super.damage(dmg, src);
	}

	@Override
	public void die(Object cause) {
		//nunca é destruído de vez
		entrarPane();
	}

	@Override
	public boolean interact(Char c) {
		if (c == hero()){
			Piloto.Traje t = Piloto.traje(hero());
			if (t == null) return false;
			if (!Dungeon.level.adjacent(c.pos, pos)) return false;
			return t.embarcar(this);
		}
		return super.interact(c);
	}

	@Override
	public boolean canInteract(Char c) {
		return c == hero() && Dungeon.level.adjacent(pos, c.pos);
	}

	@Override
	public void beckon(int cell) {
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)){
			return super.doAttack(enemy);
		}
		//disparo do canhão
		spend(attackDelay());
		if (sprite != null && (sprite.visible || enemy.sprite.visible)){
			final Char alvo = enemy;
			sprite.zap(alvo.pos);
			Item seta = new Item(){
				{
					image = ItemSpriteSheet.SPIRIT_ARROW;
				}
			};
			((MissileSprite) sprite.parent.recycle(MissileSprite.class)).reset(sprite, alvo.pos, seta, new Callback() {
				@Override
				public void call() {
					attack(alvo);
					next();
				}
			});
			Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f));
			return false;
		} else {
			attack(enemy);
			return true;
		}
	}

	@Override
	public String name() {
		return Messages.get(this, pane ? "name_pane" : "name");
	}

	@Override
	public String description() {
		String d = Messages.get(this, "desc");
		if (pane) d += "\n\n" + Messages.get(this, "desc_pane", Math.round(100 * limitePane()));
		else if (autonomo()) d += "\n\n" + Messages.get(this, "desc_mestre");
		else if (sentinela() > 0) d += "\n\n" + Messages.get(this, "desc_sentinela");
		return d;
	}

	private static final String TIER = "tier";
	private static final String PANE = "pane";
	private static final String PARCIAL = "parcial";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
		bundle.put(PANE, pane);
		bundle.put(PARCIAL, parcial);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tier = bundle.getInt(TIER);
		pane = bundle.getBoolean(PANE);
		parcial = bundle.getFloat(PARCIAL);
		if (pane) alignment = Alignment.NEUTRAL;
	}

	//---------------------------------------------------------------- sprite

	public static final int FRAME_W = 20;
	public static final int FRAME_H = 20;
	public static final int QUADROS = 23;
	//quadros 21 e 22 de cada linha: o traje vazio e o traje em pane
	public static final int VAZIO = 21;
	public static final int EM_PANE = 22;

	public static class Sprite extends MobSprite {

		private int linha = -1;
		private boolean emPane = false;

		public Sprite(){
			super();
			texture(Assets.Sprites.PILOTO_TRAJE);
			montar(1, false);
		}

		private void montar(int tier, boolean pane){
			linha = tier;
			emPane = pane;
			TextureFilm film = new TextureFilm(texture, FRAME_W, FRAME_H);
			int base = tier * QUADROS;
			int f = base + (pane ? EM_PANE : VAZIO);

			idle = new Animation(1, true);
			idle.frames(film, f, f);
			run = new Animation(12, true);
			if (pane) run.frames(film, f);
			else run.frames(film, base + 2, base + 3, base + 4, base + 5, base + 6, base + 7);
			attack = new Animation(15, false);
			attack.frames(film, base + 13, base + 14, base + 15, base);
			zap = attack.clone();
			die = new Animation(1, false);
			die.frames(film, f);
			play(idle);
		}

		public void atualizar(TrajeExo t){
			montar(Math.max(0, Math.min(6, t.tier)), t.emPane());
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof TrajeExo) atualizar((TrajeExo) ch);
		}

		@Override
		public void idle() {
			super.idle();
		}
	}
}
