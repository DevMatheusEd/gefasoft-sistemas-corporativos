# Configuração de Segurança do Sistema
Este documento define os perfis de usuário, suas permissões de acesso e as regras de negócio da plataforma.

---
## Papéis do sistema
São perfis de acesso amplos que definem o que um usuário representa dentro da aplicação.  
Nesta aplicação, existem dois tipos de perfis descritos na tabela abaixo:

| Perfil               | Descrição                                                                 |                    
|:---------------------|:--------------------------------------------------------------------------|
| Proprietário         | Dono(a) de um ou mais micronegócios ou microagroindústrias                | 
| Administrador        | Responsável pela gestão geral da plataforma, suporte e controle de contas |

> Funcionário não possui acesso ao sistema.
---
## Regras de Negócio e Segurança

1. **Isolamento de Dados (Multi-tenancy):** Cada proprietário visualiza e gerencia exclusivamente os seus próprios dados, suas microagroindústrias e os funcionários vinculados a elas. Um proprietário não tem visibilidade ou acesso sobre recursos de terceiros.
2. **Acesso Administrativo Global:** Usuários com perfil `Administrador` possuem visão irrestrita para suporte e auditoria, podendo consultar, cadastrar, editar ou remover registros de qualquer proprietário, indústria ou funcionário.
3. **Vínculo de Funcionários:** Todo funcionário deve estar obrigatoriamente vinculado a uma microagroindústria existente. Um proprietário só pode cadastrar ou transferir funcionários entre indústrias de sua própria titularidade.
4. **Preservação de Histórico (Soft Delete):** Funcionários não sofrem exclusão física (`DELETE` no banco de dados), pois seu histórico de produção não pode ser perdido. A operação de exclusão apenas **inativa** o funcionário (`ativo = false`), permitindo sua posterior **reativação** (`ativo = true`).
5. **Auto-cadastro e Criação de Contas:** O auto-cadastro público (`/auth/registrar`) cria contas exclusivamente com o perfil `Proprietário`. O cadastro administrativo de novos proprietários é restrito ao `Administrador`.

---
## Papéis com restrição de autorização por endpoint (rota)

### Método `GET`
| Rota                                            | Descrição                                                   | Proprietário | Administrador |
|:------------------------------------------------|:------------------------------------------------------------|:-------------|:--------------|
| `/proprietario`                                 | Listar todos os proprietários cadastrados                   | NÃO          | SIM           |
| `/proprietario/<proprio_id>`                    | Buscar seu próprio perfil pelo ID                           | SIM          | SIM           |
| `/proprietario/<outro_id>`                      | Buscar outro proprietário pelo ID                           | NÃO          | SIM           |
| `/micro_industrias`                             | Listar suas microagroindústrias (Admin lista todas)         | SIM          | SIM           |
| `/micro_industrias/<id_propria_industria>`      | Buscar sua microagroindústria pelo ID                       | SIM          | SIM           |
| `/micro_industrias/<id_industria_alheia>`       | Buscar microagroindústria de outro proprietário             | NÃO          | SIM           | 
| `/micro_industrias/pesquisar?nome=qualquer`     | Pesquisar microagroindústria pelo nome (escopo do usuário)  | SIM          | SIM           |
| `/funcionarios`                                 | Listar funcionários das suas indústrias (Admin lista todos) | SIM          | SIM           |
| `/funcionarios/<id_proprio_funcionario>`        | Buscar funcionário vinculado à sua indústria pelo ID        | SIM          | SIM           |
| `/funcionarios/<id_funcionario_alheio>`         | Buscar funcionário de outro proprietário                    | NÃO          | SIM           |

### Método `POST`
| Rota                                            | Descrição                                              | Proprietário | Administrador    |
|:------------------------------------------------|:-------------------------------------------------------|:-------------|:-----------------|
| `/auth/registrar`                               | Realizar auto-cadastro no sistema (como Proprietário)  | SIM          | Público          | 
| `/auth/login`                                   | Realizar login e obter token JWT                       | SIM          | SIM              |            
| `/proprietario`                                 | Cadastrar novo proprietário                            | NÃO          | SIM              |
| `/micro_industrias`                             | Cadastrar microagroindústria para si mesmo             | SIM          | SIM              |
| `/micro_industrias`                             | Cadastrar microagroindústria para outro proprietário   | NÃO          | SIM              |
| `/funcionarios`                                 | Cadastrar funcionário em uma de suas microindústrias   | SIM          | SIM              |
| `/funcionarios`                                 | Cadastrar funcionário em microindústria de terceiros   | NÃO          | SIM              |

### Método `PUT`
| Rota                                            | Descrição                                              | Proprietário | Administrador    |
|:------------------------------------------------|:-------------------------------------------------------|:-------------|:-----------------|
| `/proprietario/<proprio_id>`                    | Atualizar dados cadastrais do próprio perfil           | SIM          | SIM              |
| `/proprietario/<proprio_id>/senha`              | Atualizar senha de login                               | SIM          | SIM              |
| `/micro_industrias/<id_propria_industria>`      | Atualizar os dados da própria indústria                | SIM          | SIM              |
| `/funcionarios/<id_proprio_funcionario>`        | Atualizar dados ou transferir funcionário entre indústrias próprias | SIM | SIM      |

### Método `PATCH`
| Rota                                            | Descrição                                              | Proprietário | Administrador    |
|:------------------------------------------------|:-------------------------------------------------------|:-------------|:-----------------|
| `/funcionarios/<id_proprio_funcionario>/ativar` | Reativar funcionário previamente inativado (`ativo = true`) | SIM     | SIM              |

### Método `DELETE`
| Rota                                            | Descrição                                              | Proprietário | Administrador    |
|:------------------------------------------------|:-------------------------------------------------------|:-------------|:-----------------|
| `/proprietario/<proprio_id>`                    | Excluir a própria conta de proprietário                | SIM          | SIM              |
| `/micro_industrias/<id_propria_industria>`      | Deletar indústria existente                            | SIM          | SIM              |
| `/funcionarios/<id_proprio_funcionario>`        | Inativar funcionário via Soft Delete (`ativo = false`) | SIM          | SIM              |