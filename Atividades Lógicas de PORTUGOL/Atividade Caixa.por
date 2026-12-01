programa {
  funcao inicio() {
    real saldo = 1000.0
    real valor

    escreva("Bem-vindo ao Caixa Eletrônico!\n")

    faca {
      escreva("\nSaldo atual: R$ ", saldo, "\n")
      escreva("Digite o valor do saque (0 para sair): ")
      leia(valor)

      se (valor == 0) {
        escreva("Saindo...\n")
      }
      senao se (valor < 0) {
        escreva("Valor inválido! Digite um valor positivo.\n")
      }
      senao se (valor > saldo) {
        escreva("Saldo insuficiente! Tente um valor menor.\n")
      }
      senao {
        saldo = saldo - valor
        escreva("Saque realizado com sucesso!\n")
      }
    } enquanto (valor != 0 e saldo > 0)

    escreva("\n===== FIM DA OPERAÇÃO =====\n")
    escreva("Saldo restante: R$ ", saldo, "\n")
  }
}