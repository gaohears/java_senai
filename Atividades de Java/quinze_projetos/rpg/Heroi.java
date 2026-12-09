package rpg;

public class Heroi extends Personagem {
    int pocoes;

    public  Heroi(String nome, int vida, int ataque) {
        super(nome, vida, ataque);
        pocoes = 3;
    }

    public void usarPocao() {
        if (pocoes > 0) {
            curar(30);
            pocoes -= 1;
            System.out.println(nome + " bebeu uma poção! Vida: " + vida + "/" + vidaMaxima + " | Poções restantes: " + pocoes);
        }
        else {
            System.out.println("Você não tem mais poções.");
        }
    }

    public void usarHabilidade(Personagem alvo) {
        System.out.println(nome + " não tem habilidade especial.");
    }
}    