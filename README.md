# Mini Loja Pix

Loja virtual simples com pagamento via Pix, desenvolvida como desafio técnico para a vaga de Desenvolvedor Full Stack Júnior.

## Objetivo

Permitir que o cliente escolha um produto, informe seus dados, gere um Pix (QR code e código copia e cola) e acompanhe o status do pedido, com histórico de pedidos na mesma página.

## Tecnologias

- Java 21+ e Spring Boot (Web, Data JPA, Validation)
- Banco H2 em memória
- Maven (wrapper incluído)
- Front-end em HTML, CSS e JavaScript puro, servido pelo próprio Spring Boot

## Gateway escolhido

**Pagsmile**, em ambiente de testes (sandbox), sem movimentação de dinheiro real.

## Funcionalidades

- Listagem de produtos
- Criação de pedido com validação dos dados
- Geração de Pix pela Pagsmile (QR code e código copia e cola)
- Consulta do status do pedido (o front atualiza a cada 5 segundos enquanto estiver pendente)
- Histórico de pedidos
- Tratamento de erros com mensagens claras na API e na interface

## API

| Método | Rota | Descrição |
| ------ | ---- | --------- |
| GET | /api/products | Lista os produtos |
| POST | /api/orders | Cria um pedido e o pagamento Pix |
| GET | /api/orders | Lista o histórico de pedidos |
| GET | /api/orders/{id} | Consulta um pedido e seu Pix |

Exemplo de criação de pedido:

    curl -X POST http://localhost:8080/api/orders \
      -H "Content-Type: application/json" \
      -d '{"productId":1,"quantity":1,"customerName":"Maria Teste","customerEmail":"maria@teste.com","customerCpf":"12345678909"}'

## Como executar localmente

Pré-requisito: Java 21 ou superior.

1. Clone o repositório.
2. Copie o modelo de variáveis de ambiente: `cp .env.example .env`
3. Preencha o `.env` com as credenciais do sandbox da Pagsmile.
4. Rode a aplicação: `./mvnw spring-boot:run`
5. Acesse `http://localhost:8080`

## Variáveis de ambiente

| Variável | Descrição |
| -------- | --------- |
| PAGSMILE_APP_ID | App ID do sandbox da Pagsmile |
| PAGSMILE_SECURITY_KEY | Chave de segurança associada ao App ID |
| PAGSMILE_BASE_URL | URL base do gateway (sandbox: https://gateway-test.pagsmile.com) |
| PAGSMILE_NOTIFY_URL | URL pública que receberia as notificações do gateway |

O arquivo `.env` real está no `.gitignore` e não é versionado. O `.env.example` mostra o formato esperado.

## Integração com a Pagsmile

O cliente da integração está em `payment/PagsmileClient.java`.

1. Ao criar um pedido, ele é salvo primeiro com status `PENDING`.
2. A API chama `POST /trade/pay` do gateway com o método `PIX`, enviando o valor (calculado no servidor), o assunto e um `out_trade_no` único.
3. A autenticação usa o header `Authorization: Basic`, com o base64 de `app_id:security_key`, montado em tempo de execução a partir das variáveis de ambiente.
4. A resposta traz o `qr_code`, o `qr_code_img` e o `pay_url`, que são salvos na tabela de pagamentos e devolvidos ao front.
5. Se o gateway falhar ou recusar, o pedido passa para `FAILED` e a API responde com um erro claro, sem expor detalhes internos.

O `out_trade_no` tem o formato `mlp-{id do pedido}-{sufixo aleatório}`, porque o gateway recusa identificadores repetidos e o banco em memória reinicia a numeração.

## Segurança e validação

- Credenciais fora do repositório (`.env` ignorado pelo Git)
- Valor do pedido calculado no servidor, nunca recebido do cliente
- Validação de entrada: nome e e-mail obrigatórios, e-mail válido, CPF com 11 dígitos, quantidade de 1 a 10
- Tratamento centralizado de exceções (`ApiExceptionHandler`), com resposta de erro padronizada
- CPF e e-mail do cliente não são devolvidos pela API
- O front usa `textContent` ao exibir dados, evitando injeção de HTML

## Estrutura

    src/main/java/com/minilojapix/mini_loja_pix
      product/   entidade, repositório, controller e carga inicial de produtos
      order/     entidade, service, controller, DTOs e status do pedido
      payment/   cliente da Pagsmile e entidade de pagamento
      common/    tratamento de exceções
    src/main/resources/static   front-end (index.html, style.css, app.js)

## Limitações e próximos passos

- O webhook de confirmação de pagamento ainda não foi implementado, então o pedido permanece `PENDING` depois que o Pix é gerado. Enquanto a página estiver aberta, o front continua consultando o status a cada 5 segundos. A simulação de um pagamento no sandbox não foi explorada.
- O banco H2 é em memória: os dados são perdidos quando a aplicação reinicia.
- Não há deploy nem Docker Compose.
- Se a criação de um novo pedido falhar, o card de pagamento do pedido anterior pode continuar visível na tela.
- O desenvolvimento usou as credenciais de teste públicas da documentação do sandbox da Pagsmile. Para outro ambiente, basta trocar os valores no `.env`.

## Limitações de segurança (assumidas por ser um desafio técnico)

- **Sem autenticação:** a rota `GET /api/orders` lista os pedidos de todos os clientes. Em produção, cada cliente só veria os próprios pedidos, após login.
- **IDs sequenciais:** quem souber o número de um pedido consegue consultá-lo, inclusive o QR code. Em produção, seriam usados identificadores aleatórios (UUID) e a checagem de que o pedido pertence a quem consulta.
- **CPF em texto puro:** os dados ficam no H2 em memória, sem criptografia. Em produção, seria necessário criptografar ou evitar guardar o dado, e restringir o acesso.
- **Sem limite de requisições (rate limiting):** a API não bloqueia uso abusivo.

## Uso de inteligência artificial

**Ferramenta utilizada:** Claude (Anthropic), em conversa de chat, usado como assistente passo a passo durante todo o desenvolvimento.

**Etapas em que foi usado:**
- Definição do escopo e da arquitetura (Spring Boot, H2, front simples)
- Escolha do gateway e pesquisa da documentação da Pagsmile
- Configuração do ambiente (GitHub Codespaces) e resolução de erros de execução
- Geração do código das entidades, repositórios, services, controllers e do cliente da Pagsmile
- Geração do tratamento de erros e do front-end (HTML, CSS e JavaScript)
- Elaboração deste README

**Finalidade:** acelerar o desenvolvimento e aprender as decisões de cada etapa, já que o prazo era curto e o desenvolvimento foi feito pelo celular, sem computador.

**Como foi revisado, validado e testado:**
- Cada etapa foi executada por mim no Codespaces e compilada com o Maven.
- A API foi testada manualmente com `curl`, incluindo os casos de erro (dados inválidos e produto inexistente).
- O fluxo completo foi testado no navegador: escolha do produto, geração do Pix, cópia do código e histórico de pedidos.
- Os testes foram feitos no sandbox da Pagsmile, sem dinheiro real.

## Testes

Testes automatizados com JUnit 5 e Mockito, que cobrem a regra de negócio do pedido, a validação dos dados e o cálculo do total. O gateway é simulado nos testes, sem chamar a Pagsmile. Para rodar: `./mvnw test`. Os testes foram escritos com auxílio do Claude e executados por mim.
