package mis.javafxbmi;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.InputStream;

public class DrinkApp extends Application {

    private int totalAmount = 0; // 購物車總金額
    private Label totalLabel;
    private TextArea orderListArea;
    private Label errorLabel;
    private ImageView drinkImageView;

    // 準備 6 種飲料商品（使用自己寫的 Drink 類別）
    private final Drink[] menu = {
            new Drink("珍珠奶茶", 55, "milk_tea.jpeg"),
            new Drink("四季春青茶", 35, "green_tea.jpeg"),
            new Drink("百香雙響炮", 60, "passion_fruit.jpeg"),
            new Drink("紅茶拿鐵", 65, "black_tea_latte.jpeg"),
            new Drink("黑糖鮮奶", 70, "brown_sugar.jpeg"),
            new Drink("翡翠檸檬", 50, "lemon_green.jpeg")
    };

    @Override
    public void start(Stage stage) {
        // === 左側：點餐操作區 ===
        Label titleLabel = new Label("Chill 茶飲點餐系統");
        titleLabel.getStyleClass().add("title-label");

        // 1. 選擇飲料 (ComboBox)
        ComboBox<Drink> drinkBox = new ComboBox<>();
        drinkBox.getItems().addAll(menu);
        drinkBox.getSelectionModel().selectFirst();

        // 圖片預覽區
        drinkImageView = new ImageView();
        drinkImageView.setFitWidth(160);
        drinkImageView.setFitHeight(160);
        drinkImageView.setPreserveRatio(true);
        updateDrinkImage(drinkBox.getValue().getImagePath());

        // 切換飲料時同步換圖片
        drinkBox.setOnAction(e -> {
            Drink selected = drinkBox.getValue();
            if (selected != null) {
                updateDrinkImage(selected.getImagePath());
            }
        });

        // 2. 新功能一：甜度與冰塊選擇
        ComboBox<String> sugarBox = new ComboBox<>();
        sugarBox.getItems().addAll("正常糖", "少糖", "微糖", "無糖");
        sugarBox.getSelectionModel().selectFirst();

        ComboBox<String> iceBox = new ComboBox<>();
        iceBox.getItems().addAll("正常冰", "少冰", "微冰", "去冰");
        iceBox.getSelectionModel().selectFirst();

        // 3. 新功能二：加料選項
        ComboBox<String> toppingBox = new ComboBox<>();
        toppingBox.getItems().addAll("不加料 ($0)", "加珍珠 (+$10)", "加椰果 (+$10)", "加布丁 (+$15)");
        toppingBox.getSelectionModel().selectFirst();

        // 4. 數量輸入
        TextField qtyField = new TextField("1");
        qtyField.setPromptText("請輸入正整數");

        // 5. 新功能三：自備環保杯折 5 元
        CheckBox cupCheck = new CheckBox("自備環保杯（每杯折 5 元）");

        // 用 GridPane 排整齊
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.add(new Label("選擇飲料："), 0, 0);
        formGrid.add(drinkBox, 1, 0);
        formGrid.add(new Label("甜度："), 0, 1);
        formGrid.add(sugarBox, 1, 1);
        formGrid.add(new Label("冰塊："), 0, 2);
        formGrid.add(iceBox, 1, 2);
        formGrid.add(new Label("加料："), 0, 3);
        formGrid.add(toppingBox, 1, 3);
        formGrid.add(new Label("杯數："), 0, 4);
        formGrid.add(qtyField, 1, 4);

        errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        Button addBtn = new Button("加入訂單");
        addBtn.getStyleClass().add("primary-btn");

        Button clearBtn = new Button("清空訂單");
        clearBtn.getStyleClass().add("secondary-btn");

        HBox btnBox = new HBox(10, addBtn, clearBtn);
        btnBox.setAlignment(Pos.CENTER_LEFT);

        VBox leftPane = new VBox(12, titleLabel, drinkImageView, formGrid, cupCheck, errorLabel, btnBox);
        leftPane.setPadding(new Insets(20));
        leftPane.setAlignment(Pos.TOP_CENTER);
        leftPane.setPrefWidth(340);

        // === 右側：訂單明細區 ===
        Label cartTitle = new Label("我的訂單明細");
        cartTitle.getStyleClass().add("subtitle-label");

        orderListArea = new TextArea();
        orderListArea.setEditable(false);
        orderListArea.setPrefHeight(340);
        orderListArea.setPromptText("尚未點餐...");

        totalLabel = new Label("總金額：$0");
        totalLabel.getStyleClass().add("total-label");

        VBox rightPane = new VBox(12, cartTitle, orderListArea, totalLabel);
        rightPane.setPadding(new Insets(20));
        rightPane.setPrefWidth(360);

        // === 外層使用 HBox ===
        HBox root = new HBox(15, leftPane, rightPane);
        root.setPadding(new Insets(10));

        // === 按鈕事件與防呆 (try-catch) ===
        addBtn.setOnAction(e -> {
            errorLabel.setText("");
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                if (qty <= 0) {
                    errorLabel.setText("錯誤：杯數必須大於 0！");
                    return;
                }

                Drink selectedDrink = drinkBox.getValue();
                String sugar = sugarBox.getValue();
                String ice = iceBox.getValue();
                String topping = toppingBox.getValue();
                boolean bringCup = cupCheck.isSelected();

                int toppingPrice = 0;
                if (topping.contains("$10")) toppingPrice = 10;
                else if (topping.contains("$15")) toppingPrice = 15;

                // 呼叫 Drink 類別的方法計算小計
                int subtotal = selectedDrink.calculateSubtotal(qty, toppingPrice, bringCup);
                totalAmount += subtotal;

                String cupText = bringCup ? " / 環保杯" : "";
                String itemLine = String.format("%s x%d (%s/%s/%s%s) = $%d\n",
                        selectedDrink.getName(), qty, sugar, ice, topping, cupText, subtotal);

                orderListArea.appendText(itemLine);
                totalLabel.setText("總金額：$" + totalAmount);

            } catch (NumberFormatException ex) {
                errorLabel.setText("錯誤：杯數請輸入正確的數字！");
            }
        });

        clearBtn.setOnAction(e -> {
            orderListArea.clear();
            totalAmount = 0;
            totalLabel.setText("總金額：$0");
            errorLabel.setText("");
        });

        Scene scene = new Scene(root, 740, 590);
        // 載入 CSS
        var cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Chill 茶飲點餐系統");
        stage.setScene(scene);
        stage.show();
    }

    // 載入圖片的方法（如果找不到圖片也不會當掉）
    private void updateDrinkImage(String fileName) {
        InputStream is = getClass().getResourceAsStream("/images/" + fileName);
        if (is != null) {
            drinkImageView.setImage(new Image(is));
        } else {
            drinkImageView.setImage(null);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}