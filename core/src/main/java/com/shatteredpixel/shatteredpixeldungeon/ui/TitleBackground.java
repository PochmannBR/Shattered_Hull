/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Shattered Hull
 * Copyright (C) 2026 Pablo Pochmann / Insane Goblin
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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Shattered Hull: a Vigília-7 partida em duas na órbita do planeta, com os destroços
//caindo e queimando na atmosfera. O estado é estático, em frações da tela, para a
//cena continuar de onde estava quando o jogador troca de menu ou gira o aparelho.
public class TitleBackground extends Component {

	private static final int DESTROCOS = 16;
	private static final int CHAMAS = 14;

	private static final float ATMOSFERA = 0.70f;

	private static float tempo = 0;
	private static ArrayList<Destroco> destrocos;

	private static class Destroco {
		float u, v;     //posição, em frações da largura e da altura
		float vu, vv;   //velocidade por segundo
		float tam, ang, giro;
		int quadro;
		boolean perto;
	}

	private boolean paisagem;
	private float escala, escalaNave;
	private float quebraX, quebraY;
	private float inclinacao;

	private Image proa, popa, clarao, estouro;
	private Image[] pecas, rastros, brasas, chamas;
	private float estouroT = 0, estouroX, estouroY;
	private float[] chamaX, chamaY, chamaA;

	public static void reset(){
		destrocos = null;
	}

	public TitleBackground(int width, int height){
		super();
		x = y = 0;
		this.width = width;
		this.height = height;
		montar();
	}

	private static Image luz( int l, int t, int w, int h ){
		Image i = new Image(Assets.Splashes.Title.LUZES){
			@Override
			public void draw() {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			}
		};
		i.frame(l, t, w, h);
		i.origin.set(w/2f, h/2f);
		return i;
	}

	private static void centro( Image i, float cx, float cy ){
		i.x = cx - i.origin.x;
		i.y = cy - i.origin.y;
	}

	private void montar(){
		paisagem = width > height;
		escala = paisagem ? height/450f : height/800f;

		for (float px = 0; px < width; px += 512*escala){
			for (float py = 0; py < height; py += 512*escala){
				Image ceu = new Image(Assets.Splashes.Title.ESPACO);
				ceu.scale.set(escala);
				ceu.x = px;
				ceu.y = py;
				add(ceu);
			}
		}

		Image planeta = new Image(Assets.Splashes.Title.PLANETA);
		float ep = Math.max(width*1.25f/planeta.width, (height*(1-ATMOSFERA) + 8)/(planeta.height-64f));
		planeta.scale.set(ep);
		planeta.x = (width - planeta.width())/2f;
		//o horizonte fica 64 linhas abaixo do topo da imagem
		planeta.y = height*ATMOSFERA - 64*ep;
		add(planeta);

		escalaNave = (paisagem ? 1.04f : 2f) * width / 1024f;
		inclinacao = paisagem ? -5 : -24;
		quebraX = width*(paisagem ? 0.53f : 0.5f);
		quebraY = height*(paisagem ? 0.34f : 0.27f);

		if (destrocos == null){
			destrocos = new ArrayList<>();
			for (int i = 0; i < DESTROCOS; i++){
				Destroco d = new Destroco();
				nascer(d, i < 2);
				//a cena já começa com destroços espalhados pelo caminho
				float t = Random.Float(d.perto ? 6 : 16);
				d.u += d.vu*t;
				d.v += d.vv*t;
				destrocos.add(d);
			}
		}

		pecas = new Image[DESTROCOS];
		rastros = new Image[DESTROCOS];
		brasas = new Image[DESTROCOS];
		for (int i = 2; i < DESTROCOS; i++) criarPeca(i);

		//a popa e a proa giram em torno do ponto em que o casco se partiu
		popa = new Image(Assets.Splashes.Title.NAVE);
		popa.frame(0, 256, 512, 256);
		popa.origin.set(48, 165);
		popa.scale.set(escalaNave);
		add(popa);

		proa = new Image(Assets.Splashes.Title.NAVE);
		proa.frame(0, 0, 640, 256);
		proa.origin.set(560, 165);
		proa.scale.set(escalaNave);
		add(proa);

		clarao = luz(0, 0, 128, 128);
		add(clarao);

		chamas = new Image[CHAMAS];
		chamaX = new float[CHAMAS];
		chamaY = new float[CHAMAS];
		chamaA = new float[CHAMAS];
		for (int i = 0; i < CHAMAS; i++){
			chamas[i] = luz(128, 64, 64, 64);
			sortearChama(i);
			add(chamas[i]);
		}

		estouro = luz(0, 0, 128, 128);
		estouro.am = 0;
		add(estouro);

		//os dois pedaços mais próximos passam na frente de tudo
		for (int i = 0; i < 2; i++) criarPeca(i);

		atualizar();
	}

	private void criarPeca( int i ){
		rastros[i] = luz(128, 0, 128, 32);
		rastros[i].origin.set(122, 16);
		add(rastros[i]);
		pecas[i] = new Image(Assets.Splashes.Title.DESTROCOS);
		pecas[i].origin.set(64, 64);
		quadro(i);
		add(pecas[i]);
		brasas[i] = luz(0, 0, 128, 128);
		add(brasas[i]);
	}

	private void quadro( int i ){
		int q = destrocos.get(i).quadro;
		pecas[i].frame((q%4)*128, (q/4)*128, 128, 128);
	}

	private void sortearChama( int i ){
		chamaX[i] = Random.Float(-34, 34);
		chamaY[i] = Random.Float(-70, 52);
		chamaA[i] = Random.Float(360);
	}

