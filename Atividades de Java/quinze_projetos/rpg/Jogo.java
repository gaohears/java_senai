package rpg;
import java.util.Scanner;

public class Jogo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Digite o nome do seu herói:\n");
        String nome = scanner.next();
        System.out.println("Selecione sua classe:\n[1] Guerreiro\n[2] Mago\n");
        int classe = scanner.nextInt();
        Heroi heroi;

        if (classe == 1) {
            heroi = new Guerreiro(nome);
        }
        else {
            heroi = new Mago(nome);
        }

        Monstro inimigo = new Monstro("Goblin", 50, 8);
        int turno = 1;
        while (heroi.estaVivo() && inimigo.estaVivo()) {
            System.out.println("--- Turno " + turno + " ---");
            System.out.println(heroi.nome + " | " + "Vida: " + heroi.vida + "/" + heroi.vidaMaxima + " | " + "Poções: " + heroi.pocoes);
            System.out.println(inimigo.nome + " | " + "Vida: " + inimigo.vida + "/" + inimigo.vidaMaxima);
            System.out.println("Escolha sua ação:\n[1] Atacar\n[2] Defender\n[3] Usar poção\n[4] Habilidade especial");
            int escolha = scanner.nextInt();

            if (escolha == 1) {
                heroi.atacar(inimigo);
            }
            else if (escolha == 2) {
                heroi.defender();
            }
            else if (escolha == 3) {
                heroi.usarPocao();
            }
            else if (escolha == 4) {
                heroi.usarHabilidade(inimigo);
            }
            else {
                System.out.println("Opção inválida. Você perdeu a vez.");
            }

            if (inimigo.estaVivo()) {
                inimigo.agir(heroi);
            }
            turno++;
        }
        if (heroi.estaVivo()) {
            System.out.println("Você venceu!");
        }
        else {
            System.out.println("Você foi derrotado!");
        }
    }
}
