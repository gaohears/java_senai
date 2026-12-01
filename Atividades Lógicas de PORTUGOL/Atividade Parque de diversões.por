programa {
  funcao inicio() {
    real altura
    inteiro idade

    escreva("Digite a altura do visitante (em metros): ")
    leia(altura)
    escreva("Digite a idade do visitante: ")
    leia(idade)

    se (altura >= 1.40 e idade >= 12) {
      escreva("Acesso Permitido! Divirta-se!\n")
    }
    senao se (altura < 1.40 e idade < 12) {
      escreva("Negado: Altura e idade abaixo do limite.\n")
    }
    senao se (altura < 1.40) {
      escreva("Negado: Altura insuficiente.\n")
    }
    senao {
      escreva("Negado: Idade mínima não atingida.\n")
    }
  }
}