# LabReserva

Sistema web de reserva de laboratórios do IFSP – Campus Araraquara, desenvolvido como projeto final de **Desenvolvimento Web 2.0**. Substitui as planilhas e mensagens usadas hoje: cada laboratório tem uma agenda semanal, os pedidos passam por aprovação e o administrador acompanha um painel de uso.

### O que cada perfil pode fazer

| Perfil | Pode | Limites |
|---|---|---|
| **ALUNO** | Consultar agendas, solicitar reservas e cancelar as suas | A reserva nasce **PENDENTE** e precisa de aprovação. Até 2 h por reserva e no máximo 2 reservas futuras ativas. |
| **PROFESSOR** | Tudo do aluno, mais reserva recorrente (2 a 8 semanas) | A reserva nasce **CONFIRMADA**. Até 4 h por reserva. |
| **ADMIN** | Tudo, mais aprovar/recusar, cadastrar laboratórios e ver o dashboard | Pode cancelar qualquer reserva a qualquer momento. |

Também existe uma **API REST** com as mesmas operações e uma **API pública** que mostra a agenda sem login e sem revelar quem reservou.

## Tecnologias

| Item | Versão |
|---|---|
| Banco de dados | **MySQL 8** (8.0.16+ por causa das restrições `CHECK`) |
| Java | 17 ou superior |
| Servidor | Apache Tomcat 11 |
| Driver JDBC | mysql-connector-j 8.4.0 |
| JSTL | Jakarta JSTL 3.0 (API 3.0.2 + implementação GlassFish 3.0.1) |
| JSON | Gson 2.11.0 |
| Build | Maven 3.9 |

## Como executar

1. Crie o banco com os dados de teste: `mysql -u root -p < schema.sql`. O script recria o banco `labreserva` e cria o usuário de aplicação `labreserva` (senha de teste `labreserva123`). As datas das reservas de teste são relativas ao dia da execução.
2. Copie `mysql-connector-j-8.4.0.jar` para `TOMCAT/lib`.
3. Se o seu banco não estiver em `localhost:3306`, ajuste os `context-param` `db.url`, `db.usuario` e `db.senha` no `web.xml`.
4. `mvn clean package` e copie `target/labreserva.war` para `TOMCAT/webapps`. Acesse `http://localhost:8080/labreserva`.

Nesta entrega a conexão é aberta por `DriverManager` (`dao.ConexaoDireta`). Na entrega final ela passa a vir de um pool por JNDI.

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

## Arquitetura

### Camadas

```
 Navegador (JSP)               Cliente REST
       |                             |
 Page Controllers (web.page)   FrontController + Commands (web.api)
       \_____________________________/
                     |
        Serviços (service) ── Validators (validator)
        regras da seção 2 e transações
                     |
        DAOs (dao) – só SQL com PreparedStatement
                     |
                   MySQL
```

As JSPs ficam em `WEB-INF/jsp`, usam apenas EL e JSTL (scriptlets estão desativados no `web.xml`) e não contêm SQL nem regras. Os Page Controllers só leem parâmetros, chamam o serviço e escolhem entre `forward` (erro de validação) e `redirect` (sucesso, padrão PRG).

### Ordem dos filtros (F05)

Declarada nos `<filter-mapping>` do `web.xml` (os filtros não usam `@WebFilter`, porque com anotações a ordem não é garantida):

1. **FiltroEncoding** – precisa ser o primeiro: o `setCharacterEncoding("UTF-8")` só tem efeito se for chamado antes de qualquer leitura de parâmetro. Se outro filtro lesse um parâmetro antes, acentos chegariam corrompidos.
2. **FiltroAuditoria** – fica antes da segurança para medir o tempo total da requisição e registrar **também** as respostas 302, 401 e 403 produzidas pelos filtros seguintes. Se viesse depois, as requisições barradas não apareceriam no log.
3. **FiltroAutenticacao** – descobre se há usuário na sessão (sem criar sessão). Precisa vir antes da autorização, que depende de saber quem é o usuário.
4. **FiltroAutorizacao** – verifica o perfil ADMIN em `/admin/*` e nas rotas administrativas da API.

### Onde ficam as transações

Toda transação é aberta e fechada pela classe `service.Transacao`: ela pega a conexão, desliga o autocommit, faz `commit` no fim ou `rollback` em qualquer exceção (inclusive de regra de negócio) e fecha a conexão. Os DAOs recebem a `Connection` como parâmetro e nunca abrem nem fecham conexões, então vários DAOs participam da mesma transação.

- **J05 – criar reserva:** o primeiro comando da transação é `SELECT ... FROM laboratorios WHERE id = ? FOR UPDATE`, que trava a linha do laboratório. Uma segunda requisição para o mesmo laboratório espera o `commit` da primeira; como o isolamento é `READ COMMITTED`, ela então enxerga a reserva recém-gravada e recebe 409. Testamos com 12 requisições simultâneas para a mesma faixa: 1 resposta 201 e 11 respostas 409.
- **J06 – recorrência:** todas as ocorrências são verificadas antes do primeiro `INSERT`. Se alguma falhar, lança-se a exceção com as datas problemáticas e nada é gravado. Se um `INSERT` falhar no meio, o rollback desfaz os anteriores.
- **J07 – aprovar:** a verificação de conflito com reservas confirmadas e o `UPDATE` do status acontecem na mesma transação, com o laboratório travado.

### Cookie × sessão (S05)

O último laboratório consultado vai no cookie `ultimoLab` (90 dias, HttpOnly), não na sessão, porque:

- é uma **preferência de navegação**, não um dado de segurança; se o usuário alterar o cookie, o pior que acontece é abrir outro laboratório;
- precisa **sobreviver ao logout e ao fim da sessão** (30 min). Na sessão ele se perderia a cada novo login;
- não ocupa memória do servidor por usuário. A sessão fica reservada para o que precisa ser confiável: a identidade do usuário (S03).

O mesmo raciocínio vale para o cookie `lembrarEmail` (S04), que guarda só o e-mail por 30 dias.

### Contagem de usuários on-line

O `SessaoListener` conta sessões criadas e destruídas. Para que "sessão" signifique "usuário logado", a aplicação só cria sessão no login: todas as JSPs usam `session="false"` e os filtros usam `getSession(false)`. O logout chama `invalidate()` e a mensagem "Você saiu" vai por parâmetro (`?saiu=1`), não por sessão.

### Decisões de interpretação do enunciado

- **Data futura:** a reserva precisa começar depois do instante atual (é possível reservar para mais tarde no mesmo dia).
- **30 dias × recorrência de 8 semanas:** como 8 semanas passam de 30 dias, o limite de antecedência é aplicado à **primeira** ocorrência. As demais seguem as outras regras normalmente.
- **Duração do ADMIN:** o enunciado não define limite. Adotamos apenas o horário de funcionamento (até 16 h).
- **400 × 422:** formato inválido (campos vazios, hora não cheia, finalidade fora de 5 a 200 caracteres) é 400; regras de negócio (dia útil, horário de funcionamento, antecedência, duração, capacidade, limite de reservas, prazo de cancelamento, laboratório inativo) são 422; conflito de horário é 409.
- **Ocupação da semana:** horas de reservas CONFIRMADAS sobre 80 h (5 dias × 16 h). Os "mais usados" contam reservas confirmadas; o "horário de maior procura" conta todos os pedidos.

