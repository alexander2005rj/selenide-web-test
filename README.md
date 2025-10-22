# Selenide Web Test — Blog do Agibank

> Automação de testes de WEB para a **Blog do Agibank** usando **Java 17 + Maven + TestNG + Selenide + Allure**.

**Relatórios (GitHub Pages):** https://alexander2005rj.github.io/selenide-web-test/

---

## 📦 Informações do Projeto

- **Linguagem**: Java 17+
- **Frameworks**: TestNG, Selenide
- **Build**: Maven
- **Relatórios:** Allure Report
- **CI/CD:** GitHub Actions (gera artefatos e publica o Allure em `gh-pages`)
- **URL alvo:** [Blog do Agibank](https://blog.agibank.com.br/)

### Estrutura do projeto

```
├── src
│   ├── test
│   │   ├── java
│   │   │   ├── core/ (configuração base de testes - Chrome e Allure)
│   │   │   ├── pages/ (Page Object Models usados nos testes)
│   │   │   └── tests/ (testes disponíveis)
│   │   └── resources
│   │       └── allure.properties (configuração do target para resultados do Allure)
├── pom.xml
├── .gitignore
└── README.md
```

---

## ▶️ Como executar

### 1) Pré-requisitos
- **Java 17+** instalado e no `PATH`
- **Maven 3.8+**
- (Opcional para visualizar relatório local) **Allure CLI**  
  Instale via **npm**:
  ```bash
  npm i -g allure-commandline

### 2) Clonar o projeto e testar - Local

```bash
# Clonar o projeto e acessar o projeto
git clone https://github.com/alexander2005rj/xxx.git
cd rest-assured-api-test

# limpar cache de testes anteriores
mvn clean

# rodar todos os testes
mvn -q clean test

# rodar um pacote de testes específico (ex.: lista de raças)
mvn -q -Dtest=*BreedListTest test

# gerar e abrir relatório Allure
mvn allure:report && mvn allure:serve

# rodar todos os testes, gerar e abrir relatório Allure
mvn -q clean test && mvn allure:report && mvn allure:serve
```


### 3) Testar via **GitHub Actions**

> A execução está automática. Sempre que algo for enviado para main, a pipeline será executada. Depois disso, os resultados do `Allure Reports` ficam disponíveis na **GitHub Pages**: https://alexander2005rj.github.io/selenide-web-test/.



---

## 🧪 Estratégia & Plano de Testes

### Escopo

Cobertura dos pontos:
* **Busca por "consignado"** – Listar e validar as publicações com o termo `consignado`.
* **Busca por termo inválido "aaa"** – Listar mensagem de `Lamentamos, mas nada foi encontrado para sua pesquisa, tente novamente com outras palavras.`

### Abordagem

* **Funcional Happy Path**: Realizados testes de buscas por termos válidos e inválidos.

---

## 🔧 Notas de Implementação (Automação)

* **Core**: usa `BaseTest` comum (definição de `browser` e `capabilities`, `listeners` do `Selenide` e `Allure`, inclusão de `screenshot` no `tearDown`).
* **Pages**: onde são mapeadas as páginas no padrão **Page Object Models** (`locators` e comportamentos) para reuso nos testes. 
* **Tests**: onde são criados os testes que irão utilizar os comportamentos de página descritos em `pages`.
* **Resources/allure.properties**: destinado como propriedade para definir o `results directory` do `Allure Reports`.