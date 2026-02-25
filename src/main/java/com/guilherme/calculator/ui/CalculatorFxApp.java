package com.guilherme.calculator.ui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import com.guilherme.calculator.ui.util.DateFormatter;
import com.guilherme.calculator.ui.util.NumberFormatter;
import javafx.scene.input.KeyEvent;

public class CalculatorFxApp extends Application {

    // -------- API --------
    private final String baseUrl = "http://localhost:8080";
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // -------- UI --------
    private final Label lblExpr = new Label("");
    private final Label lblResult = new Label("0");
    private final TextField txtHiddenInput = new TextField(); // opcional: captura teclado

    private final ToggleButton btnToggleSide = new ToggleButton("☰");
    private final VBox sidePanel = new VBox();
    private boolean sideOpen = false;

    private final ListView<CalcResponseDto> historyList = new ListView<>();
    //private final ListView<String> memoryList = new ListView<>();

    // estado simples
    private String currentExpression = "";

    @Override
    public void start(Stage stage) {
        
        // ----- TOP: display + toggle -----
        lblExpr.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        lblResult.setStyle("-fx-font-size: 40px; -fx-font-weight: bold;");

        VBox displayBox = new VBox(4, lblExpr, lblResult);
        displayBox.setPadding(new Insets(14));
        displayBox.setAlignment(Pos.CENTER_RIGHT);
        displayBox.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        btnToggleSide.setFocusTraversable(false);
        btnToggleSide.setStyle("-fx-font-size: 16px;");
        btnToggleSide.setOnAction(e -> toggleSide());

        HBox topBar = new HBox(10, btnToggleSide, new Region(), displayBox);
        HBox.setHgrow(topBar.getChildren().get(1), Priority.ALWAYS);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #f7f7f7; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

        // ----- CENTER: botões da calculadora -----
        GridPane grid = buildButtons();

        VBox center = new VBox(topBar, grid);
        VBox.setVgrow(grid, Priority.ALWAYS);

        // ----- RIGHT: painel lateral (Histórico/Memória) -----
        buildSidePanel();
        // começa fechado (fora da tela)
        sidePanel.setTranslateX(320);

        // ----- ROOT: StackPane para permitir “slide” do painel -----
        StackPane root = new StackPane(center, sidePanel);
        StackPane.setAlignment(sidePanel, Pos.CENTER_RIGHT);

        Scene scene = new Scene(root, 850, 520);
        
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
        switch (e.getCode()) {
            case ENTER -> onEquals();

            case BACK_SPACE -> {
                if (!currentExpression.isEmpty()) {
                    currentExpression =
                            currentExpression.substring(0, currentExpression.length() - 1);
                    updateDisplay();
                }
            }

            case ESCAPE -> clearAll(); // opcional

            default -> {
                String ch = e.getText();
                if (ch != null && !ch.isEmpty()) {
                    if (ch.matches("[0-9]")) append(ch);
                    else if ("+-*/()".contains(ch)) append(ch);
                    else if (ch.equals(",") || ch.equals(".")) append(".");
                }
            }
        }
        e.consume(); //impede que botões/listas roubem o evento
    });

        
        setupKeyboard(scene);
        
        // teclado (opcional)
        scene.setOnKeyPressed(ev -> {
            if (ev.getCode() == KeyCode.ESCAPE && sideOpen) toggleSide();
        });

        stage.setTitle("Calculator");
        stage.setScene(scene);
        stage.show();
        scene.getRoot().requestFocus();

        // carrega histórico ao abrir
        refreshHistory();
    }

    private GridPane buildButtons() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(14));
        grid.setHgap(10);
        grid.setVgap(10);

        // estilo geral
        grid.setStyle("-fx-background-color: #fafafa;");

        // linha de funções rápidas
        Button btnClear = mkBtn("C", () -> { 
            currentExpression = ""; 
            //updateDisplay(); 
            lblExpr.setText("");
            lblResult.setText("0");
        });
        Button btnBack  = mkBtn("⌫", () -> {
            if (!currentExpression.isEmpty()) {
                currentExpression = currentExpression.substring(0, currentExpression.length()-1);
                updateDisplay();
            }
        });
        Button btnParenL = mkBtn("(", () -> append("("));
        Button btnParenR = mkBtn(")", () -> append(")"));

        addRow(grid, 0, btnClear, btnBack, btnParenL, btnParenR);

        // números
        Button b7 = mkBtn("7", () -> append("7"));
        Button b8 = mkBtn("8", () -> append("8"));
        Button b9 = mkBtn("9", () -> append("9"));
        Button div = mkBtn("÷", () -> append("/"));

        addRow(grid, 1, b7, b8, b9, div);

        Button b4 = mkBtn("4", () -> append("4"));
        Button b5 = mkBtn("5", () -> append("5"));
        Button b6 = mkBtn("6", () -> append("6"));
        Button mul = mkBtn("×", () -> append("*"));

        addRow(grid, 2, b4, b5, b6, mul);

        Button b1 = mkBtn("1", () -> append("1"));
        Button b2 = mkBtn("2", () -> append("2"));
        Button b3 = mkBtn("3", () -> append("3"));
        Button sub = mkBtn("−", () -> append("-"));

        addRow(grid, 3, b1, b2, b3, sub);

        Button b0 = mkBtn("0", () -> append("0"));
        Button dot = mkBtn(".", () -> append("."));
        Button plus = mkBtn("+", () -> append("+"));
        Button eq = mkBtn("=", this::onEquals);
        eq.setStyle(eq.getStyle() + "; -fx-font-weight: bold;");

        addRow(grid, 4, b0, dot, plus, eq);

        // deixar botões crescerem
        for (int c = 0; c < 4; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            cc.setPercentWidth(25);
            grid.getColumnConstraints().add(cc);
        }
        for (int r = 0; r < 5; r++) {
            RowConstraints rc = new RowConstraints();
            rc.setVgrow(Priority.ALWAYS);
            grid.getRowConstraints().add(rc);
        }

        return grid;
    }

    private void buildSidePanel() {
        sidePanel.setPrefWidth(320);
        sidePanel.setMinWidth(320);
        sidePanel.setMaxWidth(320);
        sidePanel.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1 0 0 1;");
        sidePanel.setPadding(new Insets(10));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // --- Histórico ---
        historyList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(CalcResponseDto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                String left = item.expression == null ? "" : item.expression;
                String right = item.result == null ? "-" : String.valueOf(item.result);
                String date = DateFormatter.format(item.createdAt);

                Label l1 = new Label(left);
                l1.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

                Label l2 = new Label("= " + right);
                l2.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");

                Label l3 = new Label(date);
                l3.setStyle("-fx-font-size: 12px; -fx-text-fill: #777;");

                VBox box = new VBox(2, l1, l2, l3);
                box.setPadding(new Insets(8));
                setGraphic(box);
            }
        });

        // clique no histórico: recarrega expressão na tela
        historyList.setOnMouseClicked(e -> {
            CalcResponseDto selected = historyList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (selected.expression != null) {
                    currentExpression = selected.expression; // interno com ponto
                    updateDisplay();
                }
                lblResult.setText(NumberFormatter.format(selected.result));
                if (sideOpen) toggleSide();
            }
        });
        historyList.setFocusTraversable(false);

        Button btnRefresh = new Button("Atualizar");
        btnRefresh.setOnAction(e -> refreshHistory());

        VBox histBox = new VBox(10, btnRefresh, historyList);
        VBox.setVgrow(historyList, Priority.ALWAYS);

        Tab tabHist = new Tab("Histórico", histBox);

        // --- Memória (placeholder) ---
        //memoryList.getItems().setAll("implementar memória depois");
        //Tab tabMem = new Tab("Memória", memoryList);

        //tabs.getTabs().addAll(tabHist, tabMem);
        tabs.getTabs().addAll(tabHist);

        Button btnClose = new Button("Fechar");
        btnClose.setOnAction(e -> {
            if (sideOpen) toggleSide();
        });

        sidePanel.getChildren().setAll(tabs, btnClose);
        VBox.setVgrow(tabs, Priority.ALWAYS);
    }

    private void toggleSide() {
        sideOpen = !sideOpen;
        btnToggleSide.setSelected(sideOpen);

        TranslateTransition tt = new TranslateTransition(Duration.millis(180), sidePanel);
        tt.setToX(sideOpen ? 0 : 320);
        tt.play();
        if (!sideOpen) {
        lblExpr.getScene().getRoot().requestFocus();
    }
        
    }

    private Button mkBtn(String text, Runnable onClick) {
        Button b = new Button(text);
        b.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        b.setStyle("-fx-font-size: 18px;");
        b.setFocusTraversable(false);
        b.setOnAction(e -> onClick.run());
        return b;
    }

    private void addRow(GridPane grid, int row, Button... buttons) {
        for (int col = 0; col < buttons.length; col++) {
            grid.add(buttons[col], col, row);
        }
    }

    private void append(String s) {
        currentExpression += s;
        updateDisplay();
    }

    private void updateDisplay() {
        // lblExpr.setText(currentExpression);
        lblExpr.setText(currentExpression.replace('.', ','));
    }

    private void onEquals() {
       String exp = currentExpression;
       if (exp == null || exp.isBlank()) return;

       lblResult.setText("...");
       // chama backend em background
       new Thread(() -> {
           try {
               CalcResponseDto resp = apiCalc(exp);
               Platform.runLater(() -> {
                   currentExpression = (resp.expression != null) ? resp.expression : exp;
                   updateDisplay(); //aqui faz '.' -> ',' na tela
                   lblResult.setText(NumberFormatter.format(resp.result));
                   refreshHistory();
               });
           } catch (Exception ex) {
               Platform.runLater(() -> lblResult.setText("Erro"));
           }
       }).start();
    }

    // ---------------- API calls ----------------

    private CalcResponseDto apiCalc(String expression) throws Exception {
        String json = "{\"expression\":\"" + escapeJson(expression) + "\"}";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/calc"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 400) throw new RuntimeException(res.body());
        return mapper.readValue(res.body(), CalcResponseDto.class);
    }

    private void refreshHistory() {
        new Thread(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(baseUrl + "/api/history"))
                        .GET()
                        .build();
                HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() >= 400) throw new RuntimeException(res.body());

                List<CalcResponseDto> list = mapper.readValue(res.body(), new TypeReference<List<CalcResponseDto>>() {});
                Platform.runLater(() -> historyList.getItems().setAll(list));
            } catch (Exception ex) {
                Platform.runLater(() -> historyList.getItems().setAll(new ArrayList<>()));
            }
        }).start();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    
    private void setupKeyboard(Scene scene) {
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case ENTER -> onEquals();
                case BACK_SPACE -> {
                    if (!currentExpression.isEmpty()) {
                        currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
                        updateDisplay();
                    }
                }
                case ESCAPE -> {
                    // opcional: fecha histórico se aberto
                    if (sideOpen) toggleSide();
                }
                default -> {
                    String ch = e.getText();
                    if (ch == null || ch.isEmpty()) return;

                    // Aceita números e operadores básicos
                    if (ch.matches("[0-9]")) {
                        append(ch);
                    } else if (ch.equals("+") || ch.equals("-") || ch.equals("*") || ch.equals("/") ) {
                        append(ch);
                    } else if (ch.equals("(") || ch.equals(")")) {
                        append(ch);
                    } else if (ch.equals(".") || ch.equals(",")) {
                        // usuário pode digitar . ou , e a gente converte pra ponto internamente
                        append(".");
                    }
                }
            }
        });
    }
    
    private void clearAll() {
        currentExpression = "";
        lblExpr.setText("");
        lblResult.setText("0");
    }
    

    public static class CalcResponseDto {
        public Long id;
        public String expression;
        public Double result;
        public String createdAt;
    }

    public static void main(String[] args) {
        launch(args);
    }
}