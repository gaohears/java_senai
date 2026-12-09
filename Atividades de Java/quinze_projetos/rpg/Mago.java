package rpg;

public class Mago extends Heroi {
    int mana;

    public Mago(String nome) {
        super(nome, 80, 10);
        mana = 50;
    }

    @Override
    public void usarHabilidade(Personagem alvo) {
        if (mana >= 20) {
            mana -= 20;
            System.out.println(nome + " lança uma BOLA DE FOGO! (Mana restante: " + mana + ")");
            alvo.receberDano(30);
        }
        else {
            System.out.println("Mana insuficiente! Você perdeu a vez.");
        }
    }
}
