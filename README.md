# Pense & Precifique: backend

API do Pense & Precifique, com todas as regras de negócio: precificação, orçamento, produção, compras, caixa, agenda, financeiro e WhatsApp.

README do projeto: `../README.md`, na pasta local do Pense & Precifique. Documentação: [Docs-PensePrecifique](https://github.com/Joopbarbosa/Docs-PensePrecifique).

## Tecnologia e dependências

Java 21, Spring Boot 4, PostgreSQL 16, Flyway (migrações) e Maven. Porta 8080, sem prefixo `/api`.

Depende do banco, do [serviço de PDF](https://github.com/Joopbarbosa/Pense-Precifique-PDF) e, quando habilitados, do leitor de nota fiscal, da Evolution (WhatsApp), do Cloudflare R2 (fotos) e da sugestão por IA.

## Como rodar

Pelo `docker-compose.yml` da pasta do projeto:

```
docker compose up -d --build
```

As migrações rodam sozinhas ao iniciar. Em desenvolvimento, a documentação da API fica em http://localhost:8080/swagger-ui.html.

## Como testar

Os testes rodam em contêiner, com banco próprio. Primeiro, a imagem:

```
docker build --target build -t pense-backend-build .
```

O comando completo de execução, com as variáveis, está na seção 1 do [CLAUDE.md](CLAUDE.md). O GitHub roda os testes e o PMD a cada envio (`.github/workflows`).

## Regras para mexer no código

[CLAUDE.md](CLAUDE.md): convenções, onde cada coisa vai e o que não fazer. Migração já enviada não se edita, cria-se outra.
