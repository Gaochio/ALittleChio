package ui;

import controller.VideoController;
import entity.User;
import entity.Video;
import service.VideoServices;
import service.UserService;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javafx.embed.swing.JFXPanel;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.Scene;
import javafx.util.Duration;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;

import ui.MessagePageUI;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.scene.input.KeyCode;

public class HomePageUI extends JPanel {
    private int currentVideoId = -1;
    private VideoController controller;
    private List<Video> videoList;
    private int currentIndex = 0;
    private JLabel titleLabel, authorLabel,descriptionLabel, likeCountLabel, collectCountLabel;
    private JButton likeBtn, collectBtn, followBtn, prevBtn, nextBtn;
    private JButton commentBtn, shareBtn;
    private VideoServices videoServices;

    // 视频播放相关组件
    private JPanel videoPanel;
    private JFXPanel jfxPanel;          // 用于视频播放
    private JLabel imageLabel;           // 用于图片显示
    private MediaPlayer mediaPlayer;

    private JTextField searchField;          // 关键词输入框
    private JComboBox<String> categoryCombo; // 分类下拉框
    private JButton searchBtn;               // 搜索按钮
    private JButton resetBtn;                 // 重置按钮（显示全部）

    public HomePageUI(VideoController controller) {
        this.controller = controller;
        videoList = VideoServices.getInstance().getAllVideos();
        initUI();
        addMouseWheelListener(new VideoWheelListener());
        updateVideoDisplay();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 信息面板（标题、作者、点赞数、收藏数）
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        titleLabel = new JLabel();
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        authorLabel = new JLabel();
        authorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        descriptionLabel = new JLabel();
        descriptionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 18));

        likeCountLabel = new JLabel();
        collectCountLabel = new JLabel();

        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(authorLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(descriptionLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(likeCountLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(collectCountLabel);

        JPanel southContainer = new JPanel();
        southContainer.setLayout(new BoxLayout(southContainer, BoxLayout.Y_AXIS));
        southContainer.add(infoPanel,BorderLayout.WEST);

        // 创建顶部搜索栏面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        categoryCombo = new JComboBox<>();
        searchBtn = new JButton("搜索");
        resetBtn = new JButton("全部");


        searchPanel.add(new JLabel("关键词:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

// 创建北边容器，垂直放置搜索栏和信息面板
        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.add(searchPanel,BorderLayout.EAST);
        add(northContainer, BorderLayout.NORTH);



        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            String category = (String) categoryCombo.getSelectedItem();
            if ("全部".equals(category)) {
                category = null;
            }
            VideoServices service = VideoServices.getInstance();
            List<Video> filtered = service.searchVideos(keyword, category);
            if (filtered.isEmpty()) {
                JOptionPane.showMessageDialog(this, "没有找到匹配的视频");
            }
            videoList = filtered;          // 更新当前显示的视频列表
            currentIndex = 0;              // 重置到第一个视频
            updateVideoDisplay();          // 刷新界面
        });

        resetBtn.addActionListener(e -> {
            searchField.setText("");                // 清空关键词
            categoryCombo.setSelectedItem("全部");   // 恢复分类为“全部”
            videoList = VideoServices.getInstance().getAllVideos(); // 显示全部视频
            currentIndex = 0;
            updateVideoDisplay();
        });

        // 视频/图片显示区域 - 使用 CardLayout 管理两张卡片
        videoPanel = new JPanel(new CardLayout());
        videoPanel.setBackground(Color.BLACK);
        videoPanel.setPreferredSize(new Dimension(400, 400));

// 初始化 JFXPanel（用于视频播放）
        jfxPanel = new JFXPanel();
        jfxPanel.addMouseWheelListener(e -> {
            // 直接调用滚轮切换逻辑
            if (e.getWheelRotation() < 0) {
                if (currentIndex > 0) {
                    currentIndex--;
                    updateVideoDisplay();
                }
            } else if (e.getWheelRotation() > 0) {
                if (currentIndex < videoList.size() - 1) {
                    currentIndex++;
                    updateVideoDisplay();
                }
            }
        });

// 添加点击暂停/播放监听器
        jfxPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (mediaPlayer != null) {
                    Platform.runLater(() -> {
                        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                            mediaPlayer.pause();
                        } else {
                            mediaPlayer.play();
                        }
                    });
                }
            }
        });

        jfxPanel.setBackground(Color.BLACK);

