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

package com.shatteredpixel.shatteredpixeldungeon.items.hull;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TrajeExo;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

//Shattered Hull 0.9.5: Piloto de exoesqueleto, no lugar da Caçadora.
//O traje é a armadura equipada. Dentro dele, o piloto tem a defesa da armadura, 2 de força
//a mais e o canhão de pulso. A integridade do traje absorve o dano antes da vida.
public class Piloto {

	//os efeitos de plantas da Guardiã ficam desligados, porque o Mestre do Traje ocupa o lugar dela
	public static final boolean GUARDIA_ORIGINAL = false;

	public static final float FRACAO_INTEGRIDADE = 0.5f;
	public static final int INTEGRIDADE_POR_APRIMORAMENTO = 2; //0.9.7: eram 5; nos duelos simulados o Piloto vencia 60%, contra 23% do Fuzileiro
	public static final int FORCA_EXTRA = 2;
	public static final float VELOCIDADE_FORA = 1.5f;
	public static final float PANE_SAIDA = 0.25f;
	public static final float REGEN_DENTRO = 0.1f;   //1 ponto a cada 10 turnos, como a vida
	public static final float REGEN_PARADO = 0.3f;   //3 vezes mais rápido parado e vazio
	public static final float DANO_AUTONOMO = 0.75f;
	public static final float ESQUIVA_MESTRE = 1.1f;

	public static boolean ehPiloto(Char c){
		return c instanceof Hero && ((Hero) c).heroClass == HeroClass.HUNTRESS;
	}

	public static boolean partidaDoPiloto(){
		if (Dungeon.hero != null) return Dungeon.hero.heroClass == HeroClass.HUNTRESS;
		return GamesInProgress.selectedClass == HeroClass.HUNTRESS;
	}

	public static Traje traje(Hero h){
		if (h == null || h.heroClass != HeroClass.HUNTRESS) return null;
		Traje t = h.buff(Traje.class);
		if (t == null) t = Buff.affect(h, Traje.class);
		return t;
	}

	public static boolean dentro(Char c){
		if (!ehPiloto(c)) return false;
		Traje t = c.buff(Traje.class);
		return t == null || t.embarcado;
	}

	public static boolean fora(Char c){
		if (!ehPiloto(c)) return false;
		Traje t = c.buff(Traje.class);
		return t != null && !t.embarcado;
	}

	public static boolean mestre(Hero h){
		return h != null && h.heroClass == HeroClass.HUNTRESS && h.subClass == HeroSubClass.WARDEN;
	}

