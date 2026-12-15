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
