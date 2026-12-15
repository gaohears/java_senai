package br.senai.mercadinho.modelo;

// ENUM: lista fechada de valores. Cada usuário tem um papel.
// ADMIN: pode tudo (cadastrar, editar, excluir, criar usuários).
// FUNCIONARIO: consulta e movimenta estoque, mas não altera cadastros.
public enum Papel {
    ADMIN,
    FUNCIONARIO
}
