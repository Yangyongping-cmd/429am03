package com.litelink.gui.controller;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import com.litelink.gui.LiteLinkApp;
import com.litelink.transfer.discovery.DeviceInfo;
import com.litelink.transfer.discovery.DiscoveryService;
import com.litelink.transfer.TransferService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * 主界面控制器
 */
public class MainController implements Initializable {

    private static final Logger logger = LogManager.getLogger(MainController.class);

    @FXML
    private BorderPane mainPane;

    @FXML
    private Label titleLabel;

    @FXML
    private TabPane tabPane;

    @FXML
    private Tab transferTab;

    @FXML
    private Tab contentTab;

    @FXML
    private Tab resourceTab;

    @FXML
    private Label statusLabel;

    @FXML
    private Label versionLabel;

    // 服务
    private AppConfig config;
    private DiscoveryService discoveryService;
    private TransferService transferService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.config = AppConfig.getInstance();

        // 初始化版本信息
        versionLabel.setText("v" + AppConstants.APP_VERSION);

        // 初始化服务
        initServices();

        // 初始化界面
        initUI();

        logger.info("主界面控制器已初始化");
    }

    /**
     * 初始化服务
     */
    private void initServices() {
        try {
            // 初始化发现服务
            discoveryService = new DiscoveryService();
            discoveryService.start();

            // 初始化传输服务
            transferService = new TransferService(discoveryService);
            transferService.start();

            updateStatus("服务已启动");

        } catch (Exception e) {
            logger.error("初始化服务失败: {}", e.getMessage());
            updateStatus("服务启动失败: " + e.getMessage());
        }
    }

    /**
     * 初始化界面
     */
    private void initUI() {
        // 设置标题
        titleLabel.setText(AppConstants.APP_NAME);

        // 监听Tab切换
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == transferTab) {
                updateStatus("传输模块 - 发现设备中...");
                refreshDevices();
            } else if (newTab == contentTab) {
                updateStatus("内容整理模块");
            } else if (newTab == resourceTab) {
                updateStatus("资源管理模块");
            }
        });
    }

    /**
     * 刷新设备列表
     */
    @FXML
    private void refreshDevices() {
        if (discoveryService == null) {
            return;
        }

        new Thread(() -> {
            List<DeviceInfo> devices = discoveryService.getOnlineDevices();
            Platform.runLater(() -> {
                updateStatus("发现 " + devices.size() + " 个设备在线");
            });
        }).start();
    }

    /**
     * 打开设置对话框
     */
    @FXML
    private void openSettings() {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/SettingsView.fxml");
            if (fxmlUrl == null) {
                // 使用简单对话框
                showSimpleSettings();
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Stage settingsStage = new Stage();
            settingsStage.setTitle("设置");
            settingsStage.initModality(Modality.APPLICATION_MODAL);
            settingsStage.initOwner(LiteLinkApp.getPrimaryStage());
            settingsStage.setScene(new Scene(root, 500, 400));
            settingsStage.setResizable(false);
            settingsStage.showAndWait();

        } catch (IOException e) {
            logger.error("打开设置对话框失败: {}", e.getMessage());
            showAlert(Alert.AlertType.ERROR, "错误", "无法打开设置对话框: " + e.getMessage());
        }
    }

    /**
     * 显示简单设置对话框
     */
    private void showSimpleSettings() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("设置");
        dialog.setHeaderText(AppConstants.APP_NAME + " 设置");

        ButtonType okButtonType = new ButtonType("确定", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // 创建设置表单
        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(10);
        content.setStyle("-fx-padding: 20;");

        // 设备名称
        javafx.scene.control.Label nameLabel = new javafx.scene.control.Label("设备名称:");
        javafx.scene.control.TextField nameField = new javafx.scene.control.TextField(config.getDeviceName());
        nameField.setPromptText("请输入设备名称");

        // 传输端口
        javafx.scene.control.Label portLabel = new javafx.scene.control.Label("传输端口:");
        javafx.scene.control.Spinner<Integer> portSpinner = new javafx.scene.control.Spinner<>(
                1024, 65535, config.getTransferPort());

        // 最小化到托盘
        javafx.scene.control.CheckBox trayCheckBox = new javafx.scene.control.CheckBox("最小化到系统托盘");
        trayCheckBox.setSelected(config.isMinimizeToTray());

        // 自动启动
        javafx.scene.control.CheckBox autoStartCheckBox = new javafx.scene.control.CheckBox("开机自动启动");
        autoStartCheckBox.setSelected(config.isAutoStart());

        content.getChildren().addAll(
                nameLabel, nameField,
                portLabel, portSpinner,
                trayCheckBox, autoStartCheckBox
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                config.setDeviceName(nameField.getText());
                config.setTransferPort(portSpinner.getValue());
                config.setMinimizeToTray(trayCheckBox.isSelected());
                config.setAutoStart(autoStartCheckBox.isSelected());
                config.saveConfig();
            }
            return null;
        });

        dialog.showAndWait();
    }

    /**
     * 显示关于对话框
     */
    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("关于 " + AppConstants.APP_NAME);
        alert.setHeaderText(AppConstants.APP_NAME + " - 本地互联工具");
        alert.setContentText(
                "版本: " + AppConstants.APP_VERSION + "\n\n" +
                "一款轻量化本地工具类应用，主打低配置、低内存占用、纯本地运行。\n\n" +
                "功能特性：\n" +
                "• 本地快捷传输 - 文件、文本、图片快速互传\n" +
                "• 内容快捷整理 - 剪贴板历史、收藏管理\n" +
                "• 简易资源管理 - 缓存清理、文件分类\n\n" +
                "所有数据本地存储，不上传网络，保障使用隐私。"
        );
        alert.showAndWait();
    }

    /**
     * 退出应用
     */
    @FXML
    private void exitApp() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认退出");
        alert.setHeaderText(null);
        alert.setContentText("确定要退出 " + AppConstants.APP_NAME + " 吗？");

        alert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                // 停止服务
                if (transferService != null && transferService.isRunning()) {
                    transferService.stop();
                }
                if (discoveryService != null && discoveryService.isRunning()) {
                    discoveryService.stop();
                }

                // 退出
                Platform.exit();
                System.exit(0);
            }
        });
    }

    /**
     * 更新状态信息
     */
    private void updateStatus(String message) {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(message);
            }
        });
    }

    /**
     * 显示提示框
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    // Getter 方法

    public AppConfig getConfig() {
        return config;
    }

    public DiscoveryService getDiscoveryService() {
        return discoveryService;
    }

    public TransferService getTransferService() {
        return transferService;
    }
}
