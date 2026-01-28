# 🎓 EXPLICAÇÃO COMPLETA DO CRUD - Sistema de Agendamento

## 📚 Índice
1. [Arquitetura do Projeto](#arquitetura)
2. [Models (Entidades)](#models)
3. [Repositories (Acesso a Dados)](#repositories)
4. [DTOs (Transferência de Dados)](#dtos)
5. [Services (Lógica de Negócio)](#services)
6. [Controllers (Endpoints da API)](#controllers)
7. [Exception Handling (Tratamento de Erros)](#exceptions)
8. [Fluxo Completo de um Request](#fluxo)

---

## <a name="arquitetura"></a>🏗️ ARQUITETURA DO PROJETO

A arquitetura segue o padrão **MVC** (Model-View-Controller) com separação clara de responsabilidades:

```
┌─────────────┐
│ Controller  │ ← Recebe requisições HTTP
└──────┬──────┘
       │
┌──────▼──────┐
│  Service    │ ← Contém a lógica de negócio
└──────┬──────┘
       │
┌──────▼──────┐
│ Repository  │ ← Acessa o banco de dados
└──────┬──────┘
       │
┌──────▼──────┐
│  Database   │ ← Banco de dados H2/MySQL
└─────────────┘
```

### Vantagens desta arquitetura:
- **Separação de responsabilidades**: Cada camada faz apenas um trabalho
- **Facilidade de teste**: Cada camada pode ser testada isoladamente
- **Reutilização de código**: Services podem ser usados por múltiplos controllers
- **Manutenibilidade**: Mudanças em uma camada não afetam as outras

---

## <a name="models"></a>📋 MODELS (ENTIDADES)

Os Models representam as tabelas do banco de dados. São as classes que mapeiam diretamente para as tabelas.

### **Model: User (Usuário)**

```java
@Entity
@Table(name= "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
```

**Explicação:**
- `@Entity`: Marca esta classe como uma entidade JPA (será mapeada para uma tabela)
- `@Table(name="users")`: Define o nome da tabela no banco de dados
- `@Id`: Define que este campo é a chave primária
- `@GeneratedValue(strategy = GenerationType.IDENTITY)`: Gera automaticamente o ID (auto-increment)
- `private Long id`: Armazena o identificador único do usuário

```java
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
```

**Explicação:**
- `@Column(nullable = false)`: A coluna não pode ser nula (obrigatória)
- `unique = true` no email: Garante que não há dois usuários com o mesmo email
- `name` e `email`: Dados básicos do usuário

```java
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType type;

    public enum UserType {
        CLIENT,      // Cliente que marca agendamentos
        PROVIDER     // Prestador de serviço que atende agendamentos
    }
```

**Explicação:**
- `@Enumerated(EnumType.STRING)`: Armazena o enum como texto no banco ("CLIENT" ou "PROVIDER")
- `UserType`: É um enum que define apenas dois tipos de usuários possíveis
- Isso garante que não há valores inválidos (tipo o usuário colocar "ADMIN" indevidamente)

```java
    protected User() {}  // Construtor vazio protegido (requerido pelo JPA)

    public User(String name, String email, UserType type) {
        this.name = name;
        this.email = email;
        this.type = type;
    }
```

**Explicação:**
- `protected User()`: Construtor vazio requerido pelo JPA/Hibernate para reconstruir objetos do banco
- Segundo construtor: Permite criar um usuário com dados, mais amigável para usar no código

```java
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public UserType getType() { return type; }
```

**Explicação (Getters e Setters):**
- `Getters` (get*): Retornam o valor de um atributo
- `Setters` (set*): Modificam o valor de um atributo
- São necessários para acessar e modificar dados de forma controlada
- Note que não há `setType()` porque o tipo não pode ser alterado após criação

```java
    public boolean isClient() { return this.type == UserType.CLIENT; }
    public boolean isProvider() { return this.type == UserType.PROVIDER; }
```

**Explicação:**
- Métodos de conveniência que retornam `true` ou `false`
- Facilitam validações no código (ex: `if (user.isProvider())` é mais legível que `if (user.getType() == UserType.PROVIDER)`)

---

### **Model: Appointment (Agendamento)**

```java
@Entity
@Table(name="appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate date;  // Data do agendamento (ex: 2026-01-28)
    
    @Column(nullable = false)
    private LocalTime hour;  // Hora do agendamento (ex: 14:30)
```

**Explicação:**
- `LocalDate` e `LocalTime`: Classes Java para trabalhar com datas e horas de forma segura
- Armazenam a data e hora do agendamento separadamente

```java
    @ManyToOne
    @JoinColumn(name="client_id", nullable=false)
    private User client;

    @ManyToOne
    @JoinColumn(name="provider_id", nullable = false)
    private User provider;
```

**Explicação - Relacionamento ManyToOne:**
- `@ManyToOne`: Muitos agendamentos podem ter um mesmo usuário (cliente ou prestador)
- `@JoinColumn`: Define a coluna estrangeira que conecta as tabelas
  - Cria `client_id` na tabela de agendamentos
  - Cria `provider_id` na tabela de agendamentos
- `nullable=false`: Todo agendamento DEVE ter um cliente e um prestador

**Visualização do banco:**
```
┌─────────────────────┐         ┌──────────────┐
│   appointments      │         │    users     │
├─────────────────────┤         ├──────────────┤
│ id (PK)             │         │ id (PK)      │
│ date                │         │ name         │
│ hour                │    ┌────│ email        │
│ client_id (FK)  ────┼────┘    │ type         │
│ provider_id (FK)────┼────┐    └──────────────┘
└─────────────────────┘    └─────────┘
```

---

## <a name="repositories"></a>🗄️ REPOSITORIES (ACESSO A DADOS)

Os Repositories são interfaces que herdam de `JpaRepository` e fornecem métodos para acessar o banco de dados.

### **UserRepository**

```java
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findAllByType(UserType type);
}
```

**Explicação:**

1. **`extends JpaRepository<User, Long>`**: Herda métodos prontos do Spring Data
   - `<User, Long>`: Trabalha com a entidade `User` e sua chave primária é `Long`
   - Métodos automáticos fornecidos:
     - `save(User)`: Insere ou atualiza um usuário
     - `findById(Long)`: Busca um usuário por ID
     - `findAll()`: Retorna todos os usuários
     - `deleteById(Long)`: Delete um usuário por ID
     - `existsById(Long)`: Verifica se um usuário existe

2. **`List<User> findAllByType(UserType type)`**: Método customizado
   - Spring Data interpreta o nome do método automaticamente
   - `findAll`: Busca todos
   - `By`: Onde
   - `Type`: O campo `type`
   - Equivalente a SQL: `SELECT * FROM users WHERE type = ?`
   - Retorna uma `List<User>` de todos os usuários do tipo especificado

**Como funciona a mágica:**
```
Método: findAllByType(UserType.CLIENT)
         ↓
Spring Data lê o nome e gera:
         ↓
SELECT * FROM users WHERE type = 'CLIENT'
```

---

### **AppointmentRepository**

```java
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByProviderIdAndDateAndHour(Long providerId, LocalDate date, LocalTime hour);
}
```

**Explicação:**

1. Método customizado: `existsByProviderIdAndDateAndHour(...)`
   - `existsBy`: Retorna `true` se existe, `false` caso contrário
   - `ProviderId`: Campo `provider.id`
   - `And`: E
   - `Date`: Campo `date`
   - `And`: E
   - `Hour`: Campo `hour`

2. **Propósito:** Verificar se um prestador já tem agendamento naquela data e hora
   - Evita conflitos de horário
   - SQL gerado: `SELECT EXISTS(SELECT 1 FROM appointments WHERE provider_id = ? AND date = ? AND hour = ?)`

---

## <a name="dtos"></a>📤 DTOs (DATA TRANSFER OBJECTS)

DTOs são classes que definem o formato dos dados que entram e saem da API. Eles separam os dados da entidade do que é enviado para o cliente.

### **Por que usar DTOs?**

- **Segurança**: Você não expõe campos sensíveis do banco
- **Validação**: Valida os dados no DTO, não na entidade
- **Flexibilidade**: Pode enviar dados diferentes para diferentes clientes
- **Exemplo**: Não quer enviar a senha do usuário em respostas

### **CreateUserDTO (DTO de Criação)**

```java
public record CreateUserDTO(
    String name,
    String email,
    User.UserType type
) {}
```

**Explicação:**
- `record`: Java 14+, forma concisa de criar uma classe immutable com getters automáticos
- Equivalente a:
```java
public class CreateUserDTO {
    private final String name;
    private final String email;
    private final User.UserType type;
    
    public CreateUserDTO(String name, String email, User.UserType type) {
        this.name = name;
        this.email = email;
        this.type = type;
    }
    
    public String name() { return name; }
    public String email() { return email; }
    public User.UserType type() { return type; }
}
```

- **Uso**: Recebe dados quando cliente faz POST para criar usuário
- **Exemplo JSON** que o cliente envia:
```json
{
    "name": "João Silva",
    "email": "joao@email.com",
    "type": "CLIENT"
}
```

### **UpdateUserDTO (DTO de Atualização)**

```java
public record UpdateUserDTO(
    String name,
    String email
) {}
```

**Explicação:**
- Semelhante ao CreateUserDTO mas **não tem o campo `type`**
- Porque o tipo de usuário não pode ser alterado após criação
- **Exemplo JSON** que o cliente envia para atualizar:
```json
{
    "name": "João Silva Santos",
    "email": "joao.silva@email.com"
}
```

### **UserResponseDTO (DTO de Resposta)**

```java
public record UserResponseDTO(
    Long id,
    String name,
    String email,
    User.UserType type
) {}
```

**Explicação:**
- **Uso**: Envia dados para o cliente após criar/buscar usuário
- **Exemplo JSON** que o servidor responde:
```json
{
    "id": 1,
    "name": "João Silva",
    "email": "joao@email.com",
    "type": "CLIENT"
}
```

### **CreateAppointmentDTO**

```java
public record CreateAppointmentDTO(
    Long clientId,
    Long providerId,
    LocalDate date,
    LocalTime hour
) {}
```

**Explicação:**
- **clientId e providerId**: IDs dos usuários, não os objetos User inteiros
- **Por que assim?**: Cliente não precisa enviar todos os dados do usuário, só o ID
- **Exemplo JSON**:
```json
{
    "clientId": 1,
    "providerId": 2,
    "date": "2026-02-28",
    "hour": "14:30"
}
```

### **UpdateAppointmentDTO**

```java
public record UpdateAppointmentDTO(
    Long clientId,
    Long providerId,
    LocalDate date,
    LocalTime hour
) {}
```

**Explicação:**
- Permite atualizar todas as informações do agendamento

### **AppointmentResponseDTO**

```java
public record AppointmentResponseDTO(
    Long id,
    LocalDate date,
    LocalTime hour,
    Long clientId,
    Long providerId
) {}
```

**Explicação:**
- Retorna o agendamento ao cliente
- Usa IDs em vez de objetos User completos para manter a resposta simples

---

## <a name="services"></a>⚙️ SERVICES (LÓGICA DE NEGÓCIO)

Services contêm toda a lógica de negócio da aplicação. Eles orquestram as operações e validações.

### **UserService**

#### **Injeção de Dependência**

```java
@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }
```

**Explicação:**
- `@Service`: Marca como componente Spring (será gerenciado pelo container)
- `private final UserRepository repository`: Não pode ser modificado após inicialização
- **Construtor com parâmetro**: Spring injeta automaticamente o `UserRepository`
- `Logger`: Registra informações para debug e monitoramento

**Por que injetar dependências?**
```
// ❌ RUIM - Criar a dependência aqui
UserService service = new UserService();
UserRepository repository = new UserRepository();

// ✅ BOM - Spring injeta automaticamente
public UserService(UserRepository repository) {
    this.repository = repository;
}
```

#### **Método: save (CREATE)**

```java
public User save(CreateUserDTO dto) {
    logger.info("Creating new user with email: {}", dto.email());
    User user = new User(dto.name(), dto.email(), dto.type());
    return repository.save(user);
}
```

**Explicação passo a passo:**

1. `logger.info(...)`: Registra que um novo usuário está sendo criado (para auditoria)
2. `new User(...)`: Cria um novo objeto User a partir dos dados do DTO
3. `repository.save(user)`: Insere o usuário no banco de dados
4. `return`: Retorna o usuário salvo (agora com o ID gerado)

**Fluxo:**
```
DTO recebido                Controller
{                                ↓
  name: "João",      ──→  UserService.save(dto)
  email: "joão@"                 ↓
  type: CLIENT            Valida e cria User
}                               ↓
                       repository.save(user)
                               ↓
                         INSERT INTO users...
                               ↓
                         Retorna usuário com ID
```

#### **Método: findById (READ)**

```java
public User findById(Long id) {
    logger.info("Fetching user with id: {}", id);
    return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
}
```

**Explicação:**

1. `repository.findById(id)`: Busca no banco, retorna um `Optional<User>`
   - `Optional`: Pode conter um valor ou estar vazio
   
2. `.orElseThrow(...)`: 
   - Se encontrou (Optional não vazio): Retorna o User
   - Se não encontrou (Optional vazio): Lança uma exceção

3. `ResourceNotFoundException(mensagem)`: Exceção customizada (veja exceptions depois)

**Por que Optional?**
```
// ❌ RUIM - Pode retornar null
User user = repository.findById(id);  // Se não encontra, retorna null
user.getName();  // ☠️ NullPointerException!

// ✅ BOM - Força tratar o caso de não encontrado
repository.findById(id)
    .orElseThrow(() -> new Exception("Not found"));
```

#### **Método: deleteUserById (DELETE)**

```java
public void deleteUserById(Long id) {
    logger.info("Deleting user with id: {}", id);
    if (!repository.existsById(id)) {
        throw new ResourceNotFoundException("User not found with id: " + id);
    }
    repository.deleteById(id);
}
```

**Explicação:**

1. `repository.existsById(id)`: Verifica se o usuário existe
   - Retorna `true` se existe, `false` se não
   
2. `if (!repository.existsById(id))`: Se NÃO existe
   - Lança exceção (não tenta deletar o que não existe)
   
3. `repository.deleteById(id)`: Deleta o usuário

**Validação importante:**
- Não deixa deletar um usuário que não existe
- Evita que o DELETE execute no banco sem necessidade

#### **Método: update (UPDATE)**

```java
public User update(Long id, UpdateUserDTO dto) {
    logger.info("Updating user with id: {}", id);
    User user = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    user.setName(dto.name());
    user.setEmail(dto.email());
    return repository.save(user);
}
```

**Explicação:**

1. Busca o usuário existente (lança exceção se não encontra)
2. Modifica os campos com os novos dados
3. Salva novamente no banco (UPDATE automático)

**Importante:**
- `repository.save()` faz tanto INSERT quanto UPDATE
- Se o objeto tem ID, ele atualiza
- Se o objeto não tem ID (é novo), ele insere

#### **Métodos: Listar por tipo**

```java
public List<User> listAllClients() {
    logger.info("Fetching all clients");
    return repository.findAllByType(UserType.CLIENT);
}

public List<User> listAllProviders() {
    logger.info("Fetching all providers");
    return repository.findAllByType(UserType.PROVIDER);
}

public List<User> listAllUsers() {
    logger.info("Fetching all users");
    return repository.findAll();
}
```

**Explicação:**
- `findAllByType(UserType.CLIENT)`: Busca só clientes
- `findAllByType(UserType.PROVIDER)`: Busca só prestadores
- `findAll()`: Busca todos (método padrão do JpaRepository)

---

### **AppointmentService**

É mais complexo porque envolve validações de negócio.

#### **Injeção de Dependências**

```java
@Service
public class AppointmentService {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }
```

**Explicação:**
- Precisa de ambos os repositories (Appointment e User)
- Ambas são injetadas automaticamente pelo Spring

#### **Método: verifyAppointmentPast (Validação)**

```java
public void verifyAppointmentPast(LocalDate date, LocalTime hour) {
    LocalDateTime appointmentDateTime = LocalDateTime.of(date, hour);
    if (appointmentDateTime.isBefore(LocalDateTime.now())) {
        logger.warn("Attempted to create appointment in the past: {}", appointmentDateTime);
        throw new InvalidAppointmentException("Appointments cannot be made in the past");
    }
}
```

**Explicação:**

1. `LocalDateTime.of(date, hour)`: Combina data e hora em um único objeto
   - Exemplo: 2026-01-28 14:30
   
2. `LocalDateTime.now()`: Obtém a data e hora atual
   - Exemplo: 2026-01-28 10:00 (agora)
   
3. `isBefore(...)`: Verifica se o agendamento é antes de agora
   - Se sim → Lança exceção (não pode agendar no passado)
   - Se não → Passa (agendamento é no futuro)

**Lógica:**
```
Data agendada: 2026-01-28 14:30
Horário atual:  2026-01-28 10:00

14:30 > 10:00? SIM ✅ Pode agendar

---

Data agendada: 2026-01-28 08:00
Horário atual:  2026-01-28 10:00

08:00 < 10:00? SIM ❌ Não pode! Já passou!
```

#### **Método: verifyProviderAppointment (Validação)**

```java
public void verifyProviderAppointment(Long providerId, LocalDate date, LocalTime hour) {
    boolean exists = appointmentRepository
            .existsByProviderIdAndDateAndHour(providerId, date, hour);

    if (exists) {
        logger.warn("Provider {} already has appointment on {} at {}", providerId, date, hour);
        throw new InvalidAppointmentException("This provider already has an appointment at this time");
    }
}
```

**Explicação:**

1. `appointmentRepository.existsByProviderIdAndDateAndHour(...)`: Verifica se já existe um agendamento
   - Mesmo prestador
   - Mesma data
   - Mesma hora
   
2. `if (exists)`: Se já existe
   - Lança exceção (conflito de horário)
   
3. Se não existe: Passa validação

**Caso de uso:**
```
Prestador: João (ID 5)
Data: 2026-02-28
Hora: 14:30

Existe outro agendamento para João em 2026-02-28 às 14:30?
NÃO → Pode agendar ✅
SIM → Conflito! João já tem algo nessa hora ❌
```

#### **Método: save (CREATE com validações)**

```java
public Appointment save(CreateAppointmentDTO dto) {
    logger.info("Creating appointment for client {} with provider {}", dto.clientId(), dto.providerId());
    
    User client = userRepository.findById(dto.clientId())
            .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

    User provider = userRepository.findById(dto.providerId())
            .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

    verifyAppointmentPast(dto.date(), dto.hour());
    verifyProviderAppointment(provider.getId(), dto.date(), dto.hour());

    Appointment appointment = new Appointment(dto.date(), dto.hour(), client, provider);
    return appointmentRepository.save(appointment);
}
```

**Explicação passo a passo:**

1. **Buscar usuários:**
   ```java
   User client = userRepository.findById(dto.clientId())
           .orElseThrow(...);  // Se não existe, lança exceção
   ```
   - Valida que o cliente existe
   - Valida que o prestador existe

2. **Validações de negócio:**
   ```java
   verifyAppointmentPast(dto.date(), dto.hour());
   ```
   - Não pode agendar no passado
   
   ```java
   verifyProviderAppointment(provider.getId(), dto.date(), dto.hour());
   ```
   - Prestador não pode ter dois agendamentos na mesma hora

3. **Criar e salvar:**
   ```java
   Appointment appointment = new Appointment(dto.date(), dto.hour(), client, provider);
   return appointmentRepository.save(appointment);
   ```

**Fluxo completo:**
```
Cliente envia:
{
    "clientId": 1,
    "providerId": 2,
    "date": "2026-02-28",
    "hour": "14:30"
}
        ↓
1. Busca cliente com ID 1 - ENCONTRADO ✅
        ↓
2. Busca prestador com ID 2 - ENCONTRADO ✅
        ↓
3. Verifica se 2026-02-28 14:30 é no futuro - SIM ✅
        ↓
4. Verifica se prestador 2 já tem algo em 2026-02-28 14:30 - NÃO ✅
        ↓
5. Cria Appointment e salva no banco
        ↓
Retorna o agendamento criado com ID
```

#### **Outros métodos (READ, DELETE)**

```java
public Appointment findById(Long id) {
    logger.info("Fetching appointment with id: {}", id);
    return appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
}

public void deleteAppointmentById(Long id) {
    logger.info("Deleting appointment with id: {}", id);
    if (!appointmentRepository.existsById(id)) {
        throw new ResourceNotFoundException("Appointment not found with id: " + id);
    }
    appointmentRepository.deleteById(id);
}

public Appointment update(Long id, UpdateAppointmentDTO dto) {
    logger.info("Updating appointment with id: {}", id);
    
    Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

    User client = userRepository.findById(dto.clientId())
            .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

    User provider = userRepository.findById(dto.providerId())
            .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

    verifyAppointmentPast(dto.date(), dto.hour());
    verifyProviderAppointment(dto.providerId(), dto.date(), dto.hour());

    appointment.setDate(dto.date());
    appointment.setHour(dto.hour());
    appointment.setClient(client);
    appointment.setProvider(provider);

    return appointmentRepository.save(appointment);
}
```

**Explicação:**
- Similar ao UserService
- UPDATE executa todas as validações novamente

---

## <a name="controllers"></a>🌐 CONTROLLERS (ENDPOINTS DA API)

Controllers recebem requisições HTTP e chamam os Services para processar.

### **UserController**

#### **Injeção e estrutura**

```java
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }
```

**Explicação:**
- `@RestController`: Marca como controller que retorna JSON (não HTML)
- `@RequestMapping("/users")`: Todos os endpoints começam com `/users`
- `private final UserService service`: Injeta o service

#### **POST - Criar usuário**

```java
@PostMapping
public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody CreateUserDTO dto) {
    User user = service.save(dto);
    UserResponseDTO response = new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getType()
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

**Explicação:**

1. **`@PostMapping`**: Mapeia para `POST /users`
   - POST = Criar novo recurso
   
2. **`@Valid @RequestBody CreateUserDTO dto`**:
   - `@RequestBody`: Converte JSON da requisição para objeto Java
   - `@Valid`: Valida os dados conforme definido no DTO
   - `dto`: Objeto com name, email, type
   
   **Exemplo de JSON recebido:**
   ```json
   {
       "name": "João Silva",
       "email": "joao@email.com",
       "type": "CLIENT"
   }
   ```

3. **`User user = service.save(dto)`**: Chama o service para salvar

4. **Construir resposta:**
   ```java
   UserResponseDTO response = new UserResponseDTO(
       user.getId(),      // ID gerado pelo banco
       user.getName(),
       user.getEmail(),
       user.getType()
   );
   ```

5. **`ResponseEntity.status(HttpStatus.CREATED).body(response)`**:
   - `CREATED`: Retorna status HTTP 201 (sucesso ao criar)
   - `.body(response)`: Converte o DTO para JSON e envia

**Resposta completa HTTP:**
```
HTTP/1.1 201 CREATED
Content-Type: application/json

{
    "id": 1,
    "name": "João Silva",
    "email": "joao@email.com",
    "type": "CLIENT"
}
```

#### **GET - Buscar um usuário**

```java
@GetMapping("/{id}")
public ResponseEntity<UserResponseDTO> getById(@PathVariable Long id) {
    User user = service.findById(id);
    UserResponseDTO response = new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getType()
    );
    return ResponseEntity.ok(response);
}
```

**Explicação:**

1. **`@GetMapping("/{id}")`**: Mapeia para `GET /users/{id}`
   - `{id}`: Placeholder que pode ser qualquer número
   - Exemplo: `GET /users/1`, `GET /users/42`
   
2. **`@PathVariable Long id`**:
   - `@PathVariable`: Extrai `{id}` da URL
   - Exemplo: `GET /users/5` → `id = 5`
   
3. **`service.findById(id)`**: Busca o usuário
   - Se não encontra, lança `ResourceNotFoundException`
   
4. **`ResponseEntity.ok(response)`**:
   - `.ok()`: Retorna status HTTP 200 (sucesso)
   - `.body(response)`: Envia o usuário como JSON

**Requisição e resposta:**
```
Requisição:
GET /users/1 HTTP/1.1

Resposta:
HTTP/1.1 200 OK

{
    "id": 1,
    "name": "João Silva",
    "email": "joao@email.com",
    "type": "CLIENT"
}
```

#### **PUT - Atualizar usuário**

```java
@PutMapping("/{id}")
public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO dto) {
    User user = service.update(id, dto);
    UserResponseDTO response = new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getType()
    );
    return ResponseEntity.ok(response);
}
```

**Explicação:**

1. **`@PutMapping("/{id}")`**: Mapeia para `PUT /users/{id}`
   - PUT = Atualizar recurso existente
   
2. **Recebe dois parâmetros:**
   - `@PathVariable Long id`: ID da URL
   - `@RequestBody UpdateUserDTO dto`: Dados atualizados do body

3. **`service.update(id, dto)`**: Atualiza no banco

4. **Retorna o usuário atualizado**

**Requisição e resposta:**
```
Requisição:
PUT /users/1 HTTP/1.1
Content-Type: application/json

{
    "name": "João Silva Santos",
    "email": "joao.silva@email.com"
}

Resposta:
HTTP/1.1 200 OK

{
    "id": 1,
    "name": "João Silva Santos",
    "email": "joao.silva@email.com",
    "type": "CLIENT"
}
```

#### **DELETE - Deletar usuário**

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.deleteUserById(id);
    return ResponseEntity.noContent().build();
}
```

**Explicação:**

1. **`@DeleteMapping("/{id}")`**: Mapeia para `DELETE /users/{id}`
   - DELETE = Remover recurso
   
2. **`service.deleteUserById(id)`**: Deleta do banco

3. **`ResponseEntity.noContent().build()`**:
   - `.noContent()`: Retorna status HTTP 204 (sucesso sem conteúdo)
   - `.build()`: Constrói a resposta vazia

**Requisição e resposta:**
```
Requisição:
DELETE /users/1 HTTP/1.1

Resposta:
HTTP/1.1 204 No Content

(corpo vazio)
```

#### **GET - Listar todos**

```java
@GetMapping("/ListAll")
public List<User> listUser() {
    return service.listAllUsers();
}

@GetMapping("/ListClient")
public List<User> listClient() {
    return service.listAllClients();
}

@GetMapping("/ListProvider")
public List<User> listProvider() {
    return service.listAllProviders();
}
```

**Explicação:**

1. **`GET /users/ListAll`**: Retorna todos os usuários

2. **`GET /users/ListClient`**: Retorna só clientes

3. **`GET /users/ListProvider`**: Retorna só prestadores

**Resposta:**
```json
[
    {
        "id": 1,
        "name": "João",
        "email": "joao@email.com",
        "type": "CLIENT"
    },
    {
        "id": 2,
        "name": "Maria",
        "email": "maria@email.com",
        "type": "PROVIDER"
    }
]
```

---

### **AppointmentController**

Segue o mesmo padrão do UserController, mas usa AppointmentResponseDTO:

```java
@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> create(@Valid @RequestBody CreateAppointmentDTO dto) {
        Appointment appointment = service.save(dto);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> getById(@PathVariable Long id) {
        Appointment appointment = service.findById(id);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateAppointmentDTO dto) {
        Appointment appointment = service.update(id, dto);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAppointmentById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<Appointment> listAll() {
        return service.listAll();
    }
}
```

**Principais diferenças:**
- Usa `AppointmentResponseDTO` em vez de `UserResponseDTO`
- Converte `appointment.getClient().getId()` e `appointment.getProvider().getId()` para os IDs na resposta

---

## <a name="exceptions"></a>❌ EXCEPTION HANDLING (TRATAMENTO DE ERROS)

### **ResourceNotFoundException**

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

**Explicação:**
- Extende `RuntimeException`: É uma exceção não verificada (unchecked)
- Lançada quando um recurso (usuário, agendamento) não é encontrado
- `RuntimeException`: Não precisa declarar na assinatura do método

### **InvalidAppointmentException**

```java
public class InvalidAppointmentException extends RuntimeException {
    public InvalidAppointmentException(String message) {
        super(message);
    }
}
```

**Explicação:**
- Lançada quando há problema com a validação do agendamento
- Exemplo: Agendar no passado, conflito de horário

### **GlobalExceptionHandler**

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
            404,
            ex.getMessage(),
            System.currentTimeMillis()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(InvalidAppointmentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAppointment(InvalidAppointmentException ex) {
        ErrorResponse error = new ErrorResponse(
            400,
            ex.getMessage(),
            System.currentTimeMillis()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        ErrorResponse error = new ErrorResponse(
            400,
            "Validation failed",
            System.currentTimeMillis()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
```

**Explicação:**

1. **`@RestControllerAdvice`**: Intercepta exceções de todos os controllers

2. **`@ExceptionHandler(ResourceNotFoundException.class)`**:
   - Quando `ResourceNotFoundException` é lançada
   - Retorna HTTP 404 (Not Found)
   - Exemplo: Usuário solicitado não existe

3. **`@ExceptionHandler(InvalidAppointmentException.class)`**:
   - Quando `InvalidAppointmentException` é lançada
   - Retorna HTTP 400 (Bad Request)
   - Exemplo: Tentar agendar no passado

4. **`@ExceptionHandler(MethodArgumentNotValidException.class)`**:
   - Quando validação do `@Valid` falha
   - Retorna HTTP 400
   - Exemplo: Email vazio quando deveria ser preenchido

### **ErrorResponse**

```java
public record ErrorResponse(
    int status,
    String message,
    long timestamp
) {}
```

**Explicação:**
- DTO que padroniza a resposta de erro
- `status`: Código HTTP (404, 400, 500, etc)
- `message`: Mensagem de erro descritiva
- `timestamp`: Hora que o erro ocorreu

**Exemplo de resposta de erro:**
```json
{
    "status": 404,
    "message": "User not found with id: 999",
    "timestamp": 1643382800000
}
```

---

## <a name="fluxo"></a>🔄 FLUXO COMPLETO DE UM REQUEST

### **Exemplo 1: Criar um usuário**

```
1. CLIENTE ENVIA REQUEST
   POST http://localhost:8080/users
   Content-Type: application/json
   
   {
       "name": "João Silva",
       "email": "joao@email.com",
       "type": "CLIENT"
   }

2. CONTROLLER RECEBE
   ↓
   UserController.create(dto)
   
   - @PostMapping intercepta a requisição POST
   - @RequestBody converte JSON para CreateUserDTO
   - @Valid valida os dados

3. SERVICE PROCESSA
   ↓
   UserService.save(dto)
   
   - Cria novo objeto User
   - Registra no logger
   - Chama repository

4. REPOSITORY ACESSA BANCO
   ↓
   UserRepository.save(user)
   
   - Executa: INSERT INTO users (name, email, type) VALUES (...)
   - Banco gera o ID (auto-increment)
   - Retorna o User com ID preenchido

5. CONTROLLER FORMATA RESPOSTA
   ↓
   UserResponseDTO response = new UserResponseDTO(...)
   
   - Cria o DTO com os dados
   - Retorna HTTP 201 CREATED

6. CLIENTE RECEBE RESPOSTA
   HTTP/1.1 201 CREATED
   Content-Type: application/json
   
   {
       "id": 1,
       "name": "João Silva",
       "email": "joao@email.com",
       "type": "CLIENT"
   }
```

---

### **Exemplo 2: Agendar um appointment**

```
1. CLIENTE ENVIA REQUEST
   POST http://localhost:8080/appointments
   Content-Type: application/json
   
   {
       "clientId": 1,
       "providerId": 2,
       "date": "2026-02-28",
       "hour": "14:30"
   }

2. CONTROLLER RECEBE
   ↓
   AppointmentController.create(dto)

3. SERVICE PROCESSA COM VALIDAÇÕES
   ↓
   AppointmentService.save(dto)
   
   3a. Busca o cliente:
       SELECT * FROM users WHERE id = 1
       ✅ Encontrado
   
   3b. Busca o prestador:
       SELECT * FROM users WHERE id = 2
       ✅ Encontrado
   
   3c. Valida data/hora no passado:
       Data agendada: 2026-02-28 14:30
       Hora atual: 2026-01-28 10:00
       14:30 > 10:00? ✅ SIM, é futuro
   
   3d. Valida conflito de horário:
       SELECT EXISTS(
           SELECT 1 FROM appointments 
           WHERE provider_id = 2 
           AND date = '2026-02-28'
           AND hour = '14:30'
       )
       ✅ Não existe = pode agendar
   
   3e. Cria o agendamento:
       new Appointment(date, hour, client, provider)

4. REPOSITORY SALVA
   ↓
   AppointmentRepository.save(appointment)
   
   INSERT INTO appointments (date, hour, client_id, provider_id)
   VALUES ('2026-02-28', '14:30', 1, 2)

5. CONTROLLER FORMATA RESPOSTA
   ↓
   AppointmentResponseDTO response = new AppointmentResponseDTO(
       1,          // ID do agendamento
       date,
       hour,
       1,          // ID do cliente
       2           // ID do prestador
   )

6. CLIENTE RECEBE RESPOSTA
   HTTP/1.1 201 CREATED
   
   {
       "id": 1,
       "date": "2026-02-28",
       "hour": "14:30",
       "clientId": 1,
       "providerId": 2
   }
```

---

### **Exemplo 3: Erro - Agendar agendamento duplicado**

```
1. CLIENTE TENTA AGENDAR NOVAMENTE
   POST http://localhost:8080/appointments
   
   {
       "clientId": 3,
       "providerId": 2,
       "date": "2026-02-28",
       "hour": "14:30"      ← MESMO HORÁRIO DO PRESTADOR 2
   }

2. SERVICE VALIDA
   ↓
   AppointmentService.save(dto)
   
   2a. Valida clientes/prestadores: ✅ OK
   
   2b. Valida data no passado: ✅ OK
   
   2c. Valida conflito:
       SELECT EXISTS(
           SELECT 1 FROM appointments 
           WHERE provider_id = 2 
           AND date = '2026-02-28'
           AND hour = '14:30'
       )
       ❌ JÁ EXISTE!
       
       Lança: InvalidAppointmentException(
           "This provider already has an appointment at this time"
       )

3. EXCEPTION HANDLER INTERCEPTA
   ↓
   GlobalExceptionHandler.handleInvalidAppointment(ex)
   
   Cria: ErrorResponse(
       status: 400,
       message: "This provider already has an appointment at this time",
       timestamp: 1643382800000
   )

4. CLIENTE RECEBE ERRO
   HTTP/1.1 400 Bad Request
   Content-Type: application/json
   
   {
       "status": 400,
       "message": "This provider already has an appointment at this time",
       "timestamp": 1643382800000
   }
```

---

## 📝 RESUMO DAS OPERAÇÕES CRUD

| Operação | Método HTTP | Endpoint | O que faz |
|----------|-------------|----------|-----------|
| **CREATE** | POST | `/users` | Cria novo usuário |
| **READ** | GET | `/users/{id}` | Busca usuário por ID |
| **UPDATE** | PUT | `/users/{id}` | Atualiza usuário |
| **DELETE** | DELETE | `/users/{id}` | Deleta usuário |
| **LIST** | GET | `/users/ListAll` | Lista todos usuários |
| **LIST CLIENT** | GET | `/users/ListClient` | Lista só clientes |
| **LIST PROVIDER** | GET | `/users/ListProvider` | Lista só prestadores |

---

## 🎯 PRINCIPAIS CONCEITOS APRENDIDOS

1. **Injeção de Dependência**: Spring injeta automaticamente os repositories nos services
2. **DTOs**: Separam dados internos do banco dos dados enviados/recebidos da API
3. **Services**: Contêm toda a lógica de negócio (validações, processamento)
4. **Repositories**: Abstraem o acesso ao banco de dados
5. **Controllers**: Recebem requisições HTTP e chamam services
6. **Validações**: Verificam se os dados são válidos antes de salvar
7. **Exception Handling**: Tratam erros de forma consistente
8. **ResponseEntity**: Constrói respostas HTTP com status e corpo

---

**Parabéns por chegar até aqui! Você agora entende o CRUD completo! 🎉**
