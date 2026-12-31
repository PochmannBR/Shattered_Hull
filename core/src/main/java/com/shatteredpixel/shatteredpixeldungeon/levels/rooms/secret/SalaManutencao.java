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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Random;

//Shattered Hull 0.9.5: sala de manutenção, fechada, que só se alcança pelo duto.
//Só aparece nas partidas do Piloto, fora dos setores dos chefes.
public class SalaManutencao extends SecretRoom {

	public static final float CHANCE = 0.6f;

	@Override
	public int minWidth() {
		return 4;
	}

	@Override
	public int minHeight() {
		return 4;
	}

	@Override
	public int maxWidth() {
		return 5;
	}

	@Override
	public int maxHeight() {
		return 5;
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY_SP);

		int itens = 1 + (Random.Int(3) == 0 ? 1 : 0);
		for (int i = 0; i < itens; i++){
			Item it = Generator.random(Random.oneOf(
					Generator.Category.POTION,
					Generator.Category.SCROLL,
					Generator.Category.STONE,
					Generator.Category.MISSILE,
					Generator.Category.FOOD));
			soltar(level, it);
		}
		soltar(level, new Gold().quantity(Random.IntRange(15, 30) * (1 + Dungeon.depth / 5)));

		entrance().set(Door.Type.DUTO);
	}

	private void soltar(Level level, Item it){
		if (it == null) return;
		int pos;
		int tentativas = 0;
		do {
			pos = level.pointToCell(random());
		} while ((level.map[pos] != Terrain.EMPTY_SP || level.heaps.get(pos) != null) && ++tentativas < 50);
		level.drop(it, pos);
	}
}
