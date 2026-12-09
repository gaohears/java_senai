package rpg;
public class Personagem {
    // Atributos
    String nome;
    int vida;
    int vidaMaxima;
    int ataque;
    boolean defendendo;

    // Construtor
    public Personagem(String nome, int vida, int ataque) {
        this.nome = nome;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.ataque = ataque;
    }

    public void atacar(Personagem alvo) {
        System.out.println(nome + " ataca " + alvo.nome + "!");
        alvo.receberDano(this.ataque);
    }

    public void defender() {
        defendendo = true;
        curar(5);
        System.out.println(nome + " se prepara para defender e curou 5 de vida!");
    }

    public void curar(int quantidade) {
        vida += quantidade;
        if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    public void receberDano(int dano) {
        if (defendendo) {
            dano = (dano/2);
            System.out.println("A defesa reduziu o dano pela metade!");
            defendendo = false;
        }

        vida -= dano;

        if (vida < 0) {
            vida = 0;
        }
        System.out.println(nome + " recebeu " + dano + " de dano. Vida restante: " + vida + "/" + vidaMaxima);
    }

    public boolean estaVivo() {
        return vida > 0;
    }
}
