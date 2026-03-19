package ui;

import controller.VideoController;
import entity.User;
import javax.swing.*;
import java.awt.*;


public class MainApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private LoginUI loginPanel;
    private RegisterUI registerPanel;
    private HomePageUI homePanel;      // 主页面板（复用）
    private MessagePageUI messagePanel;
    private MinePageUI minePanel;
    private UploadVideoUI uploadPanel;
    private VideoController controller;
    private AdminPanelUI adminPanel;

    public MainApp(VideoController controller) {
        this.controller = controller;
        controller.setMainApp(this);
        setTitle("短视频APP");
        setSize(500, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // 初始化所有页面面板
        loginPanel = new LoginUI(controller);
        registerPanel = new RegisterUI(controller);
        homePanel = new HomePageUI(controller);      // 只创建一次
        messagePanel = new MessagePageUI(controller);
        minePanel = new MinePageUI(controller);
        uploadPanel = new UploadVideoUI(controller);
        adminPanel = new AdminPanelUI(controller);

        cardPanel.add(adminPanel, "Admin");
        cardPanel.add(loginPanel, "Login");
        cardPanel.add(registerPanel, "Register");
        cardPanel.add(homePanel, "Home");
        cardPanel.add(messagePanel, "Message");
        cardPanel.add(minePanel, "Mine");
        cardPanel.add(uploadPanel, "Upload");

        add(cardPanel);
    }

    public void switchToUpload() {
        cardLayout.show(cardPanel, "Upload");
    }

    public void switchToLogin() {
        cardLayout.show(cardPanel, "Login");
    }

    public void switchToRegister() {
        cardLayout.show(cardPanel, "Register");
    }

    public void switchToHome() {
        homePanel.resume();
        cardLayout.show(cardPanel, "Home");
        // 如果需要刷新主页数据（例如上传新视频后），可以在这里调用 homePanel.refresh()
        // homePanel.refresh();
    }

    public void switchToMessage() {
        messagePanel.refresh();
        cardLayout.show(cardPanel, "Message");
    }

    public void switchToMine(User currentUser) {
        minePanel.setUser(currentUser); // 更新用户数据
        cardLayout.show(cardPanel, "Mine");
    }

    public void showVideo(int videoId) {
        if (homePanel.selectVideo(videoId)) {
            switchToHome(); // 切换到首页并显示该视频
        } else {
            JOptionPane.showMessageDialog(this, "视频不存在或已删除");
        }
    }

    // 添加切换方法
    public void switchToAdminPanel() {
        cardLayout.show(cardPanel, "Admin");
    }
}