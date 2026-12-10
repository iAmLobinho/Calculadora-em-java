import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import javax.swing.*;

/**
 * Calculadora completa em Java usando Swing (interface gráfica).
 *
 * MODO PADRÃO:
 *   + - × ÷, %, √, x², 1/x, ±, ponto decimal, C, CE, ⌫,
 *   contas em cadeia (2 + 3 + 4 =), histórico no topo e teclado.
 *
 * MODO CIENTÍFICO (botão no canto superior esquerdo):
 *   sin, cos, tan, asin, acos, atan, sinh, cosh, tanh,
 *   ln, log, log2, e^x, 10^x, 2^x, x^y, n!, |x|, ∛x, x³, mod, π, e
 *   e alternância entre graus (DEG) e radianos (RAD).
 *
 * Como compilar:  javac Calculadora.java
 * Como executar:  java Calculadora
 */
public class Calculadora extends JFrame {

    // ====== Componentes da tela ======
    private final JTextField visor = new JTextField("0");
    private final JLabel historico = new JLabel(" ");
    private final JButton botaoModo = new JButton("Científica");
    private JButton botaoAngulo;          // botão DEG/RAD (criado no painel científico)
    private JPanel painelCientifico;      // painel das funções científicas

    // ====== Estado da calculadora ======
    private double valorAnterior = 0;         // primeiro número da conta
    private String operador = null;           // "+", "-", "*", "/", "^" ou "MOD"
    private boolean novoNumero = true;        // true = próximo dígito começa um número novo
    private boolean esperandoSegundo = false; // true = operador apertado e ainda sem o 2º número
    private boolean erro = false;             // true = o visor está mostrando uma mensagem de erro
    private boolean cientifico = false;       // modo atual
    private boolean graus = true;             // true = DEG, false = RAD

    // ====== Cores ======
    private static final Color COR_FUNDO = new Color(30, 30, 36);
    private static final Color COR_NUMERO = new Color(58, 58, 68);
    private static final Color COR_FUNCAO = new Color(90, 90, 105);
    private static final Color COR_OPERADOR = new Color(255, 149, 0);
    private static final Color COR_IGUAL = new Color(52, 168, 83);
    private static final Color COR_CIENT = new Color(66, 78, 110);
    private static final Color COR_ANGULO = new Color(125, 90, 170);

    public Calculadora() {
        super("Calculadora Java");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(COR_FUNDO);

        montarTopo();
        montarCorpo();
        configurarTeclado();

        aplicarModo();               // define tamanho da janela e visibilidade do painel científico
        setLocationRelativeTo(null); // centraliza na tela
    }

    // =====================================================================
    // 1) MONTAGEM DA INTERFACE
    // =====================================================================

    private void montarTopo() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(COR_FUNDO);
        topo.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        // Barra de cima: botão de modo (esquerda) + histórico (direita)
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setBackground(COR_FUNDO);

        botaoModo.setFont(new Font("SansSerif", Font.BOLD, 13));
        botaoModo.setBackground(COR_CIENT);
        botaoModo.setForeground(Color.WHITE);
        botaoModo.setOpaque(true);
        botaoModo.setBorderPainted(false);
        botaoModo.setFocusPainted(false);
        botaoModo.setFocusable(false);
        botaoModo.addActionListener(e -> alternarModo());

        historico.setForeground(new Color(170, 170, 180));
        historico.setFont(new Font("SansSerif", Font.PLAIN, 16));
        historico.setHorizontalAlignment(SwingConstants.RIGHT);

        barra.add(botaoModo, BorderLayout.WEST);
        barra.add(historico, BorderLayout.CENTER);

        visor.setEditable(false);
        visor.setHorizontalAlignment(JTextField.RIGHT);
        visor.setFont(new Font("SansSerif", Font.BOLD, 40));
        visor.setBackground(COR_FUNDO);
        visor.setForeground(Color.WHITE);
        visor.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        visor.setFocusable(false);

        topo.add(barra, BorderLayout.NORTH);
        topo.add(visor, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
    }

    /** Junta o painel científico (esquerda) com o painel padrão (centro). */
    private void montarCorpo() {
        JPanel corpo = new JPanel(new BorderLayout(0, 0));
        corpo.setBackground(COR_FUNDO);

        painelCientifico = montarBotoesCientificos();
        painelCientifico.setPreferredSize(new Dimension(340, 0));

        corpo.add(painelCientifico, BorderLayout.WEST);
        corpo.add(montarBotoesPadrao(), BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);
    }

