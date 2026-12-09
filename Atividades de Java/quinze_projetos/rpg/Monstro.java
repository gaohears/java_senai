package rpg;
import java.util.Random;

public class Monstro extends Personagem {
    
    public Monstro(String nome, int vida, int ataque) {
        super(nome, vida, ataque);
    }

    public void agir(Personagem alvo) {
        Random sorteio = new Random();
        int numero = sorteio.nextInt(10);
        if (numero < 7) {
            atacar(alvo);
        }
        else {
            defender();
        }
    }
}