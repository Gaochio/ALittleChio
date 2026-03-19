package ui;

import controller.VideoController;
import entity.User;
import entity.Video;
import service.VideoServices;
import util.VideoDurationUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class UploadVideoUI extends JPanel {
    private VideoController controller;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JLabel filePathLabel;
    private String selectedFilePath;
    private JButton selectFileBtn, uploadBtn, cancelBtn;
    private JCheckBox manualDurationCheck;  // 手动输入复选框

    public UploadVideoUI(VideoController controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("上传新视频", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("视频标题:"), gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        // 描述
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("视频描述:"), gbc);
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        gbc.gridx = 1;
        formPanel.add(descScroll, gbc);

        // 手动输入时长复选框
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("手动输入时长:"), gbc);
        manualDurationCheck = new JCheckBox("手动输入时长（秒）");
        gbc.gridx = 1;
        formPanel.add(manualDurationCheck, gbc);

        // 文件选择
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("视频文件:"), gbc);
        filePathLabel = new JLabel("未选择文件");
        filePathLabel.setForeground(Color.GRAY);
        gbc.gridx = 1;
        formPanel.add(filePathLabel, gbc);
        gbc.gridx = 2;
        selectFileBtn = new JButton("浏览...");
        formPanel.add(selectFileBtn, gbc);

        add(formPanel, BorderLayout.CENTER);

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout());
        uploadBtn = new JButton("上传");
        cancelBtn = new JButton("取消");
        buttonPanel.add(uploadBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // 事件
        selectFileBtn.addActionListener(e -> chooseFile());
        uploadBtn.addActionListener(e -> uploadVideo());
        cancelBtn.addActionListener(e -> controller.switchToMine());
    }

    private void chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".mp4") || name.endsWith(".avi") || name.endsWith(".mov") || name.endsWith(".mkv");
            }
            @Override
            public String getDescription() {
                return "视频文件 (*.mp4, *.avi, *.mov, *.mkv)";
            }
        });
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedFilePath = selectedFile.getAbsolutePath();
            filePathLabel.setText(selectedFile.getName());
            filePathLabel.setForeground(Color.BLACK);
        }
    }

    private void uploadVideo() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入视频标题");
            return;
        }
        if (selectedFilePath == null) {
            JOptionPane.showMessageDialog(this, "请选择视频文件");
            return;
        }
        User currentUser = controller.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            controller.switchToUpload();
            return;
        }

        String videoDesc = descriptionArea.getText().trim();
        File videoFile = new File(selectedFilePath);

        // 如果勾选了手动输入，直接走手动流程
        if (manualDurationCheck.isSelected()) {
            handleManualDuration(title, videoDesc, videoFile, currentUser);
            return;
        }

        // 否则自动获取时长
        JDialog loadingDialog = createLoadingDialog();
        new Thread(() -> {
            int duration = VideoDurationUtil.getDuration(videoFile);
            SwingUtilities.invokeLater(() -> {
                loadingDialog.dispose();
                if (duration > 0) {
                    saveVideo(title, videoDesc, videoFile.getAbsolutePath(), currentUser, duration);
                } else {
                    int option = JOptionPane.showConfirmDialog(this,
                            "无法自动获取视频时长，是否手动输入？",
                            "获取失败",
                            JOptionPane.YES_NO_OPTION);
                    if (option == JOptionPane.YES_OPTION) {
                        handleManualDuration(title, videoDesc, videoFile, currentUser);
                    }
                }
            });
        }).start();
        loadingDialog.setVisible(true);
    }

    private void handleManualDuration(String title, String description, File videoFile, User user) {
        String input = JOptionPane.showInputDialog(this, "请输入视频时长（秒）：");
        if (input == null) return;
        try {
            int duration = Integer.parseInt(input.trim());
            saveVideo(title, description, videoFile.getAbsolutePath(), user, duration);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "输入无效，请输入数字");
        }
    }

    private void saveVideo(String title, String description, String filePath, User user, int duration) {
        VideoServices service = VideoServices.getInstance();
        int newId = service.getAllVideos().stream().mapToInt(Video::getId).max().orElse(0) + 1;
        Video newVideo = new Video(newId, title, user.getNickname(), filePath,
                0, 0, user.getUsername(), duration);
        newVideo.setDescription(description);
        service.addVideo(newVideo);
        JOptionPane.showMessageDialog(this, "上传成功！时长：" + duration + " 秒");
        controller.switchToMine();
    }

    private JDialog createLoadingDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "正在处理", true);
        dialog.setLayout(new BorderLayout());
        JLabel label = new JLabel("正在解析视频信息，请稍候...", SwingConstants.CENTER);
        dialog.add(label, BorderLayout.CENTER);
        dialog.setSize(300, 100);
        dialog.setLocationRelativeTo(this);
        return dialog;
    }
}
