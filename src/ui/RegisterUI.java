package ui;

import controller.VideoController;
import entity.User;
import javax.swing.*;
import java.awt.*;
import service.UserService;
// 注册窗口，与登录窗口风格统一
public class RegisterUI extends JPanel {
    private JTextField tfUsername, tfNickname,tfPhone;
    private JPasswordField pfPassword, pfConfirm;
    private VideoController controller;
    private JComboBox<String> cbGender;
    private JTextArea taBio;
    private JButton btnRegister,btnToLogin;
    public RegisterUI(VideoController controller) {
        this.controller = controller;
        initUI();
    }
    private void initUI() {
        setLayout(new BorderLayout());
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0,0,200,200));


        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("用户注册");
        title.setFont(new Font("微软雅黑", Font.BOLD, 32));
        titlePanel.add(title);
        panel.add(titlePanel);
        panel.add(Box.createVerticalStrut(10));

        // 用户名（账号/手机号）
        JLabel lblUsername = new JLabel("账号/手机号：");
        lblUsername.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblUsername);
        panel.add(Box.createVerticalStrut(5));

        tfUsername = new JTextField(20);
        tfUsername.setMaximumSize(new Dimension(600, 80));
        tfUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(tfUsername);
        panel.add(Box.createVerticalStrut(10));

        // 昵称
        JLabel lblNickname = new JLabel("昵称：");
        lblNickname.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblNickname.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblNickname);
        panel.add(Box.createVerticalStrut(5));

        tfNickname = new JTextField(20);
        tfNickname.setMaximumSize(new Dimension(600, 80));
        tfNickname.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(tfNickname);
        panel.add(Box.createVerticalStrut(10));

        // 性别
        JLabel lblGender = new JLabel("性别：");
        lblGender.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblGender.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblGender);
        panel.add(Box.createVerticalStrut(5));

        cbGender = new JComboBox<>(new String[]{"男", "女", "保密"});
        cbGender.setMaximumSize(new Dimension(600, 80));
        cbGender.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(cbGender);
        panel.add(Box.createVerticalStrut(10));

        // 简介
        JLabel lblBio = new JLabel("简介：");
        lblBio.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblBio.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblBio);
        panel.add(Box.createVerticalStrut(5));

        taBio = new JTextArea(3, 20);
        taBio.setLineWrap(true);
        taBio.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(taBio);
        scrollPane.setMaximumSize(new Dimension(600, 120));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(10));

        // 密码
        JLabel lblPassword = new JLabel("密码：");
        lblPassword.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblPassword);
        panel.add(Box.createVerticalStrut(5));

        pfPassword = new JPasswordField(20);
        pfPassword.setMaximumSize(new Dimension(600, 80));
        pfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(pfPassword);
        panel.add(Box.createVerticalStrut(10));

        // 确认密码
        JLabel lblConfirm = new JLabel("确认密码：");
        lblConfirm.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblConfirm);
        panel.add(Box.createVerticalStrut(5));

        pfConfirm = new JPasswordField(20);
        pfConfirm.setMaximumSize(new Dimension(600,80));
        pfConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(pfConfirm);
        panel.add(Box.createVerticalStrut(20));
//         按钮
        JButton btnRegister= new JButton("注册");
        btnRegister.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e->doRegister(controller));
        panel.add(btnRegister);
        panel.add(Box.createVerticalStrut(10));

        JButton btnToLogin= new JButton("已有账号？去登录");
        btnToLogin.setFont(new Font("微软雅黑", Font.BOLD, 14));
        btnToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnToLogin.setContentAreaFilled(false);
        btnToLogin.setBorderPainted(false);
        btnToLogin.addActionListener(e->controller.openLogin());
        panel.add(btnToLogin);


        panel.add(Box.createVerticalGlue());

        add(panel, BorderLayout.CENTER);

    }

    // 注册逻辑
    private void doRegister(VideoController controller) {
        String username = tfUsername.getText().trim();
        String nickname = tfNickname.getText().trim();
        String password = new String(pfPassword.getPassword());
        String confirm = new String(pfConfirm.getPassword());
        String gender = (String) cbGender.getSelectedItem().toString();
        String bio = taBio.getText().trim();
        String phone = tfUsername.getText().trim();

        // 输入校验
        if (username.isEmpty() || nickname.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写完整信息！");
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "两次密码不一致！");
            return;
        }

        // 1. 生成用户ID（保持你原来的逻辑）
        int userId = (int) Long.parseLong("100000" + System.currentTimeMillis() % 100000);

        // 2. 创建用户对象，把用户名和密码也传进去
        User newUser = new User(
                userId,
                nickname,
                "default_avatar.png",
                0, 0, 0, 0,
                username,  // 新增：用户名
                password,   // 新增：密码
                phone,
                bio,
                gender
        );

        // 3. 调用 UserService 注册保存
        UserService.RegisterResult result =UserService.getInstance().register(newUser);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this, "注册成功！自动跳转到登录页");
            controller.openLogin();

        } else {
            JOptionPane.showMessageDialog(this, "注册失败：用户名已被占用！");
        }
    }
}

