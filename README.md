# LabReserva

Sistema web de reserva de laboratórios do IFSP – Campus Araraquara, desenvolvido como projeto final de **Desenvolvimento Web 2.0**. Substitui as planilhas e mensagens usadas hoje: cada laboratório tem uma agenda semanal, os pedidos passam por aprovação e o administrador acompanha um painel de uso.

---

### O que cada perfil pode fazer

| Perfil | Pode | Limites |
|---|---|---|
| **ALUNO** | Consultar agendas, solicitar reservas e cancelar as suas | A reserva nasce **PENDENTE** e precisa de aprovação. Até 2 h por reserva e no máximo 2 reservas futuras ativas. |
| **PROFESSOR** | Tudo do aluno, mais reserva recorrente (2 a 8 semanas) | A reserva nasce **CONFIRMADA**. Até 4 h por reserva. |
| **ADMIN** | Tudo, mais aprovar/recusar, cadastrar laboratórios e ver o dashboard | Pode cancelar qualquer reserva a qualquer momento. |

Também existe uma **API REST** com as mesmas operações e uma **API pública** que mostra a agenda sem login e sem revelar quem reservou.

---

## Tecnologias

| Item | Versão |
|---|---|
| Banco de dados | **MySQL 8** (8.0.16+ por causa das restrições `CHECK`) |
| Java | 17 ou superior (testado com 21) |
| Servidor | Apache Tomcat 11 |
| Driver JDBC | mysql-connector-j 8.4.0 |
| JSTL | Jakarta JSTL 3.0 (API 3.0.2 + implementação GlassFish 3.0.1) |
| JSON | Gson 2.11.0 |
| Build | Maven 3.9 |
| Pool | Tomcat DBCP2 (embutido no Tomcat) |

---

## Como executar

### 1. Banco de dados

Com o MySQL rodando, execute o script como root. Ele recria o banco `labreserva`, cria o usuário de aplicação `labreserva` (senha de teste `labreserva123`) e insere os dados de teste:

```bash
mysql -u root -p < schema.sql
```

As datas das reservas de teste são relativas ao dia em que o script roda (a "próxima segunda-feira" é a referência). Por isso a coleção do Postman funciona em qualquer data, desde que o banco tenha acabado de ser criado.

### 2. Driver no Tomcat

Copie `mysql-connector-j-8.4.0.jar` para `TOMCAT/lib`. O pool JNDI é criado pelo Tomcat, então o driver precisa estar no classpath do servidor, não só no WAR.

### 3. DataSource

O arquivo `src/main/webapp/META-INF/context.xml` já declara `jdbc/LabReservaDB` apontando para `localhost:3306/labreserva`. Ajuste URL, usuário e senha se o seu banco for diferente.

### 4. Build e deploy

```bash
mvn clean package
cp target/labreserva.war TOMCAT/webapps/
# acesse http://localhost:8080/labreserva
```

No console do Tomcat deve aparecer a linha `[LabReserva] ... banco OK: MySQL ...`, registrada pelo `AppListener`.

### 5. Importador de linha de comando

Copie `db.properties.exemplo` para `db.properties` (que não vai para o Git), ajuste as credenciais e rode:

```bash
mvn compile exec:java -Dexec.args="exemplos/reservas-semestre.csv admin@labreserva.edu.br admin123"
```

O CSV usa `;` como separador e tem o cabeçalho `laboratorio;data;hora_inicio;hora_fim;participantes;finalidade`. O importador mostra o resultado de cada linha e continua depois de erros. Ajuste as datas do arquivo de exemplo para os próximos 30 dias antes de rodar.

---

### Usuários de teste

| Perfil | E-mail | Senha |
|---|---|---|
| ADMIN | admin@labreserva.edu.br | admin123 |
| PROFESSOR | carlos@labreserva.edu.br | prof123 |
| PROFESSOR | marina@labreserva.edu.br | prof123 |
| ALUNO | ana@labreserva.edu.br | aluno123 |
| ALUNO | bruno@labreserva.edu.br | aluno123 |
| ALUNO | camila@labreserva.edu.br | aluno123 |

São senhas de teste. O banco guarda apenas o hash PBKDF2 (`SenhaHasher`).

---

## Arquitetura

### Camadas

