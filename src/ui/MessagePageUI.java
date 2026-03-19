package ui;
import controller.VideoController;
import entity.User;
import service.UserService;
import service.VideoServices;
import entity.Video;
import entity.Comment;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

// 消息实体类：封装单条消息的属性
class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private String type; // like/comment/follow
    private String content;
    private String time;
    private boolean isRead; // 是否已读
    private int videoId;
    public Message(String type, String content ){
        this(type,content,0);

    }
    public Message(String type, String content, int videoId) {
        this.type = type;
        this.content = content;
        this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.isRead = false;
        this.videoId = videoId;
    }
    // Getter & Setter
    public String getType() { return type; }
    public String getContent() { return content; }
    public String getTime() { return time; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public int getVideoId() { return videoId; }
    public void setVideoId(int videoId) { this.videoId = videoId; }
}
// 消息数据持久化工具：本地保存消息到文件
class MessageDataUtil {
    private static final String MSG_FILE = "messages.dat";
    private static Map<String, List<Message>> userMessages = new HashMap<>(); // 键：用户名
    // 加载当前用户的消息
    @SuppressWarnings("unchecked")
    public static synchronized List<Message> loadMessages(String username) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(MSG_FILE))) {
            userMessages = (Map<String, List<Message>>) ois.readObject();
        } catch (Exception e) {
            userMessages = new HashMap<>();
        }
        return userMessages.getOrDefault(username, new ArrayList<>());
    }
    // 保存当前用户的消息
    public static synchronized void saveMessages(String username, List<Message> messages) {
        userMessages.put(username, messages);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(MSG_FILE))) {
            oos.writeObject(userMessages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void addMessage(String username,String type, String content,int videoId) {
        List<Message> msgs = loadMessages(username);
        msgs.add(0, new Message(type,content,videoId)); // 最新消息排在最前面
        saveMessages(username, msgs);
    }

    // 新增单条消息
    public static synchronized void addMessage(String username, Message msg) {
        List<Message> msgs = loadMessages(username);
        msgs.add(0, msg); // 最新消息排在最前面
        saveMessages(username, msgs);
    }
}
public class MessagePageUI extends JPanel {
    private VideoController controller;
    private User currentUser;
    private List<Message> messageList;
    private JPanel msgContentPanel; // 消息列表容器
    private JScrollPane msgScrollPanel; // 滚动面板
    public MessagePageUI(VideoController controller) {
        this.controller = controller;
        this.currentUser = controller.getCurrentUser();
        this.messageList = new ArrayList<>();
        initUI();
        loadAndShowMessages(); // 初始化加载消息
    }
    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 1. 顶部标题+功能按钮面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(0, 153, 255));
        topPanel.setPreferredSize(new Dimension(getWidth(), 60));
        // 标题
        JLabel title = new JLabel("消息中心");
        title.setFont(new Font("微软雅黑", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        topPanel.add(title, BorderLayout.WEST);
        // 功能按钮：刷新、清空
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        btnPanel.setOpaque(false);
        JButton refreshBtn = new JButton("全部");
        JButton clearBtn = new JButton("清空");
        styleBtn(refreshBtn);
        styleBtn(clearBtn);
        refreshBtn.addActionListener(e -> loadAndShowMessages());
        clearBtn.addActionListener(e -> clearAllMessages());
        btnPanel.add(refreshBtn);
        btnPanel.add(clearBtn);
        topPanel.add(btnPanel, BorderLayout.EAST);

        // 2. 消息分类标签（点赞/评论/关注，已移除“所有消息”）
        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        tabPanel.setBackground(Color.WHITE);
        // 修正：底部边框
        tabPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        JButton likeTab = new JButton("点赞通知");
        JButton commentTab = new JButton("评论通知");
        JButton followTab = new JButton("关注通知");
        styleTabBtn(likeTab);
        styleTabBtn(commentTab);
        styleTabBtn(followTab);

        JButton forwardTab = new JButton("转发通知");
        styleTabBtn(forwardTab);
        // 标签点击事件：筛选消息
        likeTab.addActionListener(e -> filterMessages("like"));
        commentTab.addActionListener(e -> filterMessages("comment"));
        followTab.addActionListener(e -> filterMessages("follow"));
        forwardTab.addActionListener(e -> filterMessages("forward"));


        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.add(topPanel);
        northContainer.add(tabPanel);
        add(northContainer, BorderLayout.NORTH);
        // 3. 消息列表容器（核心）
        msgContentPanel = new JPanel();
        msgContentPanel.setLayout(new BoxLayout(msgContentPanel, BoxLayout.Y_AXIS));
        msgContentPanel.setBackground(Color.WHITE);
        msgContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        msgScrollPanel = new JScrollPane(msgContentPanel);
        msgScrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        msgScrollPanel.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        msgScrollPanel.getVerticalScrollBar().setUnitIncrement(20);
        add(msgScrollPanel, BorderLayout.CENTER);
        // 4. 底部导航栏（保留首页/消息/我的，无朋友）
        JPanel bottomNav = new JPanel(new GridLayout(1, 3));
        bottomNav.setBackground(Color.WHITE);
        bottomNav.setPreferredSize(new Dimension(getWidth(), 50));
        bottomNav.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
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
        btnMsg.setBackground(new Color(0, 153, 255));
        btnMsg.setForeground(Color.WHITE); // 消息页高亮
        // 导航事件
        btnHome.addActionListener(e -> controller.switchToHome());
        btnMsg.addActionListener(e -> controller.switchToMessage());
        btnMine.addActionListener(e -> controller.switchToMine());
        bottomNav.add(btnHome);
        bottomNav.add(btnMsg);
        bottomNav.add(btnMine);
        add(bottomNav, BorderLayout.SOUTH);
    }
    // 加载当前用户的消息并展示（修复空指针，实时获取用户）
    private void loadAndShowMessages() {
        // 核心修复：每次加载都从控制器重新获取最新的当前登录用户
        this.currentUser = controller.getCurrentUser();

        // 防御性判断：如果用户为空（理论上不会发生），仅显示空消息，不崩溃
        if (currentUser == null) {
            showEmptyMsg("暂无相关消息");
            return;
        }
        // 正常加载消息
        messageList = MessageDataUtil.loadMessages(currentUser.getUsername());
        showMessages(messageList);
    }

    // 筛选指定类型的消息（同步修复，保证一致性）
    private void filterMessages(String type) {
        // 核心修复：每次筛选也重新确认用户（防止用户中途退出登录等极端情况）
        this.currentUser = controller.getCurrentUser();

        // 防御性判断
        if (currentUser == null) {
            showEmptyMsg("暂无相关消息");
            return;
        }
        // 正常筛选逻辑
        List<Message> filterList = messageList.stream()
                .filter(msg -> msg.getType().equals(type))
                .collect(Collectors.toList());
        showMessages(filterList);
    }
    // 展示消息列表（核心方法，已修复重叠问题）
    private void showMessages(List<Message> msgs) {
        // ✅ 关键修复：先清空面板里所有旧组件
        msgContentPanel.removeAll();

        if (msgs == null || msgs.isEmpty()) {
            showEmptyMsg("暂无相关消息");
            return;
        }
        msgContentPanel.setLayout(new BoxLayout(msgContentPanel, BoxLayout.Y_AXIS));
        // 遍历添加每条消息
        for (Message msg : msgs) {
            JPanel msgItem = createMessageItem(msg);
            msgContentPanel.add(msgItem);
            msgContentPanel.add(Box.createVerticalStrut(8)); // 消息之间的间距
        }
        // ✅ 刷新布局（必须在 removeAll 后调用）
        msgContentPanel.revalidate();
        msgContentPanel.repaint();
        // 可选：切换后自动滚动到顶部
        SwingUtilities.invokeLater(() -> {
            msgScrollPanel.getVerticalScrollBar().setValue(0);
        });
    }
    // 创建单条消息的面板
    private JPanel createMessageItem(Message msg) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        Dimension fixedSize = new Dimension(Integer.MAX_VALUE,80);
        itemPanel.setPreferredSize(fixedSize);
        itemPanel.setMaximumSize(fixedSize);
        itemPanel.setMinimumSize(new Dimension(10,80));
        itemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        itemPanel.setBackground(msg.isRead() ? Color.WHITE : new Color(255, 245, 245));
        // 消息图标（左侧）
        JLabel iconLabel = new JLabel(getMsgIcon(msg.getType()));
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        itemPanel.add(iconLabel, BorderLayout.WEST);
        // 消息内容+时间（中间）
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        JLabel contentLabel = new JLabel(msg.getContent());
        contentLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentLabel.setForeground(msg.isRead() ? Color.BLACK : Color.RED);
        contentLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        JLabel timeLabel = new JLabel(msg.getTime());
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        timeLabel.setForeground(Color.GRAY);
        timeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 15));
        contentPanel.add(contentLabel, BorderLayout.NORTH);
        contentPanel.add(timeLabel, BorderLayout.SOUTH);
        itemPanel.add(contentPanel, BorderLayout.CENTER);
        // 点击消息标记为已读
        itemPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (currentUser == null) {
                    refresh();
                    return;
                }
                if (!msg.isRead()) {
                    msg.setRead(true);
                    itemPanel.setBackground(Color.WHITE);
                    contentLabel.setForeground(Color.BLACK);
                    // 保存已读状态
                    MessageDataUtil.saveMessages(currentUser.getUsername(), messageList);
                }
                if("forward".equals(msg.getType())&&msg.getVideoId()!=0){
                    controller.playVideoById(msg.getVideoId());
                }
            }
        });
        return itemPanel;
    }
    // 显示空消息提示
    private void showEmptyMsg(String tip) {
        // ✅ 关键修复：先清空面板里所有旧组件
        msgContentPanel.removeAll();
        msgContentPanel.setLayout(new BoxLayout(msgContentPanel, BoxLayout.Y_AXIS));
        JLabel emptyLabel = new JLabel(tip, SwingConstants.CENTER);
        emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        emptyLabel.setForeground(Color.GRAY);
        emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        msgContentPanel.add(Box.createVerticalGlue());
        msgContentPanel.add(emptyLabel);
        msgContentPanel.add(Box.createVerticalGlue());
        // ✅ 刷新布局
        msgContentPanel.revalidate();
        msgContentPanel.repaint();
        // 可选：切换后自动滚动到顶部
        SwingUtilities.invokeLater(() -> {
            msgScrollPanel.getVerticalScrollBar().setValue(0);
        });
    }
    // 清空所有消息
    private void clearAllMessages() {
         if (currentUser == null) {
             JOptionPane.showMessageDialog(this, "请先登录！");
             return;
         }
        int confirm = JOptionPane.showConfirmDialog(this, "确定清空所有消息吗？", "确认清空", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            messageList.clear();
            MessageDataUtil.saveMessages(currentUser.getUsername(), messageList);
            showEmptyMsg("消息已清空");
        }
    }
    // 获取消息类型对应的图标
    private String getMsgIcon(String type) {
        switch (type) {
            case "like": return "❤";
            case "comment": return "💬";
            case "follow": return "➕";
            default: return "📢";
        }
    }

    public void refresh(){
        loadAndShowMessages();
    }
    // 样式：功能按钮（刷新/清空）
    private void styleBtn(JButton btn) {
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0, 120, 200));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(80, 35));
    }
    // 样式：消息分类标签按钮
    private void styleTabBtn(JButton btn) {
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btn.setForeground(Color.BLACK);
        btn.setBackground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 40));
        // 鼠标悬浮效果
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(245, 245, 245));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
    }
    // 样式：底部导航按钮
    private void styleNavBtn(JButton btn) {
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        btn.setForeground(Color.BLACK);
        btn.setBackground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
    }
    public static void sendMessage(String username, String type, String content,int videoId) {
        MessageDataUtil.addMessage(username, type, content,videoId);
    }
    // 对外提供：新增消息的方法（供其他模块调用，如点赞/评论/关注时触发）
    public static void sendMessage(String username, String type, String content) {
        MessageDataUtil.addMessage(username, type, content,0);
    }
}