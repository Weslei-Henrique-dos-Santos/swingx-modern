# Apache NetBeans Guide / Guia para Apache NetBeans

O **SwingX Modern** foi configurado para abrir diretamente no **Apache NetBeans** (versões 18, 20, 21, 22+) como projeto Maven multimódulo, sem exigir configurações manuais por módulo e sem caminhos absolutos ou nomes de plataforma JDK presos a uma única máquina.

---

## 1. Como Abrir o Projeto no NetBeans

1. Abra o **Apache NetBeans**.
2. Acesse **File → Open Project...** (`Ctrl+Shift+O`).
3. Navegue até o diretório raiz do **SwingX Modern** (onde está o `pom.xml` principal).
4. Marque a opção **Open Required Projects** (opcional, para abrir submódulos automaticamente) e clique em **Open Project**.
5. Na aba **Projects**, clique com o botão direito em **SwingX** → **Open All Modules** caso queira expandir todos os módulos na árvore.

Todos os 14 módulos (`swingx-common`, `swingx-core`, `swingx-flatlaf`, `swingx-beaninfo`, `swingx-all`, `swingx-demos`, etc.), diretórios `src/main/java` e `src/test/java` e dependências internas são reconhecidos automaticamente.

---

## 2. Configuração de JDK no NetBeans

Os arquivos `nb-configuration.xml` foram limpos (removendo referências antigas como `JDK_1.8` e `Temurin_17.0.21.1_2`). O NetBeans lê `<maven.compiler.release>17</maven.compiler.release>` diretamente do `pom.xml`.

Você pode rodar o NetBeans sobre **JDK 17, JDK 21 ou JDK 26** — o bytecode gerado permanecerá compatível com **Java 17**.

---

## 3. Como Compilar e Gerar os JARs no NetBeans

1. Clique com o botão direito no projeto raiz **SwingX** na aba **Projects**.
2. Escolha **Clean and Build** (ou **Build with Dependencies**).
3. O Maven executará:
   - Compilação de todos os módulos;
   - Testes automatizados JUnit 5;
   - Geração dos JARs (`target/*.jar`), fontes (`*-sources.jar`) e Javadoc (`*-javadoc.jar`);
   - Montagem do JAR agregado `swingx-all/target/swingx-all-2.3-SNAPSHOT.jar`.

Para também organizar a pasta `dist/`, execute `./scripts/build-linux.sh` (Linux) ou `scripts\build-windows.bat` (Windows).

---

## 4. Executando os Testes no NetBeans

- Projeto completo: botão direito em **SwingX** → **Test**.
- Módulo específico (ex.: `swingx-flatlaf` ou `swingx-core`): botão direito no módulo → **Test**.
- Classe de teste individual: abra a classe (ex.: `FlatLafIntegrationTest.java`) e pressione `Ctrl+F6`.

---

## 5. Executando as Demonstrações no NetBeans

1. Expanda o módulo **Demo Content** (`swingx-demos-content`).
2. Abra qualquer uma das demonstrações em `org.jdesktop.swingx.demos.modern`:
   - `ModernShowcaseDemo.java` (vitrine completa com troca de temas FlatLaf em tempo real)
   - `EnterpriseTableDemo.java` (`JXTable` empresarial)
   - `ChartOfAccountsTreeTableDemo.java` (`JXTreeTable` de Plano de Contas)
3. Clique com o botão direito no arquivo → **Run File** (`Shift+F6`).

---

## 6. Adicionando à Palette do GUI Builder

Consulte o guia passo a passo completo em [`PALETTE-NETBEANS.md`](PALETTE-NETBEANS.md).
