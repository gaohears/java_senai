package rpg;

public class Guerreiro extends Heroi {
    boolean cooldown;
    public Guerreiro(String nome) {
        super(nome, 120, 15);
    }

    @Override
    public void usarHabilidade(Personagem alvo) {
        if (cooldown) {
            System.out.println("Você já usou o Golpe Furioso");
        }
        else {
            System.out.println(nome + " usa GOLPE FURIOSO em " + alvo.nome + "!");
            alvo.receberDano(ataque * 2);
            cooldown = true;
        }
    }
}
