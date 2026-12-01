programa {
  funcao vazio listar(cadeia placas[], cadeia modelos[]) {
    para (inteiro i = 0; i < 20; i++) {
      se (placas[i] != "") {
        escreva("Vaga ", i + 1, ": ", placas[i], " - ", modelos[i], "\n")
      }
    }
  }

  funcao inicio() {
    cadeia placas[20]
    cadeia modelos[20]
    cadeia placa, modelo
    inteiro opcao, i, pos, qtd = 0
    logico achou

    para (i = 0; i < 20; i++) {
      placas[i] = ""
      modelos[i] = ""
    }

    faca {
      escreva("\n=== PÁTIO DE VIATURAS ===\n")
      escreva("1 - Registrar entrada\n")
      escreva("2 - Registrar saída\n")
      escreva("3 - Quantidade no posto\n")
      escreva("4 - Listar viaturas\n")
      escreva("0 - Sair\n")
      escreva("Opção: ")
      leia(opcao)

      escolha (opcao) {
        caso 1:
          se (qtd == 20) {
            escreva("Pátio lotado!\n")
          } senao {
            escreva("Placa: ")
            leia(placa)
            achou = falso
            pos = -1
            para (i = 0; i < 20; i++) {
              se (placas[i] == placa) {
                achou = verdadeiro
              }
              se (placas[i] == "" e pos == -1) {
                pos = i
              }
            }
            se (achou) {
              escreva("Viatura já está no pátio!\n")
            } senao {
              escreva("Modelo: ")
              leia(modelo)
              placas[pos] = placa
              modelos[pos] = modelo
              qtd++
              escreva("Entrada registrada na vaga ", pos + 1, "\n")
            }
          }
          pare
        caso 2:
          se (qtd == 0) {
            escreva("Nenhuma viatura no pátio!\n")
          } senao {
            escreva("\nViaturas no pátio:\n")
            listar(placas, modelos)
            escreva("Placa que está saindo: ")
            leia(placa)
            pos = -1
            para (i = 0; i < 20; i++) {
              se (placas[i] == placa) {
                pos = i
              }
            }
            se (pos == -1) {
              escreva("Viatura não encontrada!\n")
            } senao {
              placas[pos] = ""
              modelos[pos] = ""
              qtd--
              escreva("Saída registrada. Vaga ", pos + 1, " liberada.\n")
            }
          }
          pare
        caso 3:
          escreva("Viaturas no posto: ", qtd, " de 20\n")
          escreva("Vagas livres: ", 20 - qtd, "\n")
          pare
        caso 4:
          listar(placas, modelos)
          pare
        caso 0:
          escreva("Encerrando...\n")
          pare
        caso contrario:
          escreva("Opção inválida!\n")
      }
    } enquanto (opcao != 0)
  }
}
