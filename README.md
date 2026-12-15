Abra dois terminais na raiz do Finshop. Em um, inicie a API:
projetinho= spring boot
MySql Api.sql=banco de dados
tem que baixar esses primeiros, mudar de local e logo apos iniciar o front ent, na hora do commit desorganizou


```bash
npm run api
```

Em outro, inicie o Angular:

```bash
npm run start
```

`npm run api` chama o Maven Wrapper do projeto Spring Boot indicado, localizado como pasta irmã do Finshop em `Downloads\ProjetoDTOTrain-main\ProjetoDTOTrain-main\projeto_grupo\projetinho`. O script de inicialização está em `api/start-api.cmd`.

Antes, verifique se o banco de dados configurado no backend está ativo. O backend informado usa a porta `8080`.

No `application.properties` do backend, permita a origem do servidor Angular. A configuração CORS atual não inclui a porta `4200`; por exemplo:

```properties
app.cors.allowed-origins=http://localhost:4200,http://localhost:3000,http://localhost:5173
```

Acesse `http://localhost:4200`.

Para uma conexão em homologação/produção, são necessários: a URL pública da API, a origem/domínio do frontend para configurar o CORS e a confirmação se a API exige autenticação (e qual mecanismo). Também é necessário informar eventuais diferenças no DTO de cliente ou no formato de erros para ajustar a integração.
# FinshopStore

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 22.3.1.

## Development server

To start a local development server, run:

```bash
ng serve
```

Once the server is running, open your browser and navigate to `http://localhost:4200/`. The application will automatically reload whenever you modify any of the source files.

## Code scaffolding

Angular CLI includes powerful code scaffolding tools. To generate a new component, run:

```bash
ng generate component component-name
```

For a complete list of available schematics (such as `components`, `directives`, or `pipes`), run:

```bash
ng generate --help
```

## Building

To build the project run:

```bash
ng build
```

This will compile your project and store the build artifacts in the `dist/` directory. By default, the production build optimizes your application for performance and speed.

## Running unit tests

