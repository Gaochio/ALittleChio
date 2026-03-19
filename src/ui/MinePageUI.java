package ui;

import controller.VideoController;
import entity.User;
import service.UserService;
import service.VideoServices;
import entity.Video;

import java.util.ArrayList;
import java.awt.Cursor;
import java.awt.Frame;
import javax.swing.SwingUtilities;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class MinePageUI extends JPanel {
    private JLabel douyinId;
    private VideoController controller;
    private User currentUser;
    private JLabel avatarLabel;
    private JLabel nicknameLabel;
    private JLabel genderLabel;      // 新增：性别图标
    private JLabel bioLabel;         // 新增：简介文字
    private JLabel likeLabel, followLabel, fansLabel, mutualLabel;
    private JTabbedPane tabbedPane;
    private JPanel worksPanel;
    private JPanel collectsPanel;
    private JPanel likesPanel;
    private JButton adminBtn;

    public MinePageUI(VideoController controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(Color.WHITE);

        // ===================== 顶部蓝色背景栏 =====================
        JPanel topBar = new JPanel(new GridBagLayout());
        topBar.setBackground(new Color(0, 153, 255));
        topBar.setPreferredSize(new Dimension(getWidth(), 150));
        topBar.setMinimumSize(new Dimension(0, 150));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

// 头像 (跨两行)
        avatarLabel = new JLabel("默认头像", SwingConstants.CENTER);
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(Color.GRAY);
        avatarLabel.setPreferredSize(new Dimension(60, 60));
        avatarLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        topBar.add(avatarLabel, gbc);

// 编辑头像小按钮（放在头像下方）
        JButton editAvatarBtn = new JButton("+");
        editAvatarBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        editAvatarBtn.setForeground(Color.WHITE);
        editAvatarBtn.setBackground(new Color(0, 153, 255));
        editAvatarBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        editAvatarBtn.setPreferredSize(new Dimension(25, 25));
        editAvatarBtn.addActionListener(e -> chooseAvatar());
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        topBar.add(editAvatarBtn, gbc);

// 昵称
        nicknameLabel = new JLabel("未登录");
        nicknameLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        nicknameLabel.setForeground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        topBar.add(nicknameLabel, gbc);

// 抖音号
        douyinId = new JLabel("抖音号：--");
        douyinId.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        douyinId.setForeground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        topBar.add(douyinId, gbc);

// 性别和简介面板（放在第二列第三行，水平扩展）
        JPanel detailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        detailPanel.setOpaque(false);
        genderLabel = new JLabel("∞");
        genderLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        genderLabel.setForeground(Color.WHITE);
        genderLabel.setPreferredSize(new Dimension(30, 20));
        bioLabel = new JLabel("未填写简介");
        bioLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        bioLabel.setForeground(Color.WHITE);
        detailPanel.add(genderLabel);
        detailPanel.add(bioLabel);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // 水平扩展
        topBar.add(detailPanel, gbc);

// 右上角设置按钮
        JButton settingsBtn = new JButton("⚙");
        settingsBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        settingsBtn.setForeground(Color.WHITE);
        settingsBtn.setBackground(new Color(0, 153, 255));
        settingsBtn.setBorderPainted(false);
        settingsBtn.setFocusPainted(false);
        settingsBtn.setPreferredSize(new Dimension(40, 40));
        settingsBtn.addActionListener(e -> showSettingMenu());
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridheight = 3; // 跨三行
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.fill = GridBagConstraints.NONE;
        topBar.add(settingsBtn, gbc);

        topPanel.add(topBar);

        // ===================== 数据统计栏 =====================
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        statsPanel.setMinimumSize(new Dimension(0, 50));

        likeLabel = new JLabel("0\n获赞", SwingConstants.CENTER);
        followLabel = new JLabel("0\n关注", SwingConstants.CENTER);
        fansLabel = new JLabel("0\n粉丝", SwingConstants.CENTER);
        makeLabelClickable(followLabel,"follow");
        makeLabelClickable(fansLabel,"fans");

        statsPanel.add(likeLabel);
        statsPanel.add(followLabel);
        statsPanel.add(fansLabel);
        topPanel.add(statsPanel);

        // ===================== 编辑主页按钮 =====================
        JPanel editPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        editPanel.setBackground(Color.WHITE);
        editPanel.setMinimumSize(new Dimension(0, 50));

        JButton editProfileBtn = new JButton("编辑主页");
        editProfileBtn.addActionListener(e -> editProfile());
        editPanel.add(editProfileBtn);

        adminBtn = new JButton("管理后台");
        adminBtn.addActionListener(e -> controller.switchToAdminPanel());
        adminBtn.setVisible(false); // 默认隐藏，登录后根据角色显示
        editPanel.add(adminBtn);

        topPanel.add(editPanel);

        // ===================== 功能区 =====================
        JPanel funcPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        funcPanel.setBackground(Color.WHITE);
        funcPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        funcPanel.setMinimumSize(new Dimension(0, 80));
        topPanel.add(funcPanel);

        JPanel uploadPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        uploadPanel.setBackground(Color.WHITE);
        JButton uploadBtn = new JButton("上传视频");
        uploadBtn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        uploadBtn.addActionListener(e -> controller.switchToUpload());
        uploadPanel.add(uploadBtn);
        topPanel.add(uploadPanel);
        topPanel.add(Box.createVerticalStrut(10));

        // ===================== 作品/收藏/喜欢 标签页 =====================
        tabbedPane = new JTabbedPane();
        worksPanel = new JPanel();
        collectsPanel = new JPanel();
        likesPanel = new JPanel();

        worksPanel.setLayout(new BoxLayout(worksPanel, BoxLayout.Y_AXIS));
        collectsPanel.setLayout(new BoxLayout(collectsPanel, BoxLayout.Y_AXIS));
        likesPanel.setBackground(Color.WHITE);

        worksPanel.add(new JLabel("加载中...", SwingConstants.CENTER));
        collectsPanel.add(new JLabel("加载中...", SwingConstants.CENTER));
        likesPanel.add(new JLabel("加载中...", SwingConstants.CENTER));

        JScrollPane worksScroll = new JScrollPane(worksPanel);
        JScrollPane collectsScroll = new JScrollPane(collectsPanel);
        JScrollPane likesScroll = new JScrollPane(likesPanel);

        worksScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        collectsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        likesScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        tabbedPane.addTab("作品", worksPanel);
        tabbedPane.addTab("收藏", collectsPanel);
        tabbedPane.addTab("喜欢", likesPanel);

        // ===================== 底部导航栏 =====================
        JPanel bottomNav = new JPanel(new GridLayout(1, 3));
        bottomNav.setBackground(Color.WHITE);
        bottomNav.setPreferredSize(new Dimension(getWidth(), 50));

        JButton btnHome = new JButton("首页");
        JButton btnMsg = new JButton("消息");
        JButton btnMine = new JButton("我的");

        JButton[] navButtons = {btnHome, btnMsg, btnMine};
        for (JButton btn : navButtons) {
            btn.setForeground(Color.BLACK);
            btn.setBackground(Color.WHITE);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            bottomNav.add(btn);
        }

        btnHome.addActionListener(e -> controller.switchToHome());
        btnMsg.addActionListener(e -> controller.switchToMessage());
        btnMine.addActionListener(e -> JOptionPane.showMessageDialog(this, "当前已在我的主页"));

        // 组装主内容
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(bottomNav, BorderLayout.SOUTH);
    }

    private void showSettingMenu() {
        JPopupMenu settingMenu = new JPopupMenu();

        // 修改密码菜单项（新增）
        JMenuItem changePasswordItem = new JMenuItem("修改密码");
        changePasswordItem.addActionListener(e -> showChangePasswordDialog());
        settingMenu.add(changePasswordItem);

        // 切换账户菜单项（原有）
        JMenuItem switchAccountItem = new JMenuItem("切换账户");
        switchAccountItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定要切换账户吗？",
                    "切换账户",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                controller.openLogin();
            }
        });
        settingMenu.add(switchAccountItem);

        settingMenu.show(this, getWidth() - 60, 40);
    }

    private void showChangePasswordDialog() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }

        // 创建对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "修改密码", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(350, 220);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 旧密码
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("旧密码:"), gbc);
        JPasswordField oldField = new JPasswordField(15);
        gbc.gridx = 1;
        formPanel.add(oldField, gbc);

        // 新密码
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("新密码:"), gbc);
        JPasswordField newField = new JPasswordField(15);
        gbc.gridx = 1;
        formPanel.add(newField, gbc);

        // 确认新密码
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("确认密码:"), gbc);
        JPasswordField confirmField = new JPasswordField(15);
        gbc.gridx = 1;
        formPanel.add(confirmField, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {
            String oldPwd = new String(oldField.getPassword());
            String newPwd = new String(newField.getPassword());
            String confirmPwd = new String(confirmField.getPassword());

            if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "所有字段不能为空");
                return;
            }
            if (!newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(dialog, "新密码与确认密码不一致");
                return;
            }

            UserService userService = UserService.getInstance();
            boolean success = userService.changePassword(currentUser.getUsername(), oldPwd, newPwd);
            if (success) {
                JOptionPane.showMessageDialog(dialog, "密码修改成功，请重新登录");
                dialog.dispose();
                controller.openLogin(); // 跳转到登录页
            } else {
                JOptionPane.showMessageDialog(dialog, "旧密码错误，修改失败");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    public void setUser(User user) {
        this.currentUser = user;
        if (user == null) {
            // 未登录状态
            nicknameLabel.setText("未登录");
            douyinId.setText("抖音号：--");
            genderLabel.setText("∞");
            bioLabel.setText("未填写简介");
            likeLabel.setText("0\n获赞");
            followLabel.setText("0\n关注");
            fansLabel.setText("0\n粉丝");
            avatarLabel.setIcon(null);
            avatarLabel.setText("默认头像");
            adminBtn.setVisible(false);
            refreshVideoTabs();
            return;
        }

        // 更新昵称
        nicknameLabel.setText(user.getNickname());
        // 更新抖音号
        douyinId.setText("抖音号：" + user.getUserId());
        // 更新性别显示
        String gender = user.getGender();
        if ("男".equals(gender)) {
            genderLabel.setText("♂");
        } else if ("女".equals(gender)) {
            genderLabel.setText("♀");
        } else {
            genderLabel.setText("∞");
        }
        // 更新简介
        String bio = user.getBio();
        if (bio == null || bio.trim().isEmpty()) {
            bioLabel.setText("未填写简介");
        } else {
            bioLabel.setText(bio);
        }
        // 更新统计数据
        likeLabel.setText(user.getLikeCount() + "\n获赞");
        followLabel.setText(user.getFollowCount() + "\n关注");
        fansLabel.setText(user.getFansCount() + "\n粉丝");

        // 更新头像
        String avatarPath = user.getAvatar();
        if (avatarPath != null && !avatarPath.trim().isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(avatarPath);
                if (icon.getIconWidth() > 0) {
                    Image scaled = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                    avatarLabel.setIcon(new ImageIcon(scaled));
                    avatarLabel.setText("");
                } else {
                    throw new Exception("图片加载失败");
                }
            } catch (Exception e) {
                avatarLabel.setIcon(null);
                avatarLabel.setText("默认头像");
            }
        } else {
            avatarLabel.setIcon(null);
            avatarLabel.setText("默认头像");
        }

        // 控制管理后台按钮
        adminBtn.setVisible("admin".equals(user.getRole()));

        refreshVideoTabs();
    }

    private void refreshVideoTabs() {
        if (currentUser == null) {
            updatePanelWithMessage(worksPanel, "请先登录");
            updatePanelWithMessage(collectsPanel, "请先登录");
            updatePanelWithMessage(likesPanel, "请先登录");
            return;
        }

        VideoServices videoServices = VideoServices.getInstance();
        List<Video> allVideos = videoServices.getAllVideos();

        // 作品：上传者用户名等于当前用户名
        List<Video> works = allVideos.stream()
                .filter(v -> currentUser.getUsername().equals(v.getUploaderUsername()))
                .collect(Collectors.toList());

        // 收藏：ID在用户的收藏列表中
        List<Video> collects = allVideos.stream()
                .filter(v -> currentUser.getCollectedVideoIds().contains(v.getId()))
                .collect(Collectors.toList());

        // 喜欢：ID在用户的点赞列表中
        List<Video> likes = allVideos.stream()
                .filter(v -> currentUser.getLikedVideoIds().contains(v.getId()))
                .collect(Collectors.toList());

        updatePanelWithVideos(worksPanel, works, true);  // 作品面板显示删除按钮
        updatePanelWithVideos(collectsPanel, collects, false); // 收藏/喜欢不显示删除按钮
        updatePanelWithVideos(likesPanel, likes, false);
    }

    private void updatePanelWithVideos(JPanel panel, List<Video> videos, boolean showDelete) {
        panel.removeAll();
        if (videos.isEmpty()) {
            panel.setLayout(new BorderLayout());
            panel.add(new JLabel("暂无内容", SwingConstants.CENTER), BorderLayout.CENTER);
        } else {
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            for (Video v : videos) {
                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                itemPanel.setPreferredSize(new Dimension(100, 60));
                itemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

                JButton playBtn = new JButton(v.getTitle());
                playBtn.addActionListener(e ->
                        JOptionPane.showMessageDialog(panel, "播放视频：" + v.getTitle())
                );
                itemPanel.add(playBtn, BorderLayout.CENTER);

                if (showDelete) {
                    // 操作按钮面板（编辑 + 删除）
                    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
                    btnPanel.setOpaque(false);

                    JButton editBtn = new JButton("编辑");
                    editBtn.setPreferredSize(new Dimension(60, 30));
                    editBtn.addActionListener(e -> showEditVideoDialog(v));

                    JButton deleteBtn = new JButton("删除");
                    deleteBtn.setPreferredSize(new Dimension(60, 30));
                    deleteBtn.addActionListener(e -> {
                        int confirm = JOptionPane.showConfirmDialog(panel,
                                "确定删除《" + v.getTitle() + "》？",
                                "删除确认",
                                JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            boolean success = VideoServices.getInstance().deleteVideo(v.getId(),
                                    currentUser.getUsername());
                            if (success) {
                                JOptionPane.showMessageDialog(panel, "删除成功");
                                User updated = UserService.getInstance().getUser(currentUser.getUsername());
                                controller.setCurrentUser(updated);
                                setUser(updated);
                            } else {
                                JOptionPane.showMessageDialog(panel, "删除失败");
                            }
                        }
                    });

                    btnPanel.add(editBtn);
                    btnPanel.add(deleteBtn);
                    itemPanel.add(btnPanel, BorderLayout.EAST);
                }

                panel.add(itemPanel);
                panel.add(Box.createVerticalStrut(5));
            }
            panel.add(Box.createVerticalGlue());
        }
        panel.revalidate();
        panel.repaint();
    }

    private void showEditVideoDialog(Video video) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑视频", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("标题:"), gbc);
        JTextField titleField = new JTextField(video.getTitle(), 20);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        // 描述
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("描述:"), gbc);
        JTextArea descArea = new JTextArea(video.getDescription(), 3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        gbc.gridx = 1;
        formPanel.add(descScroll, gbc);

        // 分类
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("分类:"), gbc);
        JTextField categoryField = new JTextField(video.getCategory(), 20);
        gbc.gridx = 1;
        formPanel.add(categoryField, gbc);

        // 隐私设置
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("隐私:"), gbc);
        JPanel privacyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup group = new ButtonGroup();
        JRadioButton publicBtn = new JRadioButton("公开", "public".equals(video.getPrivacy()));
        JRadioButton fansBtn = new JRadioButton("仅粉丝可见", "fans".equals(video.getPrivacy()));
        JRadioButton privateBtn = new JRadioButton("仅自己可见", "private".equals(video.getPrivacy()));
        group.add(publicBtn);
        group.add(fansBtn);
        group.add(privateBtn);
        privacyPanel.add(publicBtn);
        privacyPanel.add(fansBtn);
        privacyPanel.add(privateBtn);
        gbc.gridx = 1;
        formPanel.add(privacyPanel, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // 按钮
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {
            video.setTitle(titleField.getText().trim());
            video.setDescription(descArea.getText().trim());
            video.setCategory(categoryField.getText().trim());
            if (publicBtn.isSelected()) video.setPrivacy("public");
            else if (fansBtn.isSelected()) video.setPrivacy("fans");
            else if (privateBtn.isSelected()) video.setPrivacy("private");
            VideoServices.getInstance().saveVideos();
            dialog.dispose();
            refreshVideoTabs(); // 刷新作品列表
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void updatePanelWithMessage(JPanel panel, String message) {
        panel.removeAll();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalGlue());
        panel.add(label);
        panel.add(Box.createVerticalGlue());
        panel.revalidate();
        panel.repaint();
    }

    // 选择头像
    private void chooseAvatar() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            currentUser.setAvatar(selectedFile.getAbsolutePath());
            // 立即更新头像显示
            ImageIcon icon = new ImageIcon(selectedFile.getAbsolutePath());
            Image scaled = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            avatarLabel.setIcon(new ImageIcon(scaled));
            avatarLabel.setText("");
            // 保存用户数据
            UserService.getInstance().saveUsers();
        }
    }

    // 编辑主页（昵称、简介、性别）
    private void editProfile() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }

        // 创建自定义对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "编辑个人资料", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(350, 250);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 昵称
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("昵称:"), gbc);
        JTextField nicknameField = new JTextField(currentUser.getNickname(), 15);
        gbc.gridx = 1;
        formPanel.add(nicknameField, gbc);

        // 简介
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("简介:"), gbc);
        JTextArea bioArea = new JTextArea(currentUser.getBio(), 3, 15);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        JScrollPane bioScroll = new JScrollPane(bioArea);
        gbc.gridx = 1;
        formPanel.add(bioScroll, gbc);

        // 性别
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("性别:"), gbc);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup group = new ButtonGroup();
        JRadioButton male = new JRadioButton("♂ 男");
        JRadioButton female = new JRadioButton("♀ 女");
        JRadioButton secret = new JRadioButton("∞ 保密");
        group.add(male);
        group.add(female);
        group.add(secret);
        genderPanel.add(male);
        genderPanel.add(female);
        genderPanel.add(secret);

        String currentGender = currentUser.getGender();
        if ("男".equals(currentGender)) {
            male.setSelected(true);
        } else if ("女".equals(currentGender)) {
            female.setSelected(true);
        } else {
            secret.setSelected(true);
        }

        gbc.gridx = 1;
        formPanel.add(genderPanel, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        // 按钮
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> {
            // 更新用户对象
            String newNickname = nicknameField.getText().trim();
            if (!newNickname.isEmpty()) {
                currentUser.setNickname(newNickname);
            }
            currentUser.setBio(bioArea.getText().trim());
            if (male.isSelected()) {
                currentUser.setGender("男");
            } else if (female.isSelected()) {
                currentUser.setGender("女");
            } else {
                currentUser.setGender("保密");
            }
            // 保存到文件
            UserService.getInstance().saveUsers();
            // 更新界面
            setUser(currentUser);
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void makeLabelClickable(JLabel label, String type) {
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (currentUser == null) {
                    JOptionPane.showMessageDialog(MinePageUI.this, "请先登录");
                    return;
                }
                new UserListDialog(MinePageUI.this, controller, type).setVisible(true);
            }
        });
    }

    public void refreshStats() {
        setUser(controller.getCurrentUser());
    }

    // 创建功能按钮
    private JButton createFuncBtn(String icon, String text) {
        JButton btn = new JButton("<html><center>" + icon + "<br>" + text + "</center></html>");
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        return btn;
    }
    private class UserListDialog extends JDialog {
        private VideoController controller;
        private MinePageUI parentUI;
        private String listType; // "mutual", "follow", "fans"
        private List<String> usernames;
        private JPanel listPanel;

        public UserListDialog(MinePageUI parent, VideoController controller, String listType) {
            super((Frame) SwingUtilities.getWindowAncestor(parent),
                    getListTypeTitle(listType), true);
            this.parentUI = parent;
            this.controller = controller;
            this.listType = listType;
            setSize(300, 400);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            loadUsernames();
            initUI();
        }

        private static String getListTypeTitle(String type) {
            switch (type) {
                case "follow": return "关注列表";
                case "fans": return "粉丝列表";
                default: return "用户列表";
            }
        }

        private void loadUsernames() {
            User current = controller.getCurrentUser();
            if (current == null) return;
            switch (listType) {
                case "mutual":
                    usernames = new ArrayList<>();
                    for (String f : current.getFollowingUsernames()) {
                        if (current.getFollowerUsernames().contains(f)) {
                            usernames.add(f);
                        }
                    }
                    break;
                case "follow":
                    usernames = new ArrayList<>(current.getFollowingUsernames());
                    break;
                case "fans":
                    usernames = new ArrayList<>(current.getFollowerUsernames());
                    break;
            }
        }

        private void initUI() {
            listPanel = new JPanel();
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            JScrollPane scrollPane = new JScrollPane(listPanel);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.getVerticalScrollBar().setUnitIncrement(20);
            add(scrollPane, BorderLayout.CENTER);

            refreshList();
        }

        private void refreshList() {
            listPanel.removeAll();
            if (usernames.isEmpty()) {
                listPanel.add(new JLabel("暂无用户", SwingConstants.CENTER));
            } else {
                UserService userService = UserService.getInstance();
                for (String username : usernames) {
                    User user = userService.getUser(username);
                    if (user == null) continue;
                    JPanel itemPanel = createUserItem(user);
                    listPanel.add(itemPanel);
                    listPanel.add(Box.createVerticalStrut(5));
                }
            }
            listPanel.revalidate();
            listPanel.repaint();
        }

        private JPanel createUserItem(User user) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            panel.setPreferredSize(new Dimension(0,40));
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
            panel.setMinimumSize(new Dimension(0,40));

            JLabel nameLabel = new JLabel(user.getNickname() + " (@" + user.getUsername() + ")");
            nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            panel.add(nameLabel, BorderLayout.CENTER);

            User current = controller.getCurrentUser();
            if (current != null && !current.getUsername().equals(user.getUsername())) {
                boolean isFollowing = current.getFollowingUsernames().contains(user.getUsername());
                boolean isFollowed = current.getFollowerUsernames().contains(user.getUsername());
                String btnText;
                if (isFollowing && isFollowed) {
                    btnText = "取消关注";
                } else if (isFollowing) {
                    btnText = "取消关注";
                } else {
                    btnText = "关注";
                }

                JButton actionBtn = new JButton(btnText);
                actionBtn.addActionListener(e -> handleFollowAction(user, actionBtn));
                panel.add(actionBtn, BorderLayout.EAST);
            }

            return panel;
        }

        private void handleFollowAction(User targetUser, JButton btn) {
            User current = controller.getCurrentUser();
            if (current == null) return;
            UserService userService = UserService.getInstance();
            boolean isFollowing = current.getFollowingUsernames().contains(targetUser.getUsername());
            boolean success;
            if (isFollowing) {
                success = userService.unfollow(current.getUsername(), targetUser.getUsername());
            } else {
                success = userService.follow(current.getUsername(), targetUser.getUsername());
            }
            if (success) {
                // 更新当前用户对象
                User updated = userService.getUser(current.getUsername());
                controller.setCurrentUser(updated);

                boolean nowFollowing = current.getFollowingUsernames().contains(targetUser.getUsername());
                boolean nowFollowed = current.getFollowerUsernames().contains(targetUser.getUsername());
                if (nowFollowing && nowFollowed) {
                    btn.setText("取消关注");
                }else if(nowFollowing){
                    btn.setText("取消关注");
                } else{
                    btn.setText("关注");
                }
                parentUI.refreshStats();
                loadUsernames();
                refreshList();
            }
        }
    }
}