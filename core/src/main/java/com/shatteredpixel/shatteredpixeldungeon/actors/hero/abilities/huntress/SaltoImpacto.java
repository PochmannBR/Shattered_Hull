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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.hull.Piloto;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Shattered Hull 0.9.5: salto de impacto do Piloto, com base no salto heroico do Fuzileiro.
//O traje salta até 5 quadrados e cai ferindo e empurrando quem estiver em volta.
public class SaltoImpacto extends ArmorAbility {

	public static final int ALCANCE = 5;

	{
		baseChargeUse = 35f;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public float chargeUse( Hero hero ) {
		//salto duplo: o segundo salto logo depois não gasta carga
		if (hero.buff(SegundoSalto.class) != null){
			return 0;
		}
		return super.chargeUse(hero);
	}

	@Override
	public void activate( ClassArmor armor, Hero hero, Integer target ) {
		if (target == null) return;

		if (Piloto.fora(hero)){
			GLog.w(Messages.get(Piloto.class, "habilidade_no_traje"));
			return;
		}

		if (hero.rooted){
			PixelScene.shake( 1, 1f );
			return;
		}

		Ballistica route = new Ballistica(hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
		int fim = Math.min(route.dist, ALCANCE);
		int cell = route.path.get(fim);

		int backTrace = fim-1;
		while (Actor.findChar( cell ) != null && cell != hero.pos && backTrace >= 0) {
			cell = route.path.get(backTrace);
			backTrace--;
		}

		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();

		final boolean eraSegundo = hero.buff(SegundoSalto.class) != null;
		final int dest = cell;
		hero.busy();
		hero.sprite.jump(hero.pos, cell, new Callback() {
			@Override
			public void call() {
				hero.move(dest);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();

				int qp = hero.pointsInTalent(Talent.QUEDA_PESADA);
				int oc = hero.pointsInTalent(Talent.ONDA_CHOQUE);
				for (int i : PathFinder.NEIGHBOURS8) {
					Char mob = Actor.findChar(hero.pos + i);
					if (mob != null && mob != hero && mob.alignment != Char.Alignment.ALLY
							&& mob.alignment != Char.Alignment.NEUTRAL) {
						int damage = Hero.heroDamageIntRange(1 + qp, 4 + 4*qp);
						damage += Math.round(hero.drRoll()*(0.25f + 0.25f*qp));
						damage -= mob.drRoll();
						if (damage > 0) mob.damage(damage, hero);

						if (mob.isAlive() && mob.pos == hero.pos + i){
							Ballistica trajectory = new Ballistica(mob.pos, mob.pos + i, Ballistica.MAGIC_BOLT);
							WandOfBlastWave.throwChar(mob, trajectory, 1 + oc, true, true, SaltoImpacto.this);
							if (Random.Int(4) < oc){
								Buff.prolong(mob, Cripple.class, 3f);
							}
						}
					}
				}

				WandOfBlastWave.BlastWave.blast(dest);
				PixelScene.shake(2, 0.5f);

				Invisibility.dispel();
				hero.spendAndNext(Actor.TICK);

				if (eraSegundo){
					if (hero.buff(SegundoSalto.class) != null) hero.buff(SegundoSalto.class).detach();
				} else if (hero.hasTalent(Talent.SALTO_DUPLO)) {
					Buff.affect(hero, SegundoSalto.class, 1 + hero.pointsInTalent(Talent.SALTO_DUPLO));
				}
			}
		});
	}

	public static class SegundoSalto extends FlavourBuff{};

	@Override
	public int icon() {
		return HeroIcon.SPIRIT_HAWK;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.QUEDA_PESADA, Talent.ONDA_CHOQUE, Talent.SALTO_DUPLO, Talent.HEROIC_ENERGY};
	}
}