To execute unit tests with the [Vitest](https://vitest.dev/) test runner, use the following command:

```bash
ng test
```

## Running end-to-end tests

For end-to-end (e2e) testing, run:

```bash
ng e2e
```

Angular CLI does not come with an end-to-end testing framework by default. You can choose one that suits your needs.

## Additional Resources

For more information on using the Angular CLI, including detailed command references, visit the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.

## Clientes e API Spring Boot

A aplicação mantém a vitrine na rota `/` e inclui uma área de clientes:

- `/clientes`: listar, pesquisar, editar e excluir clientes.
- `/cadastrar`: cadastrar cliente.
- `/clientes/editar/:id`: editar cliente.

O serviço `src/app/services/cliente.service.ts` usa `http://localhost:8080/clientes` como URL local. O contrato implementado corresponde ao backend Spring Boot:

| Operação | Endpoint |
| --- | --- |
| Listar | `GET /clientes` |
| Buscar | `GET /clientes/{id}` |
| Cadastrar | `POST /clientes` |
| Atualizar | `PUT /clientes/{id}` |
| Excluir | `DELETE /clientes/{id}` |

O corpo de cadastro/atualização é JSON com `nome`, `email` e `telefone`; a resposta inclui também `id`. Para usar outra URL, altere `API_URL` no serviço.

### Executar localmente

Abra dois terminais na raiz do Finshop. Em um, inicie a API:

```bash
npm run api
```

Em outro, inicie o Angular:

```bash
npm run start
```

`npm run api` chama o Maven Wrapper do projeto Spring Boot indicado, localizado como pasta irmã do Finshop em `Downloads\ProjetoDTOTrain-main\ProjetoDTOTrain-main\projeto_grupo\projetinho`. O script de inicialização está em `api/start-api.cmd`.

Antes, verifique se o banco de dados configurado no backend está ativo. O backend informado usa a porta `8080`.

No `application.properties` do backend, permita a origem do servidor Angular. A configuração CORS atual não inclui a porta `4200`; por exemplo:

```properties
app.cors.allowed-origins=http://localhost:4200,http://localhost:3000,http://localhost:5173
```

Acesse `http://localhost:4200`.

Para uma conexão em homologação/produção, são necessários: a URL pública da API, a origem/domínio do frontend para configurar o CORS e a confirmação se a API exige autenticação (e qual mecanismo). Também é necessário informar eventuais diferenças no DTO de cliente ou no formato de erros para ajustar a integração.

# API de vendas

Backend REST Spring Boot para o catálogo e os dados de vendas existentes no projeto: clientes, fornecedores, categorias, produtos, estoque, pedidos e itens do pedido.

O código Java está separado por camada e recurso, por exemplo `controller/cliente_controller`, `service/cliente_service`, `repository/cliente_repository`, `entity/cliente_entity` e `dto/cliente_dto`.

## Requisitos

- Java 25
- MySQL

Crie o banco no MySQL:

```sql
CREATE DATABASE vendas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Configure `projetinho/.env` com os dados do MySQL. Os valores da imagem já estão nesse arquivo; preencha `DB_PASSWORD` com a senha do MySQL:

```properties
DB_URL=jdbc:mysql://127.0.0.1:3306/vendas?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=sua_senha
```

Inicie a API dentro de `projetinho`:

```powershell
.\mvnw.cmd spring-boot:run
```

O Hibernate atualiza o esquema a partir das entidades existentes. A API fica disponível em `http://localhost:8080`.
Os testes usam um banco H2 isolado e não dependem de uma instância MySQL.

## Endpoints principais

| Método | Caminho | Uso |
|---|---|---|
| GET, POST | `/clientes` | Listar e cadastrar clientes |
| GET, PUT, DELETE | `/clientes/{id}` | Consultar, atualizar e excluir cliente |
| GET, POST | `/categorias` | Listar e cadastrar categorias |
| GET, POST | `/produtos` | Listar e cadastrar produtos |
| GET, PUT, DELETE | `/produtos/{id}` | Consultar, atualizar e excluir produto |
| POST | `/pedidos` | Criar pedido e baixar estoque |
| GET | `/pedidos`, `/pedidos/{id}` | Listar e consultar pedidos |
| POST | `/pagamentos/pedido/{pedidoId}` | Criar cobrança Pix, boleto ou cartão no Asaas Sandbox |
| GET | `/pagamentos/pedido/{pedidoId}` | Consultar cobrança do pedido |
| POST | `/webhooks/asaas` | Receber atualizações de cobrança do Asaas |
| POST | `/itens-pedido/pedido/{pedidoId}` | Adicionar item a pedido pendente |
| DELETE | `/itens-pedido/{id}` | Remover item e devolver estoque |

O cadastro de produto/categoria também aceita os caminhos legados `/salvar`, `/atualizar/{id}` e `/deletar/{id}`. Pedidos usam o preço cadastrado do produto, validam disponibilidade e reservam o estoque na mesma transação.

Exemplo de compra (`POST /pedidos`):

```json
{
  "clienteId": 1,
  "itens": [
    { "produtoId": 1, "quantidade": 2 }
  ]
}
```

O preço enviado pelo cliente não é utilizado; o total é calculado com os preços atuais do catálogo.

## Pagamentos Asaas

Configure as variáveis de ambiente antes de iniciar a aplicação. Nunca coloque a chave da API no código, no navegador ou em arquivos versionados:

```powershell
$env:ASAAS_BASE_URL = "https://api-sandbox.asaas.com"
$env:ASAAS_API_KEY = "sua_chave_sandbox"
$env:ASAAS_WEBHOOK_TOKEN = "gere_um_token_secreto_aleatorio"
.\mvnw.cmd spring-boot:run
```

Crie o pedido normalmente por `POST /pedidos` e depois solicite a cobrança:

```http
POST /pagamentos/pedido/1
Content-Type: application/json
```

```json
{ "formaPagamento": "PIX" }
```

Também são aceitos `BOLETO` e `CREDIT_CARD`. O servidor calcula o valor a partir do pedido, cria ou reutiliza o cliente no Asaas e persiste uma cobrança por pedido. Para Pix, a resposta inclui o código copia e cola e a imagem do QR Code; para boleto, inclui a URL retornada pelo Asaas. A cobrança começa pendente. Configure no painel Sandbox o webhook para `https://seu-dominio/webhooks/asaas`, com o mesmo token de `ASAAS_WEBHOOK_TOKEN`; para testar localmente, use um túnel HTTPS público. O pedido passa a `PAGO` ao receber `PAYMENT_RECEIVED`.

O Sandbox não movimenta dinheiro real. Revogue qualquer chave que tenha sido compartilhada e gere uma nova antes de configurar `ASAAS_API_KEY`.