    private JPanel montarBotoesPadrao() {
        JPanel painel = new JPanel(new GridLayout(6, 4, 8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        // Cada botão: texto exibido, comando interno, cor
        // Linha 1
        criarBotao(painel, "%", "%", COR_FUNCAO);
        criarBotao(painel, "CE", "CE", COR_FUNCAO);
        criarBotao(painel, "C", "C", COR_FUNCAO);
        criarBotao(painel, "\u232B", "BACK", COR_FUNCAO);          // ⌫
        // Linha 2
        criarBotao(painel, "1/x", "INV", COR_FUNCAO);
        criarBotao(painel, "x\u00B2", "SQR", COR_FUNCAO);          // x²
        criarBotao(painel, "\u221A", "SQRT", COR_FUNCAO);          // √
        criarBotao(painel, "\u00F7", "/", COR_OPERADOR);           // ÷
        // Linha 3
        criarBotao(painel, "7", "7", COR_NUMERO);
        criarBotao(painel, "8", "8", COR_NUMERO);
        criarBotao(painel, "9", "9", COR_NUMERO);
        criarBotao(painel, "\u00D7", "*", COR_OPERADOR);           // ×
        // Linha 4
        criarBotao(painel, "4", "4", COR_NUMERO);
        criarBotao(painel, "5", "5", COR_NUMERO);
        criarBotao(painel, "6", "6", COR_NUMERO);
        criarBotao(painel, "\u2212", "-", COR_OPERADOR);           // −
        // Linha 5
        criarBotao(painel, "1", "1", COR_NUMERO);
        criarBotao(painel, "2", "2", COR_NUMERO);
        criarBotao(painel, "3", "3", COR_NUMERO);
        criarBotao(painel, "+", "+", COR_OPERADOR);
        // Linha 6
        criarBotao(painel, "\u00B1", "NEG", COR_NUMERO);           // ±
        criarBotao(painel, "0", "0", COR_NUMERO);
        criarBotao(painel, ".", ".", COR_NUMERO);
        criarBotao(painel, "=", "=", COR_IGUAL);

        return painel;
    }

    private JPanel montarBotoesCientificos() {
        JPanel painel = new JPanel(new GridLayout(6, 4, 8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 0));

        // Linha 1
        botaoAngulo = criarBotao(painel, "DEG", "ANG", COR_ANGULO);
        criarBotao(painel, "\u03C0", "PI", COR_CIENT);              // π
        criarBotao(painel, "e", "E", COR_CIENT);
        criarBotao(painel, "mod", "MOD", COR_OPERADOR);
        // Linha 2
        criarBotao(painel, "sin", "SIN", COR_CIENT);
        criarBotao(painel, "cos", "COS", COR_CIENT);
        criarBotao(painel, "tan", "TAN", COR_CIENT);
        criarBotao(painel, "x^y", "^", COR_OPERADOR);
        // Linha 3
        criarBotao(painel, "asin", "ASIN", COR_CIENT);
        criarBotao(painel, "acos", "ACOS", COR_CIENT);
        criarBotao(painel, "atan", "ATAN", COR_CIENT);
        criarBotao(painel, "n!", "FACT", COR_CIENT);
        // Linha 4
        criarBotao(painel, "ln", "LN", COR_CIENT);
        criarBotao(painel, "log", "LOG", COR_CIENT);
        criarBotao(painel, "e^x", "EXP", COR_CIENT);
        criarBotao(painel, "10^x", "POW10", COR_CIENT);
        // Linha 5
        criarBotao(painel, "sinh", "SINH", COR_CIENT);
        criarBotao(painel, "cosh", "COSH", COR_CIENT);
        criarBotao(painel, "tanh", "TANH", COR_CIENT);
        criarBotao(painel, "|x|", "ABS", COR_CIENT);
        // Linha 6
        criarBotao(painel, "3\u221Ax", "CBRT", COR_CIENT);          // raiz cúbica
        criarBotao(painel, "x\u00B3", "CUBE", COR_CIENT);           // x³
        criarBotao(painel, "2^x", "POW2", COR_CIENT);
        criarBotao(painel, "log2", "LOG2", COR_CIENT);

        return painel;
    }

    private JButton criarBotao(JPanel painel, String texto, String comando, Color fundo) {
        JButton botao = new JButton(texto);
        botao.setActionCommand(comando);
        botao.setFont(new Font("SansSerif", Font.BOLD, 19));
        botao.setBackground(fundo);
        botao.setForeground(Color.WHITE);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setFocusable(false); // mantém o foco na janela para o teclado funcionar
        botao.addActionListener(e -> processar(e.getActionCommand()));
        painel.add(botao);
        return botao;
    }

    // =====================================================================
    // 2) MODO PADRÃO / CIENTÍFICO
    // =====================================================================

    private void alternarModo() {
        cientifico = !cientifico;
        aplicarModo();
    }

    private void aplicarModo() {
        painelCientifico.setVisible(cientifico);
        botaoModo.setText(cientifico ? "Padrão" : "Científica");
        setMinimumSize(new Dimension(cientifico ? 640 : 300, 480));
        setSize(cientifico ? 720 : 360, 560);
        revalidate();
        repaint();
    }

    private void alternarAngulo() {
        graus = !graus;
        botaoAngulo.setText(graus ? "DEG" : "RAD");
    }

    // =====================================================================
    // 3) TECLADO
    // =====================================================================

    private void configurarTeclado() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c)) {
                    processar(String.valueOf(c));
                } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                    processar(String.valueOf(c));
                } else if (c == '.' || c == ',') {
                    processar(".");
                } else if (c == '=') {
                    processar("=");
                } else if (c == '%') {
                    processar("%");
                } else if (c == '!') {
                    processar("FACT");
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER:      processar("=");    break;
                    case KeyEvent.VK_BACK_SPACE: processar("BACK"); break;
                    case KeyEvent.VK_ESCAPE:     processar("C");    break;
                    case KeyEvent.VK_DELETE:     processar("CE");   break;
                    default: break;
                }
            }
        });
    }

    // =====================================================================
    // 4) LÓGICA: recebe o comando de qualquer botão/tecla
    // =====================================================================

    private void processar(String cmd) {
        // Se está mostrando erro, qualquer tecla limpa o erro primeiro
        if (erro) {
            limparTudo();
            if (cmd.equals("C") || cmd.equals("CE") || cmd.equals("BACK")) {
                return;
            }
        }

        if (cmd.length() == 1 && Character.isDigit(cmd.charAt(0))) {
            digitar(cmd);
            return;
        }

        switch (cmd) {
            case ".":    digitarPonto();                    break;
            // Operadores (precisam de dois números)
            case "+":
            case "-":
            case "*":
            case "/":
            case "^":
            case "MOD":  escolherOperador(cmd);             break;
            case "=":    calcularIgual();                   break;
            // Limpeza e edição
            case "C":    limparTudo();                      break;
            case "CE":   limparEntrada();                   break;
            case "BACK": apagarUltimo();                    break;
            case "NEG":  inverterSinal();                   break;
            case "%":    porcentagem();                     break;
            // Científico: constantes e ângulo
            case "PI":   inserirConstante(Math.PI);         break;
            case "E":    inserirConstante(Math.E);          break;
            case "ANG":  alternarAngulo();                  break;
            // Todo o resto são funções de um número só (SQRT, SIN, LN, ...)
            default:     aplicarUnaria(cmd);                break;
        }
    }

    // ---------- Entrada de números ----------

    private void digitar(String digito) {
        esperandoSegundo = false;
        if (novoNumero) {
            definirVisor(digito);
            novoNumero = false;
        } else if (visor.getText().equals("0")) {
            definirVisor(digito);            // evita "007"
        } else if (visor.getText().length() < 16) {
            definirVisor(visor.getText() + digito);
        }
    }

    private void digitarPonto() {
        esperandoSegundo = false;
        if (novoNumero) {
            definirVisor("0.");
            novoNumero = false;
        } else if (!visor.getText().contains(".")) {
            definirVisor(visor.getText() + ".");
        }
    }

    private void inserirConstante(double valor) {
        definirVisor(String.valueOf(valor)); // mantém a precisão total do double
        novoNumero = true;
        esperandoSegundo = false;
    }

    private void apagarUltimo() {
        if (novoNumero) {
            return; // não apaga resultado de uma conta
        }
        String texto = visor.getText();
        if (texto.length() <= 1 || (texto.length() == 2 && texto.startsWith("-"))) {
            definirVisor("0");
            novoNumero = true;
        } else {
            definirVisor(texto.substring(0, texto.length() - 1));
        }
    }

    private void inverterSinal() {
        String texto = visor.getText();
        if (texto.equals("0")) {
            return;
        }
        definirVisor(texto.startsWith("-") ? texto.substring(1) : "-" + texto);
    }

    // ---------- Operações com dois números ----------

    private void escolherOperador(String novoOperador) {
        // Conta em cadeia: 2 + 3 + ... calcula 2 + 3 antes de aceitar o próximo "+"
        if (operador != null && !esperandoSegundo) {
            if (!executarConta()) {
                return;
            }
        }
        valorAnterior = valorDoVisor();
        operador = novoOperador;
        novoNumero = true;
        esperandoSegundo = true;
        historico.setText(formatar(valorAnterior) + " " + simbolo(operador));
    }

    private void calcularIgual() {
        if (operador == null) {
            return;
        }
        double segundo = valorDoVisor();
        String conta = formatar(valorAnterior) + " " + simbolo(operador) + " " + formatar(segundo) + " =";
        if (executarConta()) {
            historico.setText(conta);
        }
        operador = null;
        esperandoSegundo = false;
    }

    /** Faz a conta valorAnterior (operador) valorDoVisor e mostra no visor. */
    private boolean executarConta() {
        double segundo = valorDoVisor();
        double resultado;

        switch (operador) {
            case "+": resultado = valorAnterior + segundo; break;
            case "-": resultado = valorAnterior - segundo; break;
            case "*": resultado = valorAnterior * segundo; break;
            case "/":
                if (segundo == 0) {
                    mostrarErro("Divisão por zero");
                    return false;
                }
                resultado = valorAnterior / segundo;
                break;
            case "^":
                resultado = Math.pow(valorAnterior, segundo);
                break;
            case "MOD":
                if (segundo == 0) {
                    mostrarErro("Divisão por zero");
                    return false;
                }
                resultado = valorAnterior % segundo;
                break;
            default: return false;
        }

        mostrarResultado(resultado);
        if (erro) {
            return false;
        }
        valorAnterior = resultado;
        novoNumero = true;
        esperandoSegundo = false;
        return true;
    }

    private void porcentagem() {
        double atual = valorDoVisor();
        double resultado;
        if (operador != null) {
            // Ex.: 200 + 10 %  ->  10% de 200 = 20
            resultado = valorAnterior * atual / 100.0;
        } else {
            resultado = atual / 100.0;
        }
        mostrarResultado(resultado);
        if (!erro) {
            novoNumero = true;
            esperandoSegundo = false;
        }
    }

    // ---------- Funções de um número só (padrão e científicas) ----------

    private void aplicarUnaria(String tipo) {
        double x = valorDoVisor();
        double r;
        String nome;

        switch (tipo) {
            // --- Padrão ---
            case "SQR":
                r = x * x;
                nome = "sqr";
                break;
            case "SQRT":
                if (x < 0) { mostrarErro("Entrada inválida"); return; }
                r = Math.sqrt(x);
                nome = "\u221A";
                break;
            case "INV":
                if (x == 0) { mostrarErro("Divisão por zero"); return; }
                r = 1.0 / x;
                nome = "1/";
                break;

            // --- Científicas: potências e raízes ---
            case "CUBE":
                r = x * x * x;
                nome = "cubo";
                break;
            case "CBRT":
                r = Math.cbrt(x);
                nome = "3\u221A";
                break;
            case "ABS":
                r = Math.abs(x);
                nome = "abs";
                break;
            case "EXP":
                r = Math.exp(x);
                nome = "e^";
                break;
            case "POW10":
                r = Math.pow(10, x);
                nome = "10^";
                break;
            case "POW2":
                r = Math.pow(2, x);
                nome = "2^";
                break;

            // --- Científicas: logaritmos ---
            case "LN":
                if (x <= 0) { mostrarErro("Entrada inválida"); return; }
                r = Math.log(x);
                nome = "ln";
                break;
            case "LOG":
                if (x <= 0) { mostrarErro("Entrada inválida"); return; }
                r = Math.log10(x);
                nome = "log";
                break;
            case "LOG2":
                if (x <= 0) { mostrarErro("Entrada inválida"); return; }
                r = Math.log(x) / Math.log(2);
                nome = "log2";
                break;

            // --- Científicas: fatorial ---
            case "FACT":
                if (x < 0 || x != Math.floor(x) || x > 170) {
                    mostrarErro("Entrada inválida");
                    return;
                }
                r = fatorial((int) x);
                nome = "fact";
                break;

            // --- Científicas: trigonometria (respeita DEG/RAD) ---
            case "SIN":
                r = limparRuido(Math.sin(paraRadianos(x)));
                nome = "sin";
                break;
            case "COS":
                r = limparRuido(Math.cos(paraRadianos(x)));
                nome = "cos";
                break;
            case "TAN":
                if (graus && Math.abs(x % 180) == 90) { mostrarErro("Entrada inválida"); return; }
                r = limparRuido(Math.tan(paraRadianos(x)));
                nome = "tan";
                break;
            case "ASIN":
                if (Math.abs(x) > 1) { mostrarErro("Entrada inválida"); return; }
                r = deRadianos(Math.asin(x));
                nome = "asin";
                break;
            case "ACOS":
                if (Math.abs(x) > 1) { mostrarErro("Entrada inválida"); return; }
                r = deRadianos(Math.acos(x));
                nome = "acos";
                break;
            case "ATAN":
                r = deRadianos(Math.atan(x));
                nome = "atan";
                break;

            // --- Científicas: hiperbólicas (não usam graus) ---
            case "SINH":
                r = Math.sinh(x);
                nome = "sinh";
                break;
            case "COSH":
                r = Math.cosh(x);
                nome = "cosh";
                break;
            case "TANH":
                r = Math.tanh(x);
                nome = "tanh";
                break;

            default:
                return; // comando desconhecido: ignora
        }

        historico.setText(tipo.equals("FACT") ? formatar(x) + "!" : nome + "(" + formatar(x) + ")");
        mostrarResultado(r);
        if (!erro) {
            novoNumero = true;
            esperandoSegundo = false;
        }
    }

    private double fatorial(int n) {
        double resultado = 1;
        for (int i = 2; i <= n; i++) {
            resultado *= i;
        }
        return resultado;
    }

    /** Converte o ângulo digitado para radianos, se estiver em modo DEG. */
    private double paraRadianos(double angulo) {
        return graus ? Math.toRadians(angulo) : angulo;
    }

    /** Converte o resultado de asin/acos/atan para graus, se estiver em modo DEG. */
    private double deRadianos(double radianos) {
        return graus ? Math.toDegrees(radianos) : radianos;
    }

    /** Faz sin(180°) mostrar 0 em vez de 0.0000000000000001224. */
    private double limparRuido(double valor) {
        return Math.abs(valor) < 1e-12 ? 0 : valor;
    }

    // ---------- Limpeza ----------

    private void limparTudo() {
        definirVisor("0");
        historico.setText(" ");
        valorAnterior = 0;
        operador = null;
        novoNumero = true;
        esperandoSegundo = false;
        erro = false;
    }

    private void limparEntrada() {
        definirVisor("0");
        novoNumero = true;
    }

    // =====================================================================
    // 5) FUNÇÕES AUXILIARES
    // =====================================================================

    private double valorDoVisor() {
        try {
            return Double.parseDouble(visor.getText());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** Escreve no visor e diminui a fonte se o texto for longo. */
    private void definirVisor(String texto) {
        visor.setText(texto);
        int tamanho;
        if (texto.length() <= 10)      tamanho = 40;
        else if (texto.length() <= 14) tamanho = 32;
        else if (texto.length() <= 18) tamanho = 26;
        else                           tamanho = 20;
        visor.setFont(new Font("SansSerif", Font.BOLD, tamanho));
    }

    private void mostrarResultado(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            mostrarErro("Resultado inválido");
            return;
        }
        definirVisor(formatar(valor));
    }

    private void mostrarErro(String mensagem) {
        definirVisor(mensagem);
        erro = true;
        operador = null;
        novoNumero = true;
        esperandoSegundo = false;
    }

    /**
     * Converte double em texto sem lixo: 5.0 vira "5", 0.1+0.2 vira "0.3".
     * Números muito grandes ou muito pequenos usam notação científica (1.5e+20).
     */
    private String formatar(double valor) {
        if (valor != 0 && (Math.abs(valor) >= 1e15 || Math.abs(valor) < 1e-9)) {
            String s = String.format(Locale.US, "%.8e", valor);
            return s.replaceAll("\\.?0+e", "e"); // remove zeros inúteis: 1.50000000e+20 -> 1.5e+20
        }
        BigDecimal bd = new BigDecimal(valor).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
        if (bd.scale() < 0) {
            bd = bd.setScale(0); // evita notação como 1E+3
        }
        return bd.toPlainString();
    }

    private String simbolo(String op) {
        switch (op) {
            case "*":   return "\u00D7"; // ×
            case "/":   return "\u00F7"; // ÷
            case "-":   return "\u2212"; // −
            case "MOD": return "mod";
            default:    return op;
        }
    }

    // =====================================================================
    // 6) PONTO DE ENTRADA DO PROGRAMA
    // =====================================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora().setVisible(true));
    }
}