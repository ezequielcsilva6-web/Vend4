# Como executar o Finshop

Este guia configura o Angular, o Spring Boot e o MySQL para funcionar localmente no Windows.

## Componentes

| Componente | Endereco local |
| --- | --- |
| Angular | http://localhost:4200 |
| Spring Boot | http://localhost:8080 |
| MySQL | localhost:3306 |

Os projetos precisam ficar separados:

- Frontend Angular: `C:\Users\ezequ\Downloads\Finshop`
- Backend Spring Boot:
  `C:\Users\ezequ\Downloads\ProjetoDTOTrain-main\ProjetoDTOTrain-main\projeto_grupo\projetinho`

## Requisitos

Instale ou confirme:

- Node.js 20 ou superior
- npm
- Java 25
- Maven ou o Maven Wrapper incluido no backend
- MySQL Server 8 ou superior
- MySQL Workbench, opcional

Confirme os programas no PowerShell:

```powershell
node --version
npm --version
java -version
```

No backend, o Maven pode ser executado pelo arquivo `mvnw.cmd`; nao e necessario instalar Maven globalmente.

## 1. Criar e configurar o banco MySQL

Inicie o servico MySQL e crie o banco:

```sql
CREATE DATABASE vendas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Por padrao, o backend tenta conectar com:

- Banco: `vendas`
- Usuario: `root`
- Senha: vazia
- URL: `jdbc:mysql://localhost:3306/vendas`

Caso o usuario ou a senha do MySQL sejam diferentes, abra o PowerShell no backend e use variaveis de ambiente antes de iniciar o Spring Boot:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/vendas?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "sua_senha"
.\mvnw.cmd spring-boot:run
```

Nao coloque a senha real diretamente em `application.properties`.

## 2. Iniciar o Spring Boot

Na raiz do projeto Angular:

```powershell
cd C:\Users\ezequ\Downloads\Finshop
npm run api
```

Esse comando chama o Maven Wrapper do backend configurado em `api\start-api.cmd`.

Tambem pode ser iniciado diretamente:

```powershell
cd C:\Users\ezequ\Downloads\ProjetoDTOTrain-main\ProjetoDTOTrain-main\projeto_grupo\projetinho
.\mvnw.cmd spring-boot:run
```

O Spring Boot deve abrir na porta `8080`. Aguarde a mensagem informando que a aplicacao iniciou.

Os principais endpoints sao:

| Recurso | Endpoints |
| --- | --- |
| Clientes | `/clientes` |
| Produtos | `/produtos` |
| Categorias | `/categorias` |

Cada recurso aceita `GET`, `POST`, `PUT` e `DELETE`, conforme o controller correspondente.

## 3. Configurar o CORS

O backend ja aceita, por padrao, a origem do Angular:

```properties
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:4200,http://localhost:3000,http://localhost:5173}
```

Se o Angular usar outra porta ou outro endereco, configure a variavel ao iniciar o backend:

```powershell
$env:CORS_ALLOWED_ORIGINS = "http://localhost:4200,http://127.0.0.1:4200"
.\mvnw.cmd spring-boot:run
```

## 4. Instalar e iniciar o Angular

Na primeira execucao ou apos alterar dependencias:

```powershell
cd C:\Users\ezequ\Downloads\Finshop
npm install
npm run start
```

Acesse:

- http://localhost:4200
- http://localhost:4200/clientes
- http://localhost:4200/produtos

Se a porta `4200` estiver ocupada:

```powershell
npm run start -- --port 4201
```

Nesse caso, configure `4201` em `CORS_ALLOWED_ORIGINS`.

## 5. Confirmar a integracao

Teste a API no PowerShell:

```powershell
Invoke-RestMethod http://localhost:8080/clientes
Invoke-RestMethod http://localhost:8080/produtos
Invoke-RestMethod http://localhost:8080/categorias
```

Cada resposta deve ser uma lista JSON. A resposta vazia `[]` significa que o endpoint funciona, mas o banco ainda nao possui registros.

Teste o Angular:

```powershell
Invoke-WebRequest http://localhost:4200
```

O resultado esperado e HTTP `200`.

## 6. Compilar o Angular

Para gerar os arquivos de producao:

```powershell
cd C:\Users\ezequ\Downloads\Finshop
npm run build
```

Os arquivos sao gerados em:

`C:\Users\ezequ\Downloads\Finshop\dist\finshop-store`

## Problemas comuns

### Porta 8080 ocupada

Descubra o processo:

```powershell
Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
```

Pare somente o processo identificado pelo Spring Boot. Outra opcao e configurar outra porta no backend:

```powershell
$env:PORT = "8081"
.\mvnw.cmd spring-boot:run
```

Se alterar para `8081`, atualize `API_URL` no frontend:

- `src/app/services/cliente.service.ts`
- `src/app/services/produto.service.ts`

### Porta 3306 recusando conexao

Verifique o MySQL:

```powershell
Get-NetTCPConnection -LocalPort 3306 -ErrorAction SilentlyContinue
Get-Service -Name "*mysql*" -ErrorAction SilentlyContinue
```

Confirme que o banco `vendas` existe e que usuario e senha estao corretos.

### Erro de CORS no navegador

Mantenha as mesmas origens no backend e no navegador.

Padrao correto:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`

### Backend nao encontrado pelo `npm run api`

O arquivo `api\start-api.cmd` procura o backend em uma pasta externa ao Finshop. Confirme o caminho ou atualize a variavel `BACKEND_DIR` no script.

### Angular nao mostra dados

Verifique nesta ordem:

1. O Angular esta aberto em `http://localhost:4200`.
2. O Spring Boot responde em `http://localhost:8080`.
3. O MySQL aceita conexoes na porta `3306`.
4. O banco `vendas` existe.
5. O CORS permite `http://localhost:4200`.
6. O navegador nao esta bloqueando a requisicao.
