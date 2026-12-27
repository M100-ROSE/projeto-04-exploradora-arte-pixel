# Exploradora de Arte Pixel

Aplicação web para visualização e gerenciamento de artes pixeladas, com API Go+Gin e frontend estático.

## Stack
- **Frontend**: HTML/CSS/JS puro (sem build) servido por Nginx
- **Backend**: Go + Gin (API REST)
- **Docker**: Compose para backend e frontend

## Estrutura de pastas

```
backend/
  cmd/
    server/           # código principal (main.go)
  pkg/              # pacotes auxiliares
  data/             # (opcional) dados estáticos
  Dockerfile        # imagem para backend (go build)
  go.mod
  go.sum
  README.md
  main.go           # ponto de entrada
  README.md         # este documento
frontend/
  app.js            # lógica JavaScript (fetch)
  index.html
  style.css
  Dockerfile        # imagem nginx para servir o frontend
  README.md
  .gitignore
```

## Como rodar

### Backend (Go + Gin)

```bash
cd backend
go run main.go          # inicia a API em http://localhost:8080
```

### Frontend (HTML/JS)

Sem Docker:
```bash
cd frontend
npx http-server .       # ou python -m http.server 8080
```
Acesse http://localhost:8080 (ou porta que o http-server usar).

Com Docker:
```bash
cd frontend
docker build -t exploradora-pixel .
docker run -p 80:80 exploradora-pixel
```
A aplicação fica disponível em http://localhost (porta 80).

### Variáveis de ambiente

Nenhuma variável sensível é necessária. O backend usa a porta padrão 8080; o frontend usa a porta 80 (nginx) ou a porta que o http-server escolher.

## Docker Compose

```bash
docker compose up --build
```

- **backend**: expõe a porta **8080** (API Go+Gin)  
- **frontend**: expõe a porta **80** (nginx)  

## O que foi testado

- **Backend**: a rota `/api/artes` devolve lista de artes; `/api/artes/{id}` devolve detalhes; todas as rotas funcionam sem erros de conexão.  
- **Frontend**: a aplicação carrega sem erros de rede; o fallback mock exibe 3 artes quando a API está indisponível; o modo demonstração (fallback) foi verificado ao desativar a API.  

> **Observação**: O frontend ainda não foi testado em modo de produção (nginx) dentro do compose; recomenda‑se validar o build após a primeira execução.

## Links úteis

- [Backend README](backend/README.md)  
- [Frontend README](frontend/README.md)  

---

*Este README foi atualizado para refletir a estrutura atual do projeto, incluindo Docker Compose e instruções corretas para execução.*