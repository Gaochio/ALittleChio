package controller;

import ui.MainApp;
import entity.User;
import service.UserService;

import javax.swing.*;

// 确保全局唯一实例，统一维护用户状态和主窗口
public class VideoController {
    // 1. 严格单例：volatile保证可见性，防止指令重排
    private static volatile VideoController instance;
    private User currentUser; // 全局唯一用户状态
    private MainApp mainApp; // 全局唯一主窗口

    // 私有构造，禁止外部新建
    private VideoController() {}

    // 双重校验锁，确保单例绝对唯一
    public static VideoController getInstance() {
        if (instance == null) {
            synchronized (VideoController.class) {
                if (instance == null) {
                    instance = new VideoController();
                }
            }
        }
        return instance;
    }

    public synchronized void setCurrentUser(User user) {
        this.currentUser = user;
    }
    // 程序入口：只启动一次，避免多窗口
    public void start() {
        if (mainApp == null) {
            mainApp = new MainApp(this); // 绑定控制器到主窗口
            mainApp.setTitle("短视频APP");
            mainApp.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainApp.setSize(650, 1000);
            mainApp.setLocationRelativeTo(null);
            mainApp.switchToLogin(); // 初始显示登录页
            mainApp.setVisible(true);
        } else {
            mainApp.toFront(); // 已有主窗口，直接置顶
        }
    }

    // 登录验证：成功后更新全局用户
    public UserService.LoginResult login(String username, String password) {
        UserService.LoginResult result = UserService.getInstance().login(username, password);
        if (result.isSuccess()) {
            currentUser = result.getUser(username);
            mainApp.switchToHome(); // 登录成功，跳转首页
        }
        return result;
    }

    // 页面跳转：统一由控制器管理，避免新建窗口
    public void switchToHome() {
        if (mainApp != null) mainApp.switchToHome();
    }

    public void switchToUpload() {
        if (mainApp != null) mainApp.switchToUpload();
    }
    public void switchToMessage() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(null, "请先登录！");
            mainApp.switchToLogin();
            return;
        }
        mainApp.switchToMessage();
    }

    public void switchToRegister() {

        if(mainApp != null) mainApp.switchToRegister();
    }

    public void playVideoById(int videoId) {
        if (mainApp != null) {
            mainApp.showVideo(videoId);
        } else {
            start(); // 如果主窗口未初始化，先启动
            SwingUtilities.invokeLater(() -> {
                if (mainApp != null) {
                    mainApp.showVideo(videoId);
                }
            });
        }
    }

    public void switchToAdminPanel() {
        if (currentUser != null && "admin".equals(currentUser.getRole())) {
            if (mainApp != null) mainApp.switchToAdminPanel();
        } else {
            JOptionPane.showMessageDialog(null, "无权限访问");
        }
    }

    public void switchToMine() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(null, "请先登录！");
            mainApp.switchToLogin();
            return;
        }
        mainApp.switchToMine(currentUser);
    }

    // 供UI获取全局状态
    public synchronized User getCurrentUser() {
        return currentUser;
    }

    // 绑定主窗口（仅MainApp调用）
    public synchronized void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    public void openLogin() {
        if (mainApp != null) {
            mainApp.switchToLogin();
        }
        else {
            start();
        }
    }

    public void showLogin() {
    }

}
