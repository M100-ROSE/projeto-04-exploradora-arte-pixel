# Frontend - Exploradora de Arte Pixel

SPA em HTML/CSS/JS puro para consumir a API do backend Go+Gin (localhost:8080).

## Como rodar

### Local (sem Docker)

1. Inicie o backend Go+Gin em http://localhost:8080 (ex: `go run main.go`).
2. Abra `frontend/index.html` no navegador ou rode um servidor local:
   ```bash
   npx http-server frontend   # ou python -m http.server 8080 dentro da pasta frontend
   ```
3. Acesse http://localhost:8080 (ou porta que o http-server usar).

### Com Docker

```bash
# Build da imagem
docker build -t exploradora-pixel .

# Rode o container
docker run -p 80:80 exploradora-pixel
```

O container expõe a porta 80 (nginx) e serve os arquivos estáticos do frontend.
O backend deve estar acessível em http://localhost:8080 dentro do container ou
por meio de rede Docker compartilhada.

## Estrutura de arquivos

- `index.html` - Layout e navegação entre telas
- `style.css` - Estilização global
- `app.js` - Lógica fetch API + fallback mock
- `Dockerfile` - Imagem nginx para servir o frontend estático
- `.gitignore` - Ignora dependências e arquivos sensíveis

## Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | /api/artes?autor=&busca= | Lista de artes com filtros |
| GET | /api/artes/{id} | Detalhes da arte (curtidas/comentários) |
| POST | /api/artes | Criar nova arte |
| POST | /api/artes/{id}/curtidas | Curtir arte |
| GET | /api/galeria/destaques | Galeria de destaques |
| POST | /api/artes/{id}/exportar | Exportar arte |

## Fallback mock

Caso a API em http://localhost:8080 não esteja disponível, o front-end
exibe automaticamente 3 artes de exemplo (Cogumelo, Espada, Paisagem) e
mostra um aviso no console (`console.warn`). Isso garante que a aplicação
continue funcional durante o desenvolvimento.