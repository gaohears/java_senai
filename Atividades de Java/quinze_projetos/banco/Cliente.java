package banco;

// ENCAPSULAMENTO: os atributos são private, só a própria classe mexe neles.
// Quem está de fora só consegue LER pelos getters.
public class Cliente {
    private String nome;
    private String cpf;

    public Cliente(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }
}
