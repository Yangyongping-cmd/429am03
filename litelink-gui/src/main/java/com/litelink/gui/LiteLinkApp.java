package com.litelink.gui;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.io.IOException;
import java.net.URL;

/**
 * LiteLink 主应用类
 * JavaFX应用入口
 */
public class LiteLinkApp extends Application {

    private static final Logger logger = LogManager.getLogger(LiteLinkApp.class);

    private static Stage primaryStage;
    private static AppConfig config;
    private static SystemTray systemTray;
    private static TrayIcon trayIcon;

    @Override
    public void start(Stage primaryStage) throws Exception {
        LiteLinkApp.primaryStage = primaryStage;
        this.config = AppConfig.getInstance();

        logger.info("{} 应用启动，版本: {}", AppConstants.APP_NAME, AppConstants.APP_VERSION);

        // 设置关闭处理
        primaryStage.setOnCloseRequest(event -> {
            if (config.isMinimizeToTray()) {
                event.consume();
                hideToTray();
            } else {
                shutdown();
            }
        });

        // 初始化系统托盘
        initSystemTray();

        // 加载主界面
        loadMainScene();

        // 显示窗口
        primaryStage.show();
        logger.info("主界面已加载");
    }

    /**
     * 加载主界面
     */
    private void loadMainScene() {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/MainView.fxml");
            if (fxmlUrl == null) {
                // 如果没有FXML文件，使用代码创建界面
                createMainScene();
                return;
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root, 900, 600);

            // 应用主题
            applyTheme(scene);

            primaryStage.setTitle(AppConstants.APP_NAME + " - 本地互联工具");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(500);

            // 设置窗口图标
            try {
                URL iconUrl = getClass().getResource("/images/icon.png");
                if (iconUrl != null) {
                    primaryStage.getIcons().add(new Image(iconUrl.toExternalForm()));
                }
            } catch (Exception e) {
                logger.warn("加载窗口图标失败: {}", e.getMessage());
            }

        } catch (IOException e) {
            logger.error("加载主界面失败: {}", e.getMessage());
            createMainScene();
        }
    }

    /**
     * 创建默认主界面（当没有FXML文件时）
     */
    private void createMainScene() {
        javafx.scene.layout.VBox root = new javafx.scene.layout.VBox();
        root.setStyle("-fx-padding: 20; -fx-spacing: 10;");

        javafx.scene.control.Label titleLabel = new javafx.scene.control.Label(AppConstants.APP_NAME);
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        javafx.scene.control.Label descLabel = new javafx.scene.control.Label(
                "轻量化本地互联工具 - 支持文件传输、内容整理、资源管理");
        descLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

        // 功能按钮区域
        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(20);
        buttonBox.setStyle("-fx-padding: 20 0;");

        javafx.scene.control.Button transferBtn = new javafx.scene.control.Button("文件传输");
        transferBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        transferBtn.setMinWidth(120);

        javafx.scene.control.Button contentBtn = new javafx.scene.control.Button("内容整理");
        contentBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        contentBtn.setMinWidth(120);

        javafx.scene.control.Button resourceBtn = new javafx.scene.control.Button("资源管理");
        resourceBtn.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        resourceBtn.setMinWidth(120);

        buttonBox.getChildren().addAll(transferBtn, contentBtn, resourceBtn);

        // 状态栏
        javafx.scene.control.Label statusLabel = new javafx.scene.control.Label("就绪");
        statusLabel.setStyle("-fx-text-fill: #888;");

        root.getChildren().addAll(titleLabel, descLabel, buttonBox, 
                new javafx.scene.layout.VBox(), statusLabel);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle(AppConstants.APP_NAME + " - 本地互联工具");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(500);
    }

    /**
     * 应用主题
     */
    private void applyTheme(Scene scene) {
        String theme = config.getTheme();
        try {
            URL cssUrl;
            if ("dark".equals(theme)) {
                cssUrl = getClass().getResource("/css/dark-theme.css");
            } else {
                cssUrl = getClass().getResource("/css/light-theme.css");
            }

            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
        } catch (Exception e) {
            logger.warn("加载主题样式失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化系统托盘
     */
    private void initSystemTray() {
        if (!SystemTray.isSupported()) {
            logger.info("系统托盘不受支持");
            return;
        }

        try {
            systemTray = SystemTray.getSystemTray();

            // 创建托盘图标（使用默认图标）
            java.awt.Image image = Toolkit.getDefaultToolkit().createImage("");
            PopupMenu popup = new PopupMenu();

            // 显示主窗口
            MenuItem showItem = new MenuItem("显示主窗口");
            showItem.addActionListener(e -> Platform.runLater(this::showFromTray));

            // 退出
            MenuItem exitItem = new MenuItem("退出");
            exitItem.addActionListener(e -> {
                Platform.runLater(this::shutdown);
            });

            popup.add(showItem);
            popup.addSeparator();
            popup.add(exitItem);

            trayIcon = new TrayIcon(image, AppConstants.APP_NAME, popup);
            trayIcon.setImageAutoSize(true);
            trayIcon.addActionListener(e -> Platform.runLater(this::showFromTray));

            systemTray.add(trayIcon);
            logger.info("系统托盘已初始化");

        } catch (AWTException e) {
            logger.error("初始化系统托盘失败: {}", e.getMessage());
        }
    }

    /**
     * 隐藏到系统托盘
     */
    private void hideToTray() {
        primaryStage.hide();
        logger.info("应用已最小化到系统托盘");

        if (trayIcon != null) {
            trayIcon.displayMessage(AppConstants.APP_NAME, 
                    "应用已最小化到系统托盘", TrayIcon.MessageType.INFO);
        }
    }

    /**
     * 从系统托盘显示
     */
    private void showFromTray() {
        primaryStage.show();
        primaryStage.toFront();
        logger.info("应用已从系统托盘恢复");
    }

    /**
     * 关闭应用
     */
    private void shutdown() {
        logger.info("应用正在关闭...");

        // 移除系统托盘图标
        if (systemTray != null && trayIcon != null) {
            systemTray.remove(trayIcon);
        }

        // 保存配置
        if (config != null) {
            config.saveConfig();
        }

        // 退出
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void stop() throws Exception {
        logger.info("应用停止");
        super.stop();
    }

    /**
     * 主方法
     */
    public static void main(String[] args) {
        // 设置系统属性以兼容Java 8
        System.setProperty("java.awt.headless", "false");
        launch(args);
    }

    /**
     * 获取主舞台
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * 获取配置
     */
    public static AppConfig getConfig() {
        return config;
    }
}