```text
Navegador (JSP)        Postman / cliente REST        Terminal (CSV)
      |                         |                          |
Page Controllers          FrontController + Commands   ImportadorReservas
(web.page)                (web.api)                    (cli)
      \_________________________|_________________________/
                                |
                Service Layer (service) ── Validators (validator)
                regras de negócio, perfis,  formato dos dados
                transações, conversão DTO
                                |
                      DAOs (dao) – só SQL com PreparedStatement
                                |
               ConnectionFactory: JNDI (web) | DriverManager (CLI)
                                |
                             MySQL
```

As três "portas de entrada" (páginas, API e importador) chamam **os mesmos métodos** de serviço. Page Controllers e Commands só traduzem HTTP em chamadas de serviço e o resultado em HTML ou JSON. Nenhuma classe de `service` importa `jakarta.servlet`; o usuário autenticado chega como parâmetro (`UsuarioLogadoDTO`).

Falhas viram exceções da aplicação, mapeadas em `MapeadorErros`:

| Exceção | HTTP | Exemplo |
|---|---|---|
| `DadosInvalidosException` | 400 | finalidade com 3 caracteres, hora 08:30 |
| `CredenciaisInvalidasException` | 401 | login inválido |
| `AcessoNegadoException` | 403 | aluno pedindo reserva recorrente |
| `NaoEncontradoException` | 404 | reserva ou laboratório inexistente |
| `ConflitoHorarioException` | 409 | faixa já ocupada |
| `RegraNegocioException` | 422 | antecedência, duração, limite de reservas, prazo de cancelamento |

### Ordem dos filtros (F05)

Declarada nos `<filter-mapping>` do `web.xml` (os filtros não usam `@WebFilter`, porque com anotações a ordem não é garantida):

1. **FiltroEncoding** – precisa ser o primeiro: o `setCharacterEncoding("UTF-8")` só tem efeito se for chamado antes de qualquer leitura de parâmetro. Se outro filtro lesse um parâmetro antes, acentos chegariam corrompidos.
2. **FiltroAuditoria** – fica antes da segurança para medir o tempo total da requisição e registrar **também** as respostas 302, 401 e 403 produzidas pelos filtros seguintes. Se viesse depois, as requisições barradas não apareceriam no log.
3. **FiltroAutenticacao** – descobre se há usuário na sessão (sem criar sessão). Precisa vir antes da autorização, que depende de saber quem é o usuário.
4. **FiltroAutorizacao** – verifica o perfil ADMIN em `/admin/*` e nas rotas administrativas da API.

### Onde ficam as transações

Toda transação é aberta e fechada pela classe `service.Transacao`: ela pega a conexão, desliga o autocommit, faz `commit` no fim ou `rollback` em qualquer exceção (inclusive de regra de negócio) e devolve a conexão ao pool com o estado original. Os DAOs recebem a `Connection` como parâmetro e nunca abrem nem fecham conexões, então vários DAOs participam da mesma transação.

- **J05 – criar reserva:** o primeiro comando da transação é `SELECT ... FROM laboratorios WHERE id = ? FOR UPDATE`, que trava a linha do laboratório. Uma segunda requisição para o mesmo laboratório espera o `commit` da primeira; como o isolamento é `READ COMMITTED`, ela então enxerga a reserva recém-gravada e recebe 409. Testamos com 12 requisições simultâneas para a mesma faixa: 1 resposta 201 e 11 respostas 409.
- **J06 – recorrência:** todas as ocorrências são verificadas antes do primeiro `INSERT`. Se alguma falhar, lança-se a exceção com as datas problemáticas e nada é gravado. Se um `INSERT` falhar no meio, o rollback desfaz os anteriores.
- **J07 – aprovar:** a verificação de conflito com reservas confirmadas e o `UPDATE` do status acontecem na mesma transação, com o laboratório travado.

### Cookie × sessão (S05)

O último laboratório consultado vai no cookie `ultimoLab` (90 dias, HttpOnly), não na sessão, porque:

- é uma **preferência de navegação**, não um dado de segurança; se o usuário alterar o cookie, o pior que acontece é abrir outro laboratório;
- precisa **sobreviver ao logout e ao fim da sessão** (30 min). Na sessão ele se perderia a cada novo login;
- não ocupa memória do servidor por usuário. A sessão fica reservada para o que precisa ser confiável: a identidade do usuário (S03).

O mesmo raciocínio vale para o cookie `lembrarEmail` (S04), que guarda só o e-mail por 30 dias.

### Conexão do importador (N02)

