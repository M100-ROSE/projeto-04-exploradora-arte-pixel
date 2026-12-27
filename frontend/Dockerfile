# Dockerfile para servir o frontend estático
FROM nginx:alpine

# Copia os arquivos do frontend para o diretório do nginx
COPY . /usr/share/nginx/html

# Expondo a porta 80 (padrão do nginx)
EXPOSE 80

# Comando padrão do nginx
CMD ["nginx", "-g", "daemon off;"]