	public static TrajeExo trajeParado(){
		if (Dungeon.level == null) return null;
		//0.9.7: a barra do traje consulta isto a cada quadro, enquanto o jogo mexe na lista de
		//inimigos em outra thread. O traje fica guardado em parado, e a lista só é lida depois
		//de carregar uma partida.
		Hero h = Dungeon.hero;
		Traje tr = h == null ? null : h.buff(Traje.class);
		if (tr != null){
			if (tr.embarcado) return null;
			TrajeExo p = tr.parado;
			if (p != null) return p;
		}
		try {
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof TrajeExo){
					if (tr != null) tr.parado = (TrajeExo) m;
					return (TrajeExo) m;
				}
			}
		} catch (RuntimeException e){
			//a lista mudou durante a leitura: a próxima consulta resolve
		}
		return null;
	}

	public static int forcaExtra(Hero h){
		return ehPiloto(h) && dentro(h) ? FORCA_EXTRA : 0;
	}

	public static float fatorVelocidade(Hero h){
		if (!fora(h)) return 1f;
		float v = VELOCIDADE_FORA;
		//rato de duto: mais rápido dentro dos dutos
		if (ehDuto(h.pos) && h.pointsInTalent(Talent.RATO_DUTO) > 0) v *= 1.5f;
		return v;
	}

	//rato de duto com 2 pontos: as salas de manutenção aparecem no mapa
	static void mapearSalas(){
		if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel)) return;
		com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel) Dungeon.level;
		if (l.rooms() == null) return;
		for (com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room r : l.rooms()){
			if (r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SalaManutencao){
				for (com.watabou.utils.Point p : r.getPoints()){
					int c = l.pointToCell(p);
					if (c >= 0 && c < l.length()) l.mapped[c] = true;
				}
			}
		}
		for (int i = 0; i < l.length(); i++){
			if (l.map[i] == Terrain.DUTO) l.mapped[i] = true;
		}
		GameScene.updateFog();
	}

	public static float fatorEsquiva(Hero h){
		if (!fora(h) || !mestre(h)) return 1f;
		TrajeExo t = trajeParado();
		return t != null && !t.emPane() ? ESQUIVA_MESTRE : 1f;
	}

	//o modo do disparo especial do Artilheiro vem da arma no espaço de arma
	public static Weapon.Augment modoEspecial(Hero h, SpiritBow bow){
		if (h == null || h.heroClass != HeroClass.HUNTRESS) return bow.augment;
		int tier = 1;
		if (h.belongings.weapon instanceof MeleeWeapon) tier = ((MeleeWeapon) h.belongings.weapon).tier;
		if (tier <= 2) return Weapon.Augment.NONE;
		if (tier == 3) return Weapon.Augment.SPEED;
		return Weapon.Augment.DAMAGE;
	}

	//dutos: só o piloto fora do traje passa
	public static boolean[] passavel(Hero h){
		boolean[] p = Dungeon.level.passable;
		if (!fora(h)) return p;
		boolean[] r = null;
		int[] map = Dungeon.level.map;
		for (int i = 0; i < map.length; i++){
			if (map[i] == Terrain.DUTO){
				if (r == null) r = p.clone();
				r[i] = true;
			}
		}
		return r == null ? p : r;
	}

	static void moverSprite(Char c, int de, int para){
		if (c.sprite != null && c.sprite.parent != null) c.sprite.move(de, para);
	}

	public static boolean ehDuto(int cell){
		return Dungeon.level != null && cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.map[cell] == Terrain.DUTO;
	}

	//para trocar de setor pela escada, o piloto precisa estar no traje ou ao lado dele
	public static boolean podeTrocarSetor(Hero h){
		if (!fora(h)) return true;
		TrajeExo t = trajeParado();
		if (t == null) return true;
		if (Dungeon.level.adjacent(h.pos, t.pos)) return true;
		GLog.w(Messages.get(Piloto.class, "longe_escada"));
		return false;
	}

	//ao sair do setor por qualquer caminho, o traje vai junto
	public static void recolher(Hero h){
		Traje tr = h == null ? null : h.buff(Traje.class);
		if (tr == null || tr.embarcado) return;
		TrajeExo t = trajeParado();
		int v = 0;
		if (t != null){
			v = t.HP;
			Dungeon.level.mobs.remove(t);
			Actor.remove(t);
			if (t.sprite != null) t.sprite.killAndErase();
		}
		tr.embarcado = true;
		tr.parado = null;
		tr.trajeId = -1;
		tr.definir(v);
		if (h.sprite instanceof HeroSprite) ((HeroSprite) h.sprite).updateArmor();
	}

	//0.9.7: o piloto que volta depois de cair volta no traje, com pelo menos metade da integridade.
	//Com noTraje, ele vai até onde o traje está, que é sempre um lugar em que o traje cabe.
	public static void religar(Hero h, boolean noTraje){
		Traje tr = h == null ? null : h.buff(Traje.class);
		if (tr == null) return;
		TrajeExo t = tr.embarcado ? null : trajeParado();
		int cell = t == null ? -1 : t.pos;
		recolher(h);
		if (noTraje && cell != -1 && cell != h.pos){
			int old = h.pos;
			moverSprite(h, old, cell);
			h.move(cell);
			Dungeon.observe();
			GameScene.updateFog();
		}
		tr.ejetar = false;
		tr.definir(Math.max(tr.integ, Math.max(1, tr.max() / 2)));
		ActionIndicator.setAction(tr);
	}

	//depois de cada dano no herói: ejeção quando a integridade zera
	public static void depoisDoDano(Hero h){
		Traje t = h.buff(Traje.class);
		if (t == null || !t.ejetar) return;
		t.ejetar = false;
		if (!h.isAlive() || !t.embarcado) return;
		t.ejetarAgora();
	}

	//refeição de manutenção: comer recupera parte da integridade do traje
	public static void refeicao(Hero h){
		int p = h.pointsInTalent(Talent.REFEICAO_MANUTENCAO);
		if (p <= 0) return;
		Traje t = traje(h);
		if (t == null) return;
		int v = Math.max(1, Math.round(t.max() * (0.05f + 0.05f * p)));
		if (t.embarcado){
			t.definir(Math.min(t.max(), t.integ + v));
		} else {
			TrajeExo tr = trajeParado();
			if (tr != null) tr.HP = Math.min(tr.HT, tr.HP + v);
		}
		h.sprite.showStatus(CharSprite.POSITIVE, "+" + v);
	}

	//o modo sentinela e o Mestre do Traje usam o canhão de pulso guardado no traje
	public static SpiritBow canhao(Hero h){
		return h == null ? null : h.belongings.getItem(SpiritBow.class);
	}

	private static int celulaLivre(int de, boolean dutos){
		boolean[] p = Dungeon.level.passable.clone();
		if (dutos){
			for (int i = 0; i < p.length; i++) if (Dungeon.level.map[i] == Terrain.DUTO) p[i] = true;
		}
		for (int n : PathFinder.NEIGHBOURS8){
			int c = de + n;
			if (c >= 0 && c < p.length && p[c] && !Dungeon.level.pit[c] && Actor.findChar(c) == null) return c;
		}
		PathFinder.buildDistanceMap(de, p, 3);
		int melhor = -1;
		for (int c = 0; c < p.length; c++){
			if (c != de && PathFinder.distance[c] != Integer.MAX_VALUE && p[c]
					&& !Dungeon.level.pit[c] && Actor.findChar(c) == null){
				if (melhor == -1 || PathFinder.distance[c] < PathFinder.distance[melhor]) melhor = c;
			}
		}
		return melhor;
	}

	//---------------------------------------------------------------- o traje

	//a integridade é uma barra própria, abaixo da vida, e não um escudo.
	//Ela recebe o dano depois dos escudos e antes da vida, em Char.damage.
	public static int absorver(Char c, int dmg, Object src){
		if (dmg <= 0 || !(c instanceof Hero) || src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger) return dmg;
		Traje t = c.buff(Traje.class);
		if (t == null || !t.embarcado || t.integ <= 0) return dmg;
		int a = Math.min(t.integ, dmg);
		t.integ -= a;
		if (t.integ <= 0) t.ejetar = true;
		return dmg - a;
	}

	public static class Traje extends Buff implements ActionIndicator.Action {

		{
			type = buffType.NEUTRAL;
			revivePersists = true;
		}

		int integ = 0;

		public boolean embarcado = true;
		public int trajeId = -1;
		//o traje parado no setor; não é gravado, e se refaz pela lista do setor
		volatile TrajeExo parado = null;
		boolean ejetar = false;
		private boolean iniciado = false;
		private float parcial = 0;
		private float parcialVida = 0;
		private int setorMapeado = -1;

		public int max(){
			Hero h = (Hero) target;
			if (h == null) return 10;
			int v = Math.round(h.HT * FRACAO_INTEGRIDADE);
			Armor a = h.belongings.armor;
			if (a != null) v += INTEGRIDADE_POR_APRIMORAMENTO * Math.max(0, a.level());
			return Math.max(1, v);
		}

		public int integridade(){
			if (embarcado) return integ;
			TrajeExo t = trajeParado();
			return t == null ? 0 : t.HP;
		}

		public void definir(int v){
			integ = Math.max(0, v);
		}

		public void encher(){
			definir(max());
			iniciado = true;
		}


		@Override
		public boolean act() {
			Hero h = (Hero) target;
			if (!iniciado) encher();

			if (h.pointsInTalent(Talent.RATO_DUTO) >= 2 && setorMapeado != Dungeon.depth){
				setorMapeado = Dungeon.depth;
				mapearSalas();
			}

			if (embarcado){
				if (integ > max()) definir(max());
				if (integ < max() && Regeneration.regenOn()){
					parcial += REGEN_DENTRO;
					if (parcial >= 1){
						integ += (int) parcial;
						parcial -= (int) parcial;
					}
				}
				if (ActionIndicator.action == null) ActionIndicator.setAction(this);
			} else {
				if (parado != null && !Dungeon.level.mobs.contains(parado)) parado = null;
				TrajeExo t = trajeParado();
				if (t == null){
					//o traje sumiu do setor por algum motivo: volta para o piloto, para a partida não travar
					embarcado = true;
					definir(0);
					if (h.sprite instanceof HeroSprite) ((HeroSprite) h.sprite).updateArmor();
				} else {
					//ligação próxima: perto do traje, o piloto regenera mais rápido
					int lp = h.pointsInTalent(Talent.LIGACAO_PROXIMA);
					if (lp > 0 && Dungeon.level.distance(h.pos, t.pos) <= 2 && h.HP < h.HT && Regeneration.regenOn()){
						parcialVida += 0.025f * lp;
						if (parcialVida >= 1){
							h.HP = Math.min(h.HT, h.HP + (int) parcialVida);
							parcialVida -= (int) parcialVida;
						}
					}
				}
				if (mestre(h)){
					if (ActionIndicator.action == null) ActionIndicator.setAction(this);
				} else {
					ActionIndicator.clearAction(this);
				}
			}

			spend(TICK);
			return true;
		}

		//---- desembarque e embarque

		public float tempoTroca(){
			Hero h = (Hero) target;
			int p = h.pointsInTalent(Talent.SAIDA_RAPIDA);
			if (p >= 2) return 0f;
			if (p == 1) return 0.5f;
			return 1f;
		}

		public void desembarcar(int cell){
			Hero h = (Hero) target;
			int old = h.pos;

			TrajeExo t = new TrajeExo();
			t.HT = max();
			t.HP = Math.min(t.HT, integ);
			t.pos = old;
			t.tier = h.tier();

			parado = t;
			embarcado = false;
			definir(0);
			ActionIndicator.clearAction(this);

			moverSprite(h, old, cell);
			h.move(cell);
			GameScene.add(t);
			trajeId = t.id();
			if (h.sprite instanceof HeroSprite) ((HeroSprite) h.sprite).updateArmor();
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);

			Dungeon.observe();
			GameScene.updateFog();
			h.spendAndNext(tempoTroca());
		}

		public boolean embarcar(TrajeExo t){
			Hero h = (Hero) target;
			if (t.emPane()){
				GLog.w(Messages.get(Piloto.class, "pane_espera", Math.round(100f * t.HP / Math.max(1, t.HT)), Math.round(100 * t.limitePane())));
				return false;
			}
			int cell = t.pos;
			int old = h.pos;
			int v = t.HP;

			Dungeon.level.mobs.remove(t);
			Actor.remove(t);
			if (t.sprite != null) t.sprite.killAndErase();

			moverSprite(h, old, cell);
			h.move(cell);

			embarcado = true;
			parado = null;
			trajeId = -1;
			definir(Math.min(max(), v));
			if (h.sprite instanceof HeroSprite) ((HeroSprite) h.sprite).updateArmor();
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			ActionIndicator.setAction(this);

			Dungeon.observe();
			GameScene.updateFog();
			h.spend(tempoTroca());
			h.busy();
			return true;
		}

		void ejetarAgora(){
			Hero h = (Hero) target;
			int old = h.pos;
			int cell = celulaLivre(old, true);
			if (cell == -1) return; //sem espaço: o piloto continua no traje sem integridade

			TrajeExo t = new TrajeExo();
			t.HT = max();
			t.HP = 0;
			t.pos = old;
			t.tier = h.tier();
			t.entrarPane();

			parado = t;
			embarcado = false;
			definir(0);
			ActionIndicator.clearAction(this);

			if (h.sprite != null && h.sprite.parent != null) h.sprite.interruptMotion();
			moverSprite(h, old, cell);
			h.move(cell);
			GameScene.add(t);
			trajeId = t.id();
			if (h.sprite instanceof HeroSprite) ((HeroSprite) h.sprite).updateArmor();

			GLog.n(Messages.get(Piloto.class, "ejetado"));
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			h.sprite.showStatus(CharSprite.WARNING, Messages.get(Piloto.class, "ejecao"));

			//ejeção controlada: camuflagem por 1 ou 2 turnos
			int ec = h.pointsInTalent(Talent.EJECAO_CONTROLADA);
			if (ec > 0) Buff.affect(h, Invisibility.class, ec);

			Dungeon.observe();
			GameScene.updateFog();
		}

		//---- botão de ação

		@Override
		public String actionName() {
			return Messages.get(Piloto.class, embarcado ? "acao_desembarcar" : "acao_ordens");
		}

		@Override
		public int actionIcon() {
			return embarcado ? HeroIcon.DESEMBARCAR : HeroIcon.ORDENS_TRAJE;
		}

		@Override
		public int indicatorColor() {
			return 0x3A4A2E;
		}

		@Override
		public void doAction() {
			Hero h = (Hero) target;
			if (h == null || !h.ready) return;
			if (embarcado){
				GameScene.selectCell(seletorDesembarque);
			} else if (mestre(h)){
				GameScene.selectCell(seletorOrdens);
			}
		}

		private final CellSelector.Listener seletorDesembarque = new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				Hero h = (Hero) target;
				if (!embarcado || !h.ready) return;
				if (!Dungeon.level.adjacent(h.pos, cell)
						|| !(Dungeon.level.passable[cell] || Dungeon.level.map[cell] == Terrain.DUTO)
						|| Dungeon.level.pit[cell]
						|| Actor.findChar(cell) != null){
					GLog.w(Messages.get(Piloto.class, "sem_lugar"));
					return;
				}
				if (h.rooted || h.paralysed > 0){
					GLog.w(Messages.get(Piloto.class, "preso"));
					return;
				}
				desembarcar(cell);
			}

			@Override
			public String prompt() {
				return Messages.get(Piloto.class, "prompt_desembarque");
			}
		};

		private final CellSelector.Listener seletorOrdens = new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				Hero h = (Hero) target;
				TrajeExo t = trajeParado();
				if (t == null || embarcado) return;
				if (cell == t.pos){
					transferir(t);
					return;
				}
				if (t.emPane()){
					GLog.w(Messages.get(Piloto.class, "pane_ordem"));
					return;
				}
				t.directTocell(cell);
				Char ch = Actor.findChar(cell);
				if (ch == h)                                        GLog.i(Messages.get(Piloto.class, "ordem_seguir"));
				else if (ch != null && ch.alignment == Char.Alignment.ENEMY) GLog.i(Messages.get(Piloto.class, "ordem_atacar"));
				else                                                GLog.i(Messages.get(Piloto.class, "ordem_ficar"));
			}

			@Override
			public String prompt() {
				return Messages.get(Piloto.class, "prompt_ordens");
			}
		};

		//transferência: troca de lugar com o traje
		private void transferir(TrajeExo t){
			Hero h = (Hero) target;
			int p = h.pointsInTalent(Talent.TRANSFERENCIA);
			if (p <= 0){
				GLog.w(Messages.get(Piloto.class, "sem_transferencia"));
				return;
			}
			if (h.buff(TransferenciaEspera.class) != null){
				GLog.w(Messages.get(Piloto.class, "transferencia_espera"));
				return;
			}
			int alcance = 2 + 2 * p;
			if (Dungeon.level.distance(h.pos, t.pos) > alcance){
				GLog.w(Messages.get(Piloto.class, "transferencia_longe", alcance));
				return;
			}
			if (Dungeon.level.map[h.pos] == Terrain.DUTO){
				GLog.w(Messages.get(Piloto.class, "transferencia_duto"));
				return;
			}
			int a = h.pos, b = t.pos;
			h.pos = b;
			t.pos = a;
			com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(h, b);
			com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(t, a);
			Buff.affect(h, TransferenciaEspera.class, 50f);
			Dungeon.observe();
			GameScene.updateFog();
			h.spendAndNext(1f);
		}

		//---- indicador

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon) {
			if (embarcado) icon.hardlight(0.6f, 0.8f, 0.4f);
			else icon.hardlight(0.5f, 0.5f, 0.5f);
		}

		@Override
		public float iconFadePercent() {
			int m = max();
			return m <= 0 ? 0 : 1f - Math.min(1f, integridade() / (float) m);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(integridade());
		}

		@Override
		public String name() {
			return Messages.get(Piloto.class, embarcado ? "traje_nome" : "traje_nome_fora");
		}

		@Override
		public String desc() {
			String d = Messages.get(Piloto.class, "traje_desc", integridade(), max());
			if (!embarcado){
				TrajeExo t = trajeParado();
				d += "\n\n" + Messages.get(Piloto.class, t != null && t.emPane() ? "traje_desc_pane" : "traje_desc_fora");
			}
			return d;
		}

		private static final String EMBARCADO = "embarcado";
		private static final String TRAJE_ID = "traje_id";
		private static final String INICIADO = "iniciado";
		private static final String PARCIAL = "parcial";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(EMBARCADO, embarcado);
			bundle.put(TRAJE_ID, trajeId);
			bundle.put(INICIADO, iniciado);
			bundle.put(PARCIAL, parcial);
			bundle.put("integridade", integ);
			bundle.put("setor_mapeado", setorMapeado);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			embarcado = bundle.getBoolean(EMBARCADO);
			trajeId = bundle.getInt(TRAJE_ID);
			iniciado = bundle.getBoolean(INICIADO);
			parcial = bundle.getFloat(PARCIAL);
			integ = bundle.getInt("integridade");
			setorMapeado = bundle.contains("setor_mapeado") ? bundle.getInt("setor_mapeado") : -1;
		}
	}

	public static class TransferenciaEspera extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, visualcooldown() / 50f);
		}
	}
}