	private void nascer( Destroco d, boolean perto ){
		d.perto = perto;
		d.quadro = Random.Int(8);
		d.ang = Random.Float(360);
		if (perto){
			d.u = Random.Int(2) == 0 ? Random.Float(-0.05f, 0.22f) : Random.Float(0.78f, 1.05f);
			d.v = Random.Float(-0.7f, -0.25f);
			d.vu = Random.Float(-0.012f, 0.012f);
			d.vv = Random.Float(0.07f, 0.11f);
			d.tam = Random.Float(0.9f, 1.3f);
			d.giro = Random.Float(-22, 22);
		} else {
			float cx = quebraX/width, cy = quebraY/height;
			d.u = cx + Random.Float(-0.09f, 0.09f);
			d.v = cy + Random.Float(-0.04f, 0.08f);
			d.vu = (d.u - cx)*Random.Float(0.25f, 0.6f) + Random.Float(-0.012f, 0.012f);
			d.vv = Random.Float(0.018f, 0.045f);
			d.tam = Random.Float(0.22f, 0.6f);
			d.giro = Random.Float(-60, 60);
		}
	}

	@Override
	public synchronized void update() {
		super.update();
		float dt = Math.min(Game.elapsed, 0.1f);
		tempo += dt;

		for (int i = 0; i < DESTROCOS; i++){
			Destroco d = destrocos.get(i);
			d.u += d.vu*dt;
			d.v += d.vv*dt;
			d.vv += 0.0025f*dt;
			d.ang += d.giro*dt;
			if (d.v > (d.perto ? 1.3f : 0.97f) || d.u < -0.3f || d.u > 1.3f){
				nascer(d, d.perto);
				quadro(i);
			}
		}

		estouroT -= dt;
		if (estouroT <= 0){
			estouroT = Random.Float(1.6f, 4.2f);
			estouroX = Random.Float(-330, 330);
			estouroY = Random.Float(-22, 40);
		}
		atualizar();
	}

	private void atualizar(){
		float balanco = (float)Math.sin(tempo*0.23f);
		float abre = (10 + 5*balanco)*escalaNave;

		proa.angle = inclinacao - 5 - 1.2f*balanco;
		centro(proa, quebraX - abre, quebraY + 0.5f*abre);
		popa.angle = inclinacao + 9 + 1.5f*balanco;
		centro(popa, quebraX + abre, quebraY - 0.2f*abre);

		//o clarão treme como fogo, sem piscar forte
		float treme = 0.5f + 0.09f*(float)Math.sin(tempo*7.3f) + 0.06f*(float)Math.sin(tempo*12.1f + 1);
		clarao.scale.set(4.1f*escalaNave*(0.94f + 0.12f*treme));
		clarao.hardlight(1f, 0.5f, 0.17f);
		clarao.am = treme;
		centro(clarao, quebraX, quebraY);

		for (int i = 0; i < CHAMAS; i++){
			float vida = tempo*0.62f + i/(float)CHAMAS;
			float antes = vida - 0.62f*Math.min(Game.elapsed, 0.1f);
			if ((int)vida != (int)antes) sortearChama(i);
			vida -= (int)vida;
			Image c = chamas[i];
			c.scale.set((0.35f + 1.15f*vida)*escalaNave);
			c.angle = chamaA[i] + 40*vida;
			c.hardlight(1f, 0.85f - 0.55f*vida, 0.5f - 0.45f*vida);
			c.am = 0.62f*(1 - vida)*Math.min(1, vida*8);
			centro(c, quebraX + chamaX[i]*escalaNave*(1 + 0.5f*vida), quebraY + (chamaY[i] - 26*vida)*escalaNave);
		}

		//explosões menores ao longo do casco
		float e = Math.min(1, Math.max(0, estouroT)/1.2f);
		estouro.am = estouroT < 1.2f ? 0.75f*e*Math.min(1, (1.2f - estouroT)*9) : 0;
		estouro.scale.set((0.5f + 0.9f*(1 - e))*escalaNave);
		estouro.hardlight(1f, 0.72f, 0.36f);
		double rad = Math.toRadians(estouroX < 0 ? proa.angle : popa.angle);
		centro(estouro,
				quebraX + escalaNave*(float)(estouroX*Math.cos(rad) - estouroY*Math.sin(rad)),
				quebraY + escalaNave*(float)(estouroX*Math.sin(rad) + estouroY*Math.cos(rad)));

		for (int i = 0; i < DESTROCOS; i++){
			Destroco d = destrocos.get(i);
			float cx = d.u*width, cy = d.v*height;
			Image p = pecas[i];
			p.angle = d.ang;

			//quem vai para o planeta diminui com a distância e queima ao entrar na atmosfera
			float queima = d.perto ? 0 : Math.max(0, Math.min(1, (d.v - ATMOSFERA + 0.07f)/0.1f));
			float some = d.perto ? 1 : Math.max(0, Math.min(1, (0.97f - d.v)/0.08f));
			float longe = d.perto ? 1 : 1 - 0.55f*Math.max(0, Math.min(1, (d.v - 0.3f)/0.6f));
			float t = d.tam*longe*(paisagem ? 1f : 1.15f)*escala;
			p.scale.set(t);
			if (d.perto) p.brightness(0.55f);
			p.am = some;
			centro(p, cx, cy);

			Image r = rastros[i];
			r.am = 0.85f*queima*some;
			r.angle = (float)Math.toDegrees(Math.atan2(d.vv*height, d.vu*width));
			r.scale.set(1.5f*t*(0.6f + 0.9f*queima), 1.7f*t);
			r.hardlight(1f, 0.62f, 0.26f);
			centro(r, cx, cy);

			Image b = brasas[i];
			b.am = 0.7f*queima*some;
			b.scale.set(0.95f*t);
			b.hardlight(1f, 0.55f, 0.2f);
			centro(b, cx, cy);
		}
	}

}
