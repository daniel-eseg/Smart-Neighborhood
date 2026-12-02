# Smart-Neighborhood
Repositório para guardar todas as implementações do projeto de Engenharia de Software: **Smart Neighborhood (Gestão de Comunidades de Bairro)**.

| Pasta | Sprint | Conteúdo |
|---|---|---|
| [`FES - Sprint 07 - Microsserviços/`](FES%20-%20Sprint%2007%20-%20Microsservi%C3%A7os/) | 07 | Arquitetura de microsserviços e 3 serviços Spring Boot (usuários, ocorrências, reservas) |
| [`smart-neighborhood-web/`](smart-neighborhood-web/) | 08 | Aplicação web publicada no **Render**, com **CI/CD no GitHub Actions** |
| [`render.yaml`](render.yaml) | 08 | Blueprint do Render (serviço web + PostgreSQL) |
| [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) | 08 | Pipeline: testes, build Docker e deploy |

Para abrir no **IntelliJ IDEA**, use a pasta raiz: o `pom.xml` daqui importa todos os projetos. O passo a passo de execução, testes e deploy está no [README da aplicação web](smart-neighborhood-web/README.md).