Dentro do Tomcat, as conexões vêm do pool por lookup JNDI (`JndiConnectionFactory`, nome `java:comp/env/jdbc/LabReservaDB`). O importador roda **fora** do Tomcat, com `main`, onde não existe contexto JNDI nem pool. Por isso ele usa outra implementação da mesma interface `ConnectionFactory`: `cli.ConexaoLinhaDeComando`, que abre conexões com `DriverManager` usando url, usuário e senha lidos de `db.properties`. É a única classe do projeto que usa `DriverManager`, e ela nunca é carregada pela aplicação web. Os serviços não sabem de onde vem a conexão, por isso funcionam igual nos dois ambientes.

### Contagem de usuários on-line

O `SessaoListener` conta sessões criadas e destruídas. Para que "sessão" signifique "usuário logado", a aplicação só cria sessão no login: todas as JSPs usam `session="false"` e os filtros usam `getSession(false)`. O logout chama `invalidate()` e a mensagem "Você saiu" vai por parâmetro (`?saiu=1`), não por sessão.

### Decisões de interpretação do enunciado

- **Data futura:** a reserva precisa começar depois do instante atual (é possível reservar para mais tarde no mesmo dia).
- **30 dias × recorrência de 8 semanas:** como 8 semanas passam de 30 dias, o limite de antecedência é aplicado à **primeira** ocorrência. As demais seguem as outras regras normalmente.
- **Duração do ADMIN:** o enunciado não define limite. Adotamos apenas o horário de funcionamento (até 16 h).
- **400 × 422:** formato inválido (campos vazios, hora não cheia, finalidade fora de 5 a 200 caracteres) é 400; regras de negócio (dia útil, horário de funcionamento, antecedência, duração, capacidade, limite de reservas, prazo de cancelamento, laboratório inativo) são 422; conflito de horário é 409.
- **Ocupação da semana:** horas de reservas CONFIRMADAS sobre 80 h (5 dias × 16 h). Os "mais usados" contam reservas confirmadas; o "horário de maior procura" conta todos os pedidos.

---

## API e Postman

1. No Postman, **Import** → selecione `postman/LabReserva.postman_collection.json` e `postman/LabReserva.postman_environment.json`.
2. Escolha o ambiente **LabReserva - local** no canto superior direito.
3. Recrie o banco (`mysql -u root -p < schema.sql`) e reinicie o Tomcat.
4. Clique com o botão direito na coleção → **Run collection** → **Run LabReserva**.

A coleção tem 37 requisições em 5 pastas (Público, Autenticação, Reservas do aluno, Reservas do professor, Administração), com 72 testes cobrindo 200, 201, 204, 400, 401, 403, 404, 409 e 422. Ela troca de usuário com login/logout, então precisa rodar em ordem.

![Resultado do Collection Runner](docs/prints/postman-runner.png)

| Método | Endpoint | Acesso | Status |
|---|---|---|---|
| POST | /api/auth/login | todos | 200 · 401 |
| POST | /api/auth/logout | logado | 204 |
| GET | /api/auth/me | logado | 200 · 401 |
| GET | /api/laboratorios | logado | 200 |
| POST | /api/laboratorios | ADMIN | 201 · 400 · 403 |
| PUT | /api/laboratorios/{id} | ADMIN | 200 · 400 · 403 · 404 |
| GET | /api/reservas?status=&laboratorio= | logado | 200 |
| POST | /api/reservas | logado | 201 · 400 · 409 · 422 |
| POST | /api/reservas/recorrentes | PROFESSOR/ADMIN | 201 · 400 · 403 · 409 · 422 |
| DELETE | /api/reservas/{id} | dono/ADMIN | 204 · 403 · 404 · 422 |
| PATCH | /api/reservas/{id}/aprovar | ADMIN | 204 · 403 · 404 · 409 |
| PATCH | /api/reservas/{id}/recusar | ADMIN | 204 · 403 · 404 |
| GET | /api/dashboard?data= | ADMIN | 200 · 403 |
| GET | /api/publico/agenda?lab=&data= | sem login | 200 · 404 |

Erros sempre saem como `{"erro": "mensagem"}`.

---

## Telas

| Login | Agenda |
|---|---|
| ![Login](docs/prints/login.png) | ![Agenda](docs/prints/agenda.png) |

| Nova reserva | Minhas reservas |
|---|---|
| ![Nova reserva](docs/prints/nova-reserva.png) | ![Minhas reservas](docs/prints/minhas-reservas.png) |

| Pendentes (admin) | Laboratórios (admin) |
|---|---|
| ![Pendentes](docs/prints/pendentes.png) | ![Laboratórios](docs/prints/laboratorios.png) |

| Dashboard (admin) |
|---|
| ![Dashboard](docs/prints/dashboard.png) |

---