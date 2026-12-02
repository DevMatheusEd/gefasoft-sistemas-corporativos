# Configuração de Segurança do Sistema
Este documento define os perfis de usuário, suas permissões de acesso e as regras de negócio da plataforma.

---
## Papéis do sistema
São perfis de acesso amplos que definem o que um usuário representa dentro da aplicação. \
Nesta aplicação, existem dois tipos de perfis descritos na tabela abaixo:

| Perfil               | Descrição                                                                |                    
|:---------------------|:-------------------------------------------------------------------------|
| Proprietário         | Dono(a) de um micro negócio                                              | 
| Administrador        | Responsável pela gestão geral da plataforma, suporte e controle de contas|

### Papéis com restrição de autorização por endpoint (rota)
#### Método `GET`
| Rota                                            | Descrição                                 | Proprietário | Administrador |
|:------------------------------------------------|:------------------------------------------|:-------------|:--------------|
| `api/proprietario`                              | Listar todos os proprietários cadastrados | NÃO          | SIM           |
| `api/proprietario/proprio_id>`                  | Buscar seu perfil pelo id                 | SIM          | SIM           |
| `api/proprietario/<outro_id>`                   | Buscar outro proprietário pelo id         | NÃO          | SIM           |
| `api/micro_industrias`                          | Listar suas micro industrias              | SIM          | SIM           |
| `api/micro_industrias/<proprio_id>`             | Buscar suas micro industrias pelo id      | SIM          | SIM           |
| `api/micro_industrias/<outro_id>`               | Buscar a micro industria alheia           | NÃO          | SIM           | 
| `api//micro_industrias/pesquisar?nome=qualquer` | Pesquisar micro industria pelo nome | SIM | SIM | 


#### Método `POST`
| Rota                                            | Descrição                         | Proprietário | Administrador    |
|:------------------------------------------------|:----------------------------------|:-------------|:-----------------|
| `api/auth/registrar` | Se cadastrar no sistema           | SIM | não implementado | 
| `api/auth/login` | Realizar login no sistema         | SIM | não implementado |            
| `api/micro_industrias` | Cadastrar própria micro industria | SIM | SIM |
| `api/proprietario`| Cadastrar outro proprietário      | NÃO | SIM|
| `api/micro_industrias` | Cadastrar micro industria para outro propriétario | NÃO | SIM |

#### Método `PUT`

#### Método `DELETE`


---

## Regras de negócio