# Agendamento API

API REST desenvolvida em **Java + Spring Boot** para gerenciamento de agendamentos, aplicando os mesmos conceitos de negócio do meu projeto [Appointment Manager](https://appointment-manager-p44n.vercel.app) (originalmente em React/TypeScript/Supabase), agora implementados em backend Java puro.

🔗 **API em produção (Vercel):** https://agendamento-api-eta.vercel.app/api/clientes
🔗 **Aplicação (frontend):** [Acessar](https://agendamento-api.lovable.app/clientes)


Sistema de agendamento de serviços com três entidades principais: **Cliente**, **Serviço** e **Agendamento**. A regra de negócio central é a **validação de conflito de horário**: o sistema impede que dois agendamentos ativos ocupem o mesmo intervalo de tempo.

## Tecnologias

- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL 17 (Neon), com persistência de dados
- JUnit 5 + Mockito (testes unitários)
- Maven
- Deploy: Vercel Container Runtime (Dockerfile.vercel)

## Arquitetura
```
config/        → Configuração de CORS
model/         → Entidades JPA (Cliente, Servico, Agendamento, StatusAgendamento)
repository/    → Interfaces Spring Data JPA, incluindo consulta de conflito de horário
service/       → Regra de negócio (AgendamentoService)
controller/    → Endpoints REST
exception/    → Exceções customizadas e tratamento global de erros
``` 

## Endpoints principais

| Método | Endpoint                        | Descrição                          |
| ------ | -------------------------------- | ----------------------------------- |
| GET    | /api/clientes                    | Lista clientes                      |
| POST   | /api/clientes                    | Cria cliente                        |
| GET    | /api/servicos                    | Lista serviços                      |
| POST   | /api/servicos                    | Cria serviço                        |
| GET    | /api/agendamentos                | Lista agendamentos                  |
| POST   | /api/agendamentos                | Cria agendamento (valida conflito)  |
| PATCH  | /api/agendamentos/{id}/cancelar  | Cancela um agendamento              |

## Regra de negócio: conflito de horário

Ao criar um agendamento, o `AgendamentoService` consulta o repositório para verificar se já existe algum agendamento **ativo** (não cancelado) cujo intervalo se sobreponha ao novo horário solicitado. Se houver sobreposição, uma `ConflitoHorarioException` é lançada e retornada como HTTP 409 (Conflict).

## Testes

Os testes unitários (`AgendamentoServiceTest`) cobrem:

- Criação de agendamento sem conflito
- Rejeição de agendamento com conflito de horário
- Cálculo correto do horário de término com base na duração do serviço
- Cancelamento de agendamento
- Tratamento de agendamento inexistente

Rodar os testes:
## Como rodar localmente
A aplicação sobe em `http://localhost:8080`. Configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` no ambiente. O schema padrão é `agendamento`.

## Deploy e observações de produção

A API está publicada na Vercel usando o Container Runtime e o `Dockerfile.vercel`. A aplicação utiliza PostgreSQL persistente hospedado no Neon. As credenciais são configuradas como variáveis de ambiente na Vercel; nenhum segredo deve ser versionado no repositório.

## Próximos passos

- Adicionar autenticação (Spring Security)
- Migrar para PostgreSQL em produção
- Endpoint de disponibilidade de horários por serviço
