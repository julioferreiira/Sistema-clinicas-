# API Standards

## Base URL

/api/v1

---

# Resposta de sucesso

{
  "success": true,
  "message": "Operação realizada com sucesso",
  "data": {}
}

---

# Resposta de erro

{
  "success": false,
  "message": "Erro de validação",
  "errors": []
}

---

# Convenções

GET
POST
PUT
DELETE

Utilizar DTOs para entrada e saída.

Nunca retornar Entities diretamente.