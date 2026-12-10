# Calculadora Java (Padrão + Científica)

Calculadora com interface gráfica feita em **Java puro** usando **Swing**, sem bibliotecas externas. Possui modo padrão e modo científico, histórico da conta, suporte ao teclado e tratamento de erros.

> Projeto em um único arquivo (`Calculadora.java`), ideal para estudar Java, Swing e lógica de programação.

<!-- Dica: adicione aqui um print da calculadora
![Calculadora](docs/screenshot.png)
-->

## Funcionalidades

### Modo padrão
- Operações: soma, subtração, multiplicação e divisão
- Porcentagem (`%`), raiz quadrada (`√`), quadrado (`x²`) e inverso (`1/x`)
- Troca de sinal (`±`) e ponto decimal
- `C` limpa tudo, `CE` limpa só o número atual e `⌫` apaga o último dígito
- Contas em cadeia: `2 + 3 + 4 =` resulta em `9`
- Histórico da conta no topo do visor
- Mensagens de erro para divisão por zero e entradas inválidas

### Modo científico
Clique no botão **Científica** (canto superior esquerdo) para abrir o painel extra.

| Grupo | Botões |
|---|---|
| Constantes | `π`, `e` |
| Trigonometria | `sin`, `cos`, `tan`, `asin`, `acos`, `atan` |
| Hiperbólicas | `sinh`, `cosh`, `tanh` |
| Logaritmos | `ln` (base e), `log` (base 10), `log2` (base 2) |
| Potências e raízes | `x^y`, `e^x`, `10^x`, `2^x`, `x³`, `3√x` |
| Outras | `n!` (fatorial), `\|x\|` (valor absoluto), `mod` (resto) |
| Ângulo | `DEG` / `RAD` (alterna entre graus e radianos) |

## Requisitos

- **JDK 17 ou superior** (testado com o JDK 21)

Para verificar se você já tem o JDK instalado:

```bash
javac -version
```

Se der erro, baixe o JDK em [adoptium.net](https://adoptium.net).

## Como executar

**1. Clone o repositório**

```bash
git clone https://github.com/SEU-USUARIO/SEU-REPOSITORIO.git
cd SEU-REPOSITORIO
```

**2. Compile**

```bash
javac Calculadora.java
```

**3. Execute**

```bash
java Calculadora
```

### Usando uma IDE
No IntelliJ IDEA, Eclipse ou VS Code, abra a pasta do projeto, localize `Calculadora.java` e clique em **Run**.

## Atalhos de teclado

| Tecla | Ação |
|---|---|
| `0`–`9` | Digitar números |
| `.` ou `,` | Ponto decimal |
| `+` `-` `*` `/` | Operações |
| `^` | Potência (`x^y`) |
| `!` | Fatorial |
| `%` | Porcentagem |
| `Enter` ou `=` | Calcular |
| `Backspace` | Apagar último dígito |
| `Delete` | `CE` (limpar entrada) |
| `Esc` | `C` (limpar tudo) |

## Exemplos de uso

| Conta | Como digitar | Resultado |
|---|---|---|
| 2 + 3 | `2` `+` `3` `=` | `5` |
| sen(30°) | `3` `0` `sin` (modo DEG) | `0.5` |
| 2¹⁰ | `2` `x^y` `1` `0` `=` | `1024` |
| 5! | `5` `n!` | `120` |
| 7 mod 3 | `7` `mod` `3` `=` | `1` |
| 200 + 10% | `2` `0` `0` `+` `1` `0` `%` `=` | `220` |
| log(1000) | `1` `0` `0` `0` `log` | `3` |

As funções de um número só (`sin`, `ln`, `n!`, etc.) agem sobre o valor que está no visor. Já `x^y` e `mod` funcionam como `+` e `×`: número, operador, número, `=`.

## Como o código é organizado

Todo o projeto está em `Calculadora.java`, dividido em seções:

1. **Interface**: `montarTopo()`, `montarBotoesPadrao()` e `montarBotoesCientificos()` criam o visor e as grades de botões.
2. **Modos**: `alternarModo()` e `aplicarModo()` mostram ou escondem o painel científico e ajustam o tamanho da janela.
3. **Teclado**: `configurarTeclado()` converte as teclas nos mesmos comandos dos botões.
4. **Lógica**: todo botão ou tecla chama `processar(String comando)`, que decide a ação.
   - Operações com dois números: `escolherOperador()`, `calcularIgual()` e `executarConta()`
   - Funções de um número: `aplicarUnaria()`
5. **Auxiliares**: `formatar()` (remove casas decimais inúteis e usa notação científica para números muito grandes ou pequenos), `mostrarErro()` e `definirVisor()` (reduz a fonte em números longos).

### Estado da calculadora

| Variável | Função |
|---|---|
| `valorAnterior` | Primeiro número da conta |
| `operador` | Operação pendente (`+`, `-`, `*`, `/`, `^`, `MOD`) |
| `novoNumero` | Indica se o próximo dígito começa um número novo |
| `esperandoSegundo` | Operador apertado, mas o segundo número ainda não foi digitado |
| `graus` | `true` = DEG, `false` = RAD |

## Como adicionar uma função nova

Exemplo: adicionar a função **cosseno hiperbólico inverso** (`acosh`).

1. **Crie o botão** em `montarBotoesCientificos()`:
   ```java
   criarBotao(painel, "acosh", "ACOSH", COR_CIENT);
   ```
   Se a grade estiver cheia, aumente o número de linhas no `GridLayout` (nas duas grades, para manter o alinhamento).

2. **Adicione o cálculo** em `aplicarUnaria()`:
   ```java
   case "ACOSH":
       if (x < 1) { mostrarErro("Entrada inválida"); return; }
       r = Math.log(x + Math.sqrt(x * x - 1));
       nome = "acosh";
       break;
   ```

Não é preciso mexer em mais nada, porque qualquer comando desconhecido em `processar()` já é enviado para `aplicarUnaria()`.

## Observações

- O ponto decimal no visor é sempre `.`. Se você digitar `,` no teclado, ela é convertida automaticamente.
- Os resultados são arredondados em até 10 casas decimais.
- `tan(90°)` no modo DEG retorna erro, pois a tangente não é definida nesse ponto.
- Fatorial aceita apenas inteiros de 0 a 170 (acima disso o resultado estoura o limite do `double`).
- A calculadora ainda não possui parênteses nem memória (M+, M−, MR).

## Ideias para evoluir

- [ ] Parênteses e expressões completas
- [ ] Memória (M+, M−, MR, MC)
- [ ] Histórico de contas em uma lista
- [ ] Tema claro/escuro
- [ ] Testes automatizados com JUnit

## Contribuindo

1. Faça um fork do projeto
2. Crie uma branch: `git checkout -b minha-feature`
3. Faça o commit: `git commit -m "Adiciona minha feature"`
4. Envie para o GitHub: `git push origin minha-feature`
5. Abra um Pull Request

## Licença

Distribuído sob a licença MIT. Veja o arquivo `LICENSE` para mais informações.
