package ui;// 文件: view/LoginUI.java

import service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import controller.VideoController;

public class LoginUI extends JPanel {
    private VideoController controller; // 用于回调控制器

    public LoginUI(VideoController controller) {
        this.controller = controller;
        setLayout(null);

        // --- 原来的界面初始化代码保持不变 ---
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        usernameLabel.setBounds(50, 50, 100, 50);
        add(usernameLabel);

        JTextField usernameField = new JTextField(30);
        usernameField.setBounds(150, 50, 200, 40);
        add(usernameField);

        JLabel passwordLabel = new JLabel("密码:");
        passwordLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        passwordLabel.setBounds(50, 110, 100, 50);
        add(passwordLabel);

        JPasswordField passwordField = new JPasswordField(30);
        passwordField.setBounds(150, 110, 200, 40);
        add(passwordField);

        JButton loginButton = new JButton("登录");
        loginButton.setBounds(130, 200, 100, 50);
        add(loginButton);

        JButton regButton = new JButton("注册");
        regButton.setBounds(130, 300, 100, 50);
        add(regButton);
        regButton.addActionListener(e -> controller.switchToRegister());
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "账号/密码不能为空！");
                    return;
                }

                UserService.LoginResult result = controller.login(username, password);
                if (result.isSuccess()) {
                    System.out.println("登录成功");
                    // 登录成功后 controller 已自动跳转首页，无需额外操作
                } else {
                    JOptionPane.showMessageDialog(null, result.getMessage());
                    passwordField.setText("");
                }
            }
        });

    }
}