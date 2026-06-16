# Calculadora de IMC

Aplicacao Java para calculo do Indice de Massa Corporal (IMC) com interface grafica, construida seguindo os principios de Domain-Driven Design (DDD) e com cobertura de testes unitarios via JUnit 5 e Mockito.

---

## Sumario

1. [Visao Geral](#visao-geral)
2. [Tecnologias Utilizadas](#tecnologias-utilizadas)
3. [Como Executar](#como-executar)
4. [Arquitetura: Domain-Driven Design](#arquitetura-domain-driven-design)
5. [Estrutura de Diretorios](#estrutura-de-diretorios)
6. [Camada de Dominio](#camada-de-dominio)
7. [Camada de Aplicacao](#camada-de-aplicacao)
8. [Camada de Infraestrutura](#camada-de-infraestrutura)
9. [Camada de Apresentacao](#camada-de-apresentacao)
10. [Testes Unitarios](#testes-unitarios)
11. [Fluxo Completo de uma Operacao](#fluxo-completo-de-uma-operacao)
12. [Decisoes de Design](#decisoes-de-design)

---

## Visao Geral

O programa permite que o usuario informe nome, peso e altura. A partir desses dados, calcula o IMC e exibe o resultado com a classificacao segundo a Organizacao Mundial da Saude (OMS). Todos os calculos realizados na sessao ficam registrados em um historico acessivel por uma segunda aba da interface.

A formula utilizada e a padrao da OMS:

```
IMC = Peso (kg) / Altura (m)^2
```

As classificacoes seguem a tabela oficial:

| Faixa de IMC         | Classificacao              |
|----------------------|----------------------------|
| Abaixo de 18,5       | Abaixo do Peso             |
| 18,5 a 24,9          | Peso Normal                |
| 25,0 a 29,9          | Sobrepeso                  |
| 30,0 a 34,9          | Obesidade Grau I           |
| 35,0 a 39,9          | Obesidade Grau II          |
| 40,0 ou acima        | Obesidade Grau III (Morbida)|

---

## Tecnologias Utilizadas

| Tecnologia          | Versao   | Finalidade                                      |
|---------------------|----------|-------------------------------------------------|
| Java                | 17+      | Linguagem principal                             |
| Maven               | 3.9+     | Gerenciamento de build e dependencias           |
| JUnit Jupiter       | 5.10.1   | Framework de testes unitarios                   |
| Mockito             | 5.8.0    | Criacao de mocks para testes com dependencias   |
| Java Swing          | (built-in)| Interface grafica do usuario                   |

O Swing e uma biblioteca grafica ja incluida no JDK, portanto nao requer instalacao separada.

---

## Como Executar

### Pre-requisitos

- Java 17 ou superior instalado
- Apache Maven 3.9 ou superior instalado

### Compilar e rodar os testes

```bash
cd imc-calculator
mvn test
```

### Gerar o JAR executavel

```bash
mvn package -DskipTests
```

O arquivo sera gerado em `target/imc-calculator.jar`.

### Executar a interface grafica

```bash
java -jar target/imc-calculator.jar
```

---

## Arquitetura: Domain-Driven Design

Domain-Driven Design (DDD) e uma abordagem de desenvolvimento de software que organiza o codigo em torno das regras de negocio, nao em torno de detalhes tecnicos (banco de dados, interface grafica, framework). O objetivo e que o codigo reflita a linguagem e os conceitos do problema que esta sendo resolvido.

### Por que DDD para este projeto?

Mesmo sendo um sistema simples, o DDD e aplicado aqui como exercicio pedagogico. A estrutura resultante e facilmente extensivel: e possivel trocar o banco de dados em memoria por um banco SQL, ou substituir a interface Swing por uma API REST, sem alterar nenhuma linha de codigo de negocio.

### As quatro camadas do projeto

```
┌─────────────────────────────────────────┐
│          Apresentacao (Swing)           │  Recebe input do usuario, exibe resultados
├─────────────────────────────────────────┤
│            Aplicacao (Service)          │  Orquestra os casos de uso
├─────────────────────────────────────────┤
│             Dominio (Core)              │  Regras de negocio puras
├─────────────────────────────────────────┤
│          Infraestrutura (Repo)          │  Detalhes tecnicos (persistencia)
└─────────────────────────────────────────┘
```

A regra fundamental de dependencia e: **as camadas de cima conhecem as de baixo, mas as de baixo nunca conhecem as de cima**. O dominio, em especial, nao conhece nenhuma outra camada.

---

## Estrutura de Diretorios

```
imc-calculator/
├── pom.xml
└── src/
    ├── main/
    │   └── java/com/imccalculator/
    │       ├── Main.java
    │       ├── domain/
    │       │   ├── model/
    │       │   │   ├── ClassificacaoIMC.java
    │       │   │   ├── Paciente.java
    │       │   │   └── ResultadoIMC.java
    │       │   ├── service/
    │       │   │   └── IMCDomainService.java
    │       │   └── repository/
    │       │       └── PacienteRepository.java
    │       ├── application/
    │       │   ├── dto/
    │       │   │   ├── PacienteDTO.java
    │       │   │   └── ResultadoIMCDTO.java
    │       │   └── service/
    │       │       └── IMCApplicationService.java
    │       ├── infrastructure/
    │       │   └── repository/
    │       │       └── PacienteRepositoryImpl.java
    │       └── presentation/
    │           ├── MainFrame.java
    │           ├── IMCCalculatorPanel.java
    │           └── HistoricoPanel.java
    └── test/
        └── java/com/imccalculator/
            ├── domain/
            │   ├── model/
            │   │   ├── ClassificacaoIMCTest.java
            │   │   └── PacienteTest.java
            │   └── service/
            │       └── IMCDomainServiceTest.java
            └── application/
                └── service/
                    └── IMCApplicationServiceTest.java
```

---

## Camada de Dominio

Esta e a camada mais importante do sistema. Ela contem as regras de negocio que existiriam mesmo que o programa fosse escrito a mao em papel. Nao depende de nenhuma outra camada do projeto.

### `ClassificacaoIMC.java` — Enum de classificacoes

Um `enum` em Java e uma forma de definir um conjunto fixo e conhecido de valores. Aqui, cada valor do enum representa uma faixa de IMC segundo a OMS.

```java
public enum ClassificacaoIMC {
    ABAIXO_DO_PESO("Abaixo do Peso", "#64B5F6"),
    PESO_NORMAL("Peso Normal", "#81C784"),
    SOBREPESO("Sobrepeso", "#FFD54F"),
    // ...
}
```

Cada valor carrega dois atributos: a descricao textual exibida na interface e a cor hexadecimal para o feedback visual. O metodo estatico `classificarPorValor(double imc)` recebe o valor calculado e retorna o enum correspondente:

```java
public static ClassificacaoIMC classificarPorValor(double imc) {
    if (imc < 18.5)  return ABAIXO_DO_PESO;
    if (imc < 25.0)  return PESO_NORMAL;
    if (imc < 30.0)  return SOBREPESO;
    // ...
}
```

Este metodo usa comparacoes sequenciais com `<` (menor que), o que reflete fielmente as faixas da OMS, onde cada faixa comeca exatamente onde a anterior termina.

---

### `Paciente.java` — Entidade

Em DDD, uma **Entidade** e um objeto que possui identidade propria. Dois pacientes com o mesmo nome e peso sao entidades diferentes porque possuem IDs distintos. O ID e gerado automaticamente como um UUID (Universally Unique Identifier) no momento da criacao.

A entidade possui **invariantes**: regras que devem ser verdadeiras em qualquer momento de sua existencia. O construtor valida essas regras e lanca `IllegalArgumentException` se forem violadas. Isso garante que nunca existira um `Paciente` com nome vazio ou peso negativo no sistema.

```java
public Paciente(String nome, double pesoKg, double alturaMetros) {
    validarNome(nome);      // lanca excecao se nulo ou em branco
    validarPeso(pesoKg);    // lanca excecao se <= 0 ou > 500
    validarAltura(alturaMetros); // lanca excecao se <= 0 ou > 3.0

    this.id = UUID.randomUUID().toString();
    this.nome = nome.trim();
    this.pesoKg = pesoKg;
    this.alturaMetros = alturaMetros;
}
```

Colocar a validacao no construtor e uma tecnica chamada **fail-fast**: o erro ocorre imediatamente quando os dados invalidos sao fornecidos, e nao mais tarde em algum outro ponto do codigo. Isso facilita muito a identificacao de bugs.

---

### `ResultadoIMC.java` — Value Object

Em DDD, um **Value Object** e um objeto sem identidade propria, definido apenas pelos seus valores. Dois `ResultadoIMC` com os mesmos dados sao considerados iguais.

Por isso, o `ResultadoIMC`:

- E **imutavel**: todos os campos sao `final` e nao ha metodos setters.
- Implementa `equals()` e `hashCode()` baseados nos valores dos campos, nao no endereco de memoria.
- Armazena o momento exato do calculo (`LocalDateTime`) para exibicao no historico.

```java
public ResultadoIMC(Paciente paciente, double valorIMC, ClassificacaoIMC classificacao) {
    this.paciente = paciente;
    this.valorIMC = Math.round(valorIMC * 100.0) / 100.0; // arredonda a 2 casas
    this.classificacao = classificacao;
    this.calculadoEm = LocalDateTime.now();
}
```

O arredondamento `Math.round(valorIMC * 100.0) / 100.0` funciona assim: multiplica por 100 para mover duas casas decimais para a esquerda, arredonda para o inteiro mais proximo, depois divide por 100 para restaurar a escala original. Exemplo: `22.857 * 100 = 2285.7 → round → 2286 / 100 = 22.86`.

---

### `IMCDomainService.java` — Servico de Dominio

Em DDD, um **Domain Service** encapsula logica de negocio que nao pertence naturalmente a nenhuma Entidade ou Value Object. O calculo do IMC e um exemplo classico: ele precisa de um `Paciente` como entrada e produz um `ResultadoIMC`, mas essa operacao nao e um comportamento proprio do paciente.

```java
public ResultadoIMC calcular(Paciente paciente) {
    double imc = calcularValorIMC(paciente.getPesoKg(), paciente.getAlturaMetros());
    ClassificacaoIMC classificacao = ClassificacaoIMC.classificarPorValor(imc);
    return new ResultadoIMC(paciente, imc, classificacao);
}

public double calcularValorIMC(double pesoKg, double alturaMetros) {
    return pesoKg / (alturaMetros * alturaMetros);
}
```

O metodo `calcularValorIMC` foi extraido separadamente para facilitar testes unitarios da formula matematica sem precisar criar um objeto `Paciente`.

---

### `PacienteRepository.java` — Interface do Repositorio

A interface do repositorio e definida na camada de dominio, mas sua implementacao fica na camada de infraestrutura. Isso segue o principio **D** do SOLID: Inversao de Dependencia.

```java
public interface PacienteRepository {
    void salvar(ResultadoIMC resultado);
    List<ResultadoIMC> buscarTodos();
    void limpar();
    int contarRegistros();
}
```

O dominio so conhece esta interface. Ele nao sabe se os dados estao sendo salvos em memoria, em um banco SQLite ou enviados para uma API remota. Isso torna o dominio completamente independente de detalhes tecnicos.

---

## Camada de Aplicacao

Esta camada coordena os casos de uso da aplicacao. Ela nao contem regras de negocio: apenas chama o dominio e o repositorio na ordem certa.

### `PacienteDTO.java` e `ResultadoIMCDTO.java` — Data Transfer Objects

DTOs sao objetos simples usados para transportar dados entre camadas, sem logica de negocio. Eles evitam que a camada de apresentacao acesse objetos de dominio diretamente.

**Por que isso importa?** Se a GUI manipulasse `Paciente` diretamente, qualquer mudanca na entidade poderia quebrar a interface. Com DTOs, a fronteira entre as camadas fica explicita e controlada.

`PacienteDTO` carrega os dados brutos que o usuario digitou na tela:

```java
public class PacienteDTO {
    private final String nome;
    private final double pesoKg;
    private final double alturaMetros;
}
```

`ResultadoIMCDTO` carrega os dados formatados prontos para exibir:

```java
public class ResultadoIMCDTO {
    private final String nomePaciente;
    private final double valorIMC;
    private final String classificacao;
    private final String corClassificacao; // ex: "#81C784"
    private final String dataHora;         // ex: "15/06/2026 22:30:00"
    // ...
}
```

---

### `IMCApplicationService.java` — Servico de Aplicacao

Este e o ponto de entrada publico da aplicacao para a GUI. Ele recebe suas dependencias pelo construtor, tecnica chamada **Injecao de Dependencia**:

```java
public IMCApplicationService(IMCDomainService imcDomainService,
                              PacienteRepository pacienteRepository) {
    this.imcDomainService = imcDomainService;
    this.pacienteRepository = pacienteRepository;
}
```

Receber dependencias pelo construtor tem duas vantagens importantes:

1. Fica claro quais colaboradores a classe precisa para funcionar.
2. Nos testes, e possivel passar implementacoes falsas (mocks) no lugar das reais.

O caso de uso principal `calcularERegistrar` segue sempre a mesma sequencia:

```java
public ResultadoIMCDTO calcularERegistrar(PacienteDTO dto) {
    // 1. Converte DTO em entidade (validacao ocorre aqui)
    Paciente paciente = new Paciente(dto.getNome(), dto.getPesoKg(), dto.getAlturaMetros());

    // 2. Delega o calculo para o Domain Service
    ResultadoIMC resultado = imcDomainService.calcular(paciente);

    // 3. Persiste via repositorio
    pacienteRepository.salvar(resultado);

    // 4. Converte para DTO e retorna para a GUI
    return converterParaDTO(resultado);
}
```

---

## Camada de Infraestrutura

### `PacienteRepositoryImpl.java` — Implementacao em Memoria

Esta classe implementa a interface `PacienteRepository` usando um `ArrayList` interno. Os dados existem apenas enquanto o programa esta rodando e sao perdidos ao fechar a janela.

```java
public class PacienteRepositoryImpl implements PacienteRepository {
    private final List<ResultadoIMC> registros = new ArrayList<>();

    @Override
    public void salvar(ResultadoIMC resultado) {
        registros.add(resultado);
    }

    @Override
    public List<ResultadoIMC> buscarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(registros));
    }
}
```

O metodo `buscarTodos` retorna uma copia da lista envolida em `Collections.unmodifiableList`. Isso protege o estado interno do repositorio: quem recebe a lista nao pode modifica-la diretamente, o que evita bugs dificeis de rastrear.

Para adicionar persistencia real no futuro (ex: banco H2 ou SQLite), basta criar uma nova classe que implemente `PacienteRepository` e substituir a linha correspondente em `Main.java`. Nenhuma outra parte do codigo precisa ser alterada.

---

## Camada de Apresentacao

A interface grafica e construida com **Java Swing**, biblioteca de componentes graficos incluida no JDK. A camada de apresentacao so conhece o `IMCApplicationService` e os DTOs. Ela nunca acessa entidades de dominio diretamente.

### `MainFrame.java` — Janela Principal

Estende `JFrame` (a janela do Swing) e organiza a interface em duas abas usando `JTabbedPane`:

- **Aba 1:** `IMCCalculatorPanel` — formulario de entrada e resultado
- **Aba 2:** `HistoricoPanel` — tabela com todos os calculos da sessao

A conexao entre as duas abas e feita por um **callback** (funcao passada como parametro). Quando um calculo e realizado na primeira aba, o painel de historico e notificado automaticamente para se atualizar:

```java
IMCCalculatorPanel calculadoraPanel = new IMCCalculatorPanel(
    applicationService,
    resultado -> historicoPanel.atualizarTabela() // callback lambda
);
```

O uso de lambda aqui e equivalente a criar uma implementacao anonima de `Consumer<ResultadoIMCDTO>`. Toda vez que um calculo bem-sucedido acontecer, este bloco de codigo sera executado.

### `IMCCalculatorPanel.java` — Formulario e Resultado

Exibe os campos de nome, peso e altura com um botao "Calcular IMC". Ao clicar:

1. Os valores dos campos sao lidos e convertidos para os tipos corretos.
2. Um `PacienteDTO` e criado e enviado ao `IMCApplicationService`.
3. O `ResultadoIMCDTO` retornado e usado para atualizar os labels de resultado.
4. Em caso de dados invalidos (`NumberFormatException` ou `IllegalArgumentException`), um dialogo de aviso e exibido via `JOptionPane`.

O painel de resultado fica oculto (`setVisible(false)`) ate o primeiro calculo bem-sucedido, quando entao aparece com a cor de fundo correspondente a classificacao OMS.

### `HistoricoPanel.java` — Tabela de Historico

Exibe todos os calculos em um `JTable`. O modelo da tabela e um `DefaultTableModel` configurado para nao permitir edicao pelo usuario:

```java
modeloTabela = new DefaultTableModel(COLUNAS, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
```

A coluna "Classificacao" possui um renderizador personalizado (`ClassificacaoCellRenderer`) que colore o fundo de cada celula com a cor correspondente, tornando o historico visualmente informativo.

O metodo publico `atualizarTabela()` limpa todas as linhas com `setRowCount(0)` e repopula a partir do historico retornado pelo `applicationService.buscarHistorico()`. Este metodo e chamado pela `MainFrame` via callback apos cada novo calculo e tambem ao trocar para a aba de historico.

---

## Testes Unitarios

Os testes ficam em `src/test/java/` espelhando a mesma estrutura de pacotes do codigo principal. Esta convencao do Maven facilita encontrar o teste correspondente a qualquer classe.

### Como executar

```bash
mvn test
```

Resultado esperado:

```
Tests run: 49, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### `ClassificacaoIMCTest.java` — 19 testes

Verifica se as faixas de IMC estao mapeadas corretamente. Usa `@ParameterizedTest` com `@CsvSource` para testar multiplos pares de entrada/saida em um unico metodo de teste:

```java
@ParameterizedTest(name = "IMC {0} → {1}")
@CsvSource({
    "18.4, ABAIXO_DO_PESO",
    "18.5, PESO_NORMAL",
    "25.0, SOBREPESO",
    // ...
})
void deveClassificarCorretamentePorFaixa(double imc, String classificacaoEsperada) {
    ClassificacaoIMC resultado = ClassificacaoIMC.classificarPorValor(imc);
    assertEquals(ClassificacaoIMC.valueOf(classificacaoEsperada), resultado);
}
```

Esta abordagem e preferivel a escrever um metodo de teste separado para cada caso, pois evita duplicacao de codigo e deixa claro que todos os casos testam o mesmo comportamento.

### `PacienteTest.java` — 10 testes

Verifica que as invariantes da entidade sao respeitadas: nome em branco, peso zero, altura negativa e outros casos invalidos devem sempre resultar em `IllegalArgumentException`. Tambem verifica que dois pacientes criados com os mesmos dados recebem IDs distintos.

### `IMCDomainServiceTest.java` — 11 testes

Verifica a formula de calculo e a integracao entre calculo e classificacao. Usa `@ParameterizedTest` para testar varios pesos e alturas com a classificacao esperada. Tambem verifica que o valor do IMC e armazenado com no maximo 2 casas decimais.

### `IMCApplicationServiceTest.java` — 9 testes com Mockito

Este e o conjunto de testes mais avancado. Como o `IMCApplicationService` depende de dois colaboradores (`IMCDomainService` e `PacienteRepository`), usamos **Mockito** para criar versoes simuladas dessas dependencias.

```java
@ExtendWith(MockitoExtension.class)
class IMCApplicationServiceTest {

    @Mock
    private IMCDomainService domainService;

    @Mock
    private PacienteRepository repository;
```

Com `@Mock`, o Mockito cria automaticamente implementacoes falsas dessas interfaces. O comportamento de cada mock e configurado com `when(...).thenReturn(...)`:

```java
when(domainService.calcular(any(Paciente.class))).thenReturn(resultadoEsperado);
```

E verificado que o mock foi chamado da maneira esperada com `verify(...)`:

```java
verify(repository, times(1)).salvar(resultado);
```

**Por que usar mocks aqui?**

Sem mocks, um teste falho no `IMCApplicationServiceTest` poderia ser causado por um bug no `IMCDomainService` ou no `PacienteRepository`, e nao necessariamente no `IMCApplicationService` que estamos testando. Com mocks, isolamos completamente o comportamento do `IMCApplicationService`, garantindo que qualquer falha aponta exatamente para ele.

---

## Fluxo Completo de uma Operacao

A seguir, o caminho percorrido pelos dados quando o usuario clica em "Calcular IMC":

```
[Usuario digita nome, peso, altura e clica no botao]
         |
         v
IMCCalculatorPanel.aoClicarCalcular()
  - Le os campos da GUI
  - Cria PacienteDTO("Joao", 70.0, 1.75)
  - Chama applicationService.calcularERegistrar(dto)
         |
         v
IMCApplicationService.calcularERegistrar(dto)
  - Cria Paciente("Joao", 70.0, 1.75)      ← validacao de invariantes
  - Chama imcDomainService.calcular(paciente)
         |
         v
IMCDomainService.calcular(paciente)
  - Calcula: 70.0 / (1.75 * 1.75) = 22.86
  - Classifica: 22.86 → PESO_NORMAL
  - Retorna ResultadoIMC(paciente, 22.86, PESO_NORMAL)
         |
         v
IMCApplicationService (continuacao)
  - Chama pacienteRepository.salvar(resultado)
  - Converte ResultadoIMC para ResultadoIMCDTO
  - Retorna ResultadoIMCDTO para a GUI
         |
         v
IMCCalculatorPanel.exibirResultado(dto)
  - Atualiza os labels com IMC "22.86" e "Peso Normal"
  - Define cor de fundo "#81C784" (verde)
  - Torna o painel de resultado visivel

[Callback notifica HistoricoPanel para atualizar a tabela]
```

---

## Decisoes de Design

### Injecao de Dependencia manual

O projeto nao utiliza frameworks de injecao de dependencia como Spring. Toda a composicao de objetos e feita manualmente na classe `Main.java`, que e chamada de **Composition Root** (raiz de composicao). Esta e a unica classe que conhece todas as implementacoes concretas:

```java
PacienteRepositoryImpl repositorio = new PacienteRepositoryImpl();
IMCDomainService domainService = new IMCDomainService();
IMCApplicationService applicationService =
    new IMCApplicationService(domainService, repositorio);
MainFrame frame = new MainFrame(applicationService);
```

Esta abordagem e intencional para fins de aprendizado: deixa explicito como as dependencias fluem entre as camadas, sem a "magica" de um framework.

### Imutabilidade dos objetos de dominio

Tanto `Paciente` quanto `ResultadoIMC` sao imutaveis (todos os campos sao `final`, sem setters). Objetos imutaveis sao mais seguros em ambientes com multiplas threads e eliminam uma classe inteira de bugs onde o estado de um objeto muda de forma inesperada apos ser criado.

### Separacao entre dominio e apresentacao via DTOs

A camada de apresentacao nunca recebe objetos de dominio. Ela trabalha exclusivamente com DTOs. Isso significa que e possivel alterar a estrutura da entidade `Paciente` sem nenhum impacto na interface grafica, desde que o `IMCApplicationService` continue gerando `ResultadoIMCDTO` corretamente.

### Event Dispatch Thread (EDT) no Swing

Toda atualizacao de componentes Swing deve ocorrer na EDT, que e a thread dedicada ao Swing para processar eventos e redesenhar a tela. Por isso, a criacao da janela e feita dentro de `SwingUtilities.invokeLater(...)`:

```java
SwingUtilities.invokeLater(() -> {
    MainFrame frame = new MainFrame(applicationService);
    frame.exibir();
});
```

Atualizar componentes fora da EDT pode causar comportamentos visuais imprevisiveis e condicionas de corrida, mesmo em aplicacoes de thread unica.
