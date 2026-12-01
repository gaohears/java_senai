programa {
  funcao inicio() {
    inteiro quantidade, idade, i
    inteiro totalMeia = 0, totalInteira = 0
    real valorTotal = 0.0

    escreva("Quantos ingressos deseja comprar? ")
    leia(quantidade)

    para (i = 1; i <= quantidade; i++) {
      escreva("Digite a idade do comprador do ingresso ", i, ": ")
      leia(idade)

      se (idade < 12 ou idade >= 60) {
        totalMeia++
        valorTotal = valorTotal + 15.0
        escreva("  -> Meia-entrada (R$ 15,00)\n")
      }
      senao {
        totalInteira++
        valorTotal = valorTotal + 30.0
        escreva("  -> Inteira (R$ 30,00)\n")
      }
    }

    escreva("\n===== RESUMO DA COMPRA =====\n")
    escreva("Ingressos de meia: ", totalMeia, "\n")
    escreva("Ingressos inteiros: ", totalInteira, "\n")
    escreva("Valor total arrecadado: R$ ", valorTotal, "\n")
  }
}