// 图片显示标签
        imageLabel = new JLabel("", SwingConstants.CENTER);
        imageLabel.setForeground(Color.WHITE);
        imageLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        imageLabel.setBackground(Color.BLACK);
        imageLabel.setOpaque(true);

// 将两个组件作为卡片添加到 videoPanel
        videoPanel.add(jfxPanel, "video");
        videoPanel.add(imageLabel, "image");

        add(videoPanel, BorderLayout.CENTER);
        // 右侧按钮
        JPanel right = new JPanel();
        right.setLayout(new GridLayout(5, 1, 5, 5));
        right.setPreferredSize(new Dimension(120, 0));

        likeBtn = new JButton();
        collectBtn = new JButton();
        followBtn = new JButton();
        commentBtn = new JButton("💬 评论");
        shareBtn = new JButton("↗ 转发");
        add(right, BorderLayout.EAST);

        JButton[] btns = {likeBtn, collectBtn, followBtn, commentBtn, shareBtn};
        for (JButton btn : btns) {
            btn.setBackground(Color.BLACK);
            btn.setForeground(Color.WHITE);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        }
        right.add(likeBtn);
        right.add(commentBtn);
        right.add(shareBtn);
        right.add(collectBtn);
        right.add(followBtn);



        likeBtn.addActionListener(e -> handleLike());
        collectBtn.addActionListener(e -> handleCollect());
        followBtn.addActionListener(e -> handleFollow());
        commentBtn.addActionListener(e -> {
            if (controller.getCurrentUser() == null) {
                JOptionPane.showMessageDialog(this, "请先登录");
                return;
            }
            new CommentFrame(getCurrentVideo(), controller).setVisible(true);
        });
        shareBtn.addActionListener(e -> {
            // 获取当前登录用户
            User currentUser = controller.getCurrentUser();
            if (currentUser == null) {
                JOptionPane.showMessageDialog(this, "请先登录");
                return;
            }
            // 获取当前视频（假设已有 getCurrentVideo() 方法）
            Video v = getCurrentVideo();
            if (v == null) return;

            // 获取粉丝列表
            List<String> followers = currentUser.getFollowerUsernames();
            if (followers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "您还没有粉丝，无法转发");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "确定将《" + v.getTitle() + "》转发给所有粉丝吗？",
                    "确认转发",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            // 构造消息内容
            String content = currentUser.getNickname() + " 转发了你的视频《" + v.getTitle() + "》";

            // 遍历粉丝，发送带视频ID的转发消息
            for (String follower : followers) {
                MessagePageUI.sendMessage(follower, "forward", content,v.getId());
            }

            JOptionPane.showMessageDialog(this, "转发成功！已通知 " + followers.size() + " 位粉丝");
        });

        // 底部导航栏
        JPanel bottomNav = new JPanel(new GridLayout(1, 3)); // 改4为3
        bottomNav.setBackground(Color.WHITE);
        bottomNav.setPreferredSize(new Dimension(getWidth(), 50));

        JButton btnHome = new JButton("首页");
        JButton btnMsg = new JButton("消息");
        JButton btnMine = new JButton("我的");

        JButton[] navButtons = {btnHome, btnMsg, btnMine}; // 移除btnFriend
        for (JButton btn : navButtons) {
            btn.setForeground(Color.BLACK);
            btn.setBackground(Color.WHITE);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            bottomNav.add(btn);
        }

        southContainer.add(bottomNav, BorderLayout.SOUTH);
        add(southContainer, BorderLayout.SOUTH);

        // 底部导航按钮事件
        btnHome.addActionListener(e -> controller.switchToHome());
        btnMsg.addActionListener(e -> controller.switchToMessage());
        btnMine.addActionListener(e -> controller.switchToMine());
    }

    private void loadCategories() {
        categoryCombo.removeAllItems();
        categoryCombo.addItem("全部");
        List<Video> allVideos = VideoServices.getInstance().getAllVideos();
        Set<String> categories = new HashSet<>();
        for (Video v : allVideos) {
            if (v.getCategory() != null && !v.getCategory().trim().isEmpty()) {
                categories.add(v.getCategory().trim());
            }
        }
        List<String> sorted = new ArrayList<>(categories);
        Collections.sort(sorted);
        for (String cat : sorted) {
            categoryCombo.addItem(cat);
        }
    }

    // 鼠标滚轮监听器
    private class VideoWheelListener implements MouseWheelListener {
        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
            if (e.getWheelRotation() < 0) {
                if (currentIndex > 0) {
                    currentIndex--;
                    updateVideoDisplay();
                } else {
                    JOptionPane.showMessageDialog(HomePageUI.this, "到头了");
                }
            } else if (e.getWheelRotation() > 0) {
                if (currentIndex < videoList.size() - 1) {
                    currentIndex++;
                    updateVideoDisplay();
                } else {
                    JOptionPane.showMessageDialog(HomePageUI.this, "到底了");
                }
            }
        }
    }

    private Video getCurrentVideo() {
        return videoList.get(currentIndex);
    }

    public void refresh() {
        // 重置搜索条件
        searchField.setText("");
        categoryCombo.setSelectedItem("全部");
        // 重新加载分类
        loadCategories();
        // 恢复全部视频列表
        videoList = VideoServices.getInstance().getAllVideos();
        currentIndex = 0;
        updateVideoDisplay();
    }

    private boolean checkVideoPermission(Video video) {
        User currentUser = controller.getCurrentUser();
        String privacy = video.getPrivacy();
        if (privacy == null) privacy = "public";
        switch (privacy) {
            case "public":
                return true;
            case "fans":
                if (currentUser == null) return false;
                return currentUser.getFollowingUsernames().contains(video.getUploaderUsername());
            case "private":
                if (currentUser == null) return false;
                return currentUser.getUsername().equals(video.getUploaderUsername());
            default:
                return true;
        }
    }

    private void updateVideoDisplay() {
        if (videoList == null || videoList.isEmpty()) {
            titleLabel.setText("暂无视频");
            authorLabel.setText("");
            likeCountLabel.setText("");
            collectCountLabel.setText("");
            likeBtn.setEnabled(false);
            collectBtn.setEnabled(false);
            followBtn.setEnabled(false);
            commentBtn.setEnabled(false);
            shareBtn.setEnabled(false);
            prevBtn.setEnabled(false);
            nextBtn.setEnabled(false);
            return;
        }

        likeBtn.setEnabled(true);
        collectBtn.setEnabled(true);
        followBtn.setEnabled(true);
        commentBtn.setEnabled(true);
        shareBtn.setEnabled(true);

        Video v = getCurrentVideo();
        titleLabel.setText("标题：" + v.getTitle());
        authorLabel.setText("作者：" + v.getAuthor());

        String desc = v.getDescription();
        if (desc == null || desc.trim().isEmpty()) {
            descriptionLabel.setText("暂无描述");
        } else {
            // 限制显示长度，避免界面过于拥挤
            if (desc.length() > 50) {
                desc = desc.substring(0, 50) + "...";
            }
            descriptionLabel.setText("  "+ desc);
        }


        int likeCount = v.getLikeCount();
        int collectCount = v.getCollectCount();
        // 更新按钮状态
        User currentUser = controller.getCurrentUser();
        if (currentUser != null) {
            boolean liked = currentUser.getLikedVideoIds().contains(v.getId());
            likeBtn.setText(liked ? "<html><center><font color=red>❤</font> 已点赞<br><span style='font-size:10px;'>"+ likeCount+ "</span></center></html>"
                    : "<html><center><font color=White>❤</font> 点赞<br><span style='font-size:10px;'>"+ likeCount+ "</span></center></html>");

            boolean collected = currentUser.getCollectedVideoIds().contains(v.getId());
            collectBtn.setText(collected ? "<html><center><font color=yellow>⭐</font> 已收藏<br><span style='font-size:10px;'>"+ collectCount+ "</span></center></html>"
                    : "<html><center><font color=White>⭐</font> 收藏<br><span style='font-size:10px;'>"+ collectCount+ "</span></center></html>");

            boolean isSelf = currentUser.getUsername().equals(v.getUploaderUsername());
            boolean followed = currentUser.getFollowingUsernames().contains(v.getUploaderUsername());

            if (isSelf) {
                followBtn.setText("自己");
                followBtn.setEnabled(true);
            } else {
                followBtn.setText(followed ? "<html><font color=yellow>√</font> 已关注</html>" : "<html><font color=White>➕</font> 关注</html>");
            }
        } else {
            likeBtn.setText("<html><center><font color=White>❤</font> 点赞<br><span style='font-size:10px;'>"+likeCount+ "</span></center></html>");
            collectBtn.setText("<html><center><font color=White>⭐</font> 收藏<br><span style='font-size:10px;'>"+ collectCount+ "</span></center></html>");
            followBtn.setText("<html><font color=White>➕</font> 关注</html>");
            followBtn.setEnabled(true);
        }
        followBtn.setForeground(Color.WHITE);
        followBtn.setBackground(Color.BLACK);

        Video v2 = getCurrentVideo();
        if (!checkVideoPermission(v2)) {
            JOptionPane.showMessageDialog(this, "您没有权限观看此视频");
            // 尝试跳转到下一个视频
            if (currentIndex < videoList.size() - 1) {
                currentIndex++;
                updateVideoDisplay();
            } else if (currentIndex > 0) {
                currentIndex--;
                updateVideoDisplay();
            } else {
                showNoPermissionPlaceholder();
            }
            return;
        }

        // 播放视频或显示图片
        if(v.getId()!=currentVideoId) {
            currentVideoId = v.getId();
            playVideoOrShowImage(v.getVideoUrl());
        }
    }

    public boolean selectVideo(int videoId) {
        for (int i = 0; i < videoList.size(); i++) {
            if (videoList.get(i).getId() == videoId) {
                currentIndex = i;
                updateVideoDisplay();
                return true;
            }
        }
        return false;
    }

    private void showNoPermissionPlaceholder() {
        CardLayout cl = (CardLayout) videoPanel.getLayout();
        cl.show(videoPanel, "image");
        imageLabel.setIcon(null);
        imageLabel.setText("没有可播放的视频");
    }

    /** 根据文件类型播放视频或显示图片 */
    private void playVideoOrShowImage(String filePath) {
        System.out.println("尝试播放/显示: " + filePath);

        // 停止当前视频播放
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            showPlaceholder("文件不存在：" + filePath);
            return;
        }

        String fileName = file.getName().toLowerCase();
        if (fileName.endsWith(".mp4") || fileName.endsWith(".avi") ||
                fileName.endsWith(".mov") || fileName.endsWith(".mkv")) {
            // 视频文件，切换到 video 卡片
            CardLayout cl = (CardLayout) videoPanel.getLayout();
            cl.show(videoPanel, "video");

            Platform.runLater(() -> {
                try {
                    Media media = new Media(file.toURI().toString());
                    mediaPlayer = new MediaPlayer(media);
                    mediaPlayer.setRate(1.0);
                    mediaPlayer.setVolume(1.0);

                    // 获取当前视频的总时长（秒）——从 Video 对象中获取
                    Video currentVideo = getCurrentVideo();
                    int videoDuration = currentVideo.getDuration(); // 假设 Video 类已有 duration 字段

                    // 创建进度条，最大值设为视频总时长（秒）
                    Slider progressSlider = new Slider(0, videoDuration, 0);
                    progressSlider.setPrefHeight(20);
                    progressSlider.setStyle("-fx-background-color: transparent; -fx-control-inner-background: rgba(255,255,255,0.4); -fx-track-background: rgba(0,0,0,0.3);");

                    // 创建时长标签
                    Label timeLabel = new Label("00'00/" + formatDurationSeconds(videoDuration));
                    timeLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.5); -fx-font-size: 10px; -fx-font-family: '微软雅黑';");
                    timeLabel.setAlignment(Pos.CENTER_RIGHT);

                    // 将进度条和标签放入一个水平容器（标签在右）
                    HBox bottomBox = new HBox(5);
                    bottomBox.setAlignment(Pos.CENTER_LEFT);
                    bottomBox.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-padding: 2 5 2 5;");
                    bottomBox.getChildren().addAll(progressSlider, timeLabel);
                    HBox.setHgrow(progressSlider, Priority.ALWAYS);

                    // 创建中央 StackPane 用于叠加视频和播放按钮
                    StackPane centerPane = new StackPane();

                    MediaView mediaView = new MediaView(mediaPlayer);
                    mediaView.setPreserveRatio(true);

                    // 创建播放按钮（三角形）
                    Label playButton = new Label("▶");
                    playButton.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 48px; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 30px; -fx-padding: 10px 15px 10px 20px;");
                    playButton.setVisible(false); // 初始隐藏（播放状态）
                    playButton.setMouseTransparent(true); // 点击穿透

                    centerPane.getChildren().addAll(mediaView, playButton);
                    StackPane.setAlignment(playButton, Pos.CENTER);

                    // 设置 MediaView 尺寸
                    int sliderHeight = 30;
                    mediaView.setFitWidth(jfxPanel.getWidth());
                    mediaView.setFitHeight(jfxPanel.getHeight() - sliderHeight);

                    jfxPanel.addComponentListener(new ComponentAdapter() {
                        @Override
                        public void componentResized(ComponentEvent e) {
                            Platform.runLater(() -> {
                                mediaView.setFitWidth(jfxPanel.getWidth());
                                mediaView.setFitHeight(jfxPanel.getHeight() - sliderHeight);
                            });
                        }
                    });

                    // 点击 StackPane 暂停/播放
                    centerPane.setOnMouseClicked(event -> {
                        if (mediaPlayer != null) {
                            if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                                mediaPlayer.pause();
                                playButton.setVisible(true);
                            } else {
                                mediaPlayer.play();
                                playButton.setVisible(false);
                            }
                        }
                        event.consume();
                    });

                    // 监听播放状态自动更新按钮
                    mediaPlayer.statusProperty().addListener((obs, oldStatus, newStatus) -> {
                        if (newStatus == MediaPlayer.Status.PLAYING) {
                            playButton.setVisible(false);
                        } else if (newStatus == MediaPlayer.Status.PAUSED || newStatus == MediaPlayer.Status.STOPPED) {
                            playButton.setVisible(true);
                        }
                    });

                    // 监听播放时间更新，更新进度条和当前时间
                    mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                        double seconds = newTime.toSeconds();
                        if (!progressSlider.isValueChanging()) {
                            progressSlider.setValue(seconds);
                        }
                        String currentStr = formatDurationSeconds((int) seconds);
                        String totalStr = formatDurationSeconds(videoDuration);
                        timeLabel.setText(currentStr + "/" + totalStr);
                    });

                    // 进度条鼠标释放事件：跳转到指定位置
                    progressSlider.setOnMouseReleased(event -> {
                        double seekPos = progressSlider.getValue(); // 单位秒
                        Duration seekTo = Duration.seconds(seekPos);
                        mediaPlayer.seek(seekTo);
                    });

                    // 点击进度条跳转（可选，但建议保留）
                    progressSlider.setOnMouseClicked(event -> {
                        if (!progressSlider.isValueChanging()) {
                            double seekPos = progressSlider.getValue();
                            Duration seekTo = Duration.seconds(seekPos);
                            mediaPlayer.seek(seekTo);
                        }
                    });

                    // 键盘左右键跳转
                    progressSlider.setOnKeyReleased(event -> {
                        if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.RIGHT) {
                            double seekPos = progressSlider.getValue();
                            Duration seekTo = Duration.seconds(seekPos);
                            mediaPlayer.seek(seekTo);
                        }
                    });

                    // 布局：中央 StackPane，底部进度条+标签
                    BorderPane root = new BorderPane();
                    root.setStyle("-fx-background-color: black;");
                    root.setCenter(centerPane);
                    root.setBottom(bottomBox);

                    Scene scene = new Scene(root);
                    jfxPanel.setScene(scene);

                    mediaPlayer.setAutoPlay(true);
                    mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);

                    mediaPlayer.setOnError(() -> {
                        System.err.println("MediaPlayer 错误: " + mediaPlayer.getError());
                    });

                    System.out.println("JavaFX: 播放器初始化完成，开始播放");
                } catch (Exception e) {
                    e.printStackTrace();
                    showPlaceholder("无法播放视频：" + e.getMessage());
                }
            });
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") ||
                fileName.endsWith(".png") || fileName.endsWith(".gif")) {
            // 图片文件，切换到 image 卡片
            CardLayout cl = (CardLayout) videoPanel.getLayout();
            cl.show(videoPanel, "image");

            // 加载原始图片并计算缩放尺寸（保持比例，完整显示）
            ImageIcon originalIcon = new ImageIcon(filePath);
            Image originalImage = originalIcon.getImage();
            int imgWidth = originalImage.getWidth(null);
            int imgHeight = originalImage.getHeight(null);
            int panelWidth = videoPanel.getWidth();
            int panelHeight = videoPanel.getHeight();

            if (imgWidth > 0 && imgHeight > 0 && panelWidth > 0 && panelHeight > 0) {
                double widthRatio = (double) panelWidth / imgWidth;
                double heightRatio = (double) panelHeight / imgHeight;
                double scale = Math.min(widthRatio, heightRatio);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);
                Image scaledImage = originalImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setIcon(originalIcon);
            }
            imageLabel.setText("");
        } else {
            showPlaceholder("不支持的文件类型");
        }
    }

    /**
     * 辅助方法：将秒数格式化为 mm'ss
     */
    private String formatDurationSeconds(int totalSeconds) {
        if (totalSeconds <= 0) return "00'00";
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d'%02d", minutes, seconds);
    }



    /** 显示占位信息（当文件不存在或类型不支持时） */
    private void showPlaceholder(String message) {
        CardLayout cl = (CardLayout) videoPanel.getLayout();
        cl.show(videoPanel, "image");
        imageLabel.setIcon(null);
        imageLabel.setText(message);
    }

    private void handleLike() {
        User currentUser = controller.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        Video v = getCurrentVideo();
        VideoServices videoServices = VideoServices.getInstance();
        if (currentUser.getLikedVideoIds().contains(v.getId())) {
            videoServices.unlikeVideo(v.getId(), currentUser.getUsername());
        } else {
            videoServices.likeVideo(v.getId(), currentUser.getUsername());
        }
        User updatedUser = UserService.getInstance().getUser(currentUser.getUsername());
        controller.setCurrentUser(updatedUser);
        videoList = videoServices.getAllVideos();
        updateVideoDisplay();
    }

    private void handleCollect() {
        User currentUser = controller.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        Video v = getCurrentVideo();
        VideoServices videoServices = VideoServices.getInstance();
        if (currentUser.getCollectedVideoIds().contains(v.getId())) {
            videoServices.uncollectVideo(v.getId(), currentUser.getUsername());
        } else {
            videoServices.collectVideo(v.getId(), currentUser.getUsername());
        }
        User updatedUser = UserService.getInstance().getUser(currentUser.getUsername());
        controller.setCurrentUser(updatedUser);
        videoList = videoServices.getAllVideos();
        updateVideoDisplay();
    }

    /**
     * 从其他界面切回首页时调用，恢复浏览位置（不重置为第一个视频）
     */
    public void resume() {
        // 1. 重置搜索条件，确保回到全部视频模式
        searchField.setText("");
        categoryCombo.setSelectedItem("全部");
        loadCategories();  // 重新加载分类下拉框

        // 2. 重新获取最新视频列表（可能有新增或删除）
        videoList = VideoServices.getInstance().getAllVideos();

        if (videoList.isEmpty()) {
            currentIndex = 0;
            updateVideoDisplay();
            return;
        }

        // 3. 尝试定位到之前正在观看的视频
        int targetId = currentVideoId;  // 当前正在播放的视频ID
        if (targetId != -1) {
            for (int i = 0; i < videoList.size(); i++) {
                if (videoList.get(i).getId() == targetId) {
                    currentIndex = i;
                    updateVideoDisplay();
                    return;
                }
            }
            // 没找到（视频可能已被删除），提示并跳转到第一个
            JOptionPane.showMessageDialog(this, "您之前观看的视频已不存在，将为您播放第一个视频");
        }

        // 默认定位到第一个视频
        currentIndex = 0;
        updateVideoDisplay();
    }

    private void handleFollow() {
        User currentUser = controller.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            controller.showLogin();
            return;
        }
        Video currentVideo = getCurrentVideo();
        if (currentVideo == null) return;
        String authorUsername = currentVideo.getUploaderUsername();
        if (authorUsername == null || authorUsername.isBlank()) return;
        UserService userService = UserService.getInstance();
        User freshCurrentUser = userService.getUser(currentUser.getUsername());
        User author = userService.getUser(authorUsername);
        if (freshCurrentUser == null || author == null) {
            JOptionPane.showMessageDialog(this, "用户信息不存在，无法操作");
            return;
        }
        if (freshCurrentUser.getUsername().equals(authorUsername)) {
            JOptionPane.showMessageDialog(this, "不能关注自己");
            return;
        }
        boolean isFollowing = freshCurrentUser.getFollowingUsernames().contains(authorUsername);
        boolean success;
        if (isFollowing) {
            success = userService.unfollow(freshCurrentUser.getUsername(), authorUsername);
        } else {
            success = userService.follow(freshCurrentUser.getUsername(), authorUsername);
        }
        if (success) {
            User updatedUser = userService.getUser(freshCurrentUser.getUsername());
            controller.setCurrentUser(updatedUser);
            videoList = VideoServices.getInstance().getAllVideos();
            updateVideoDisplay();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败，请稍后重试");
        }
    }
}
