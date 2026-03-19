package ui;

import javax.swing.*;
import java.awt.*;

public class VideoPlayUI extends JFrame {
    public VideoPlayUI() {
        setTitle("视频播放");
        setSize(800, 1200);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.BLACK);

        JLabel center = new JLabel("▶ 视频播放中", SwingConstants.CENTER);
        center.setForeground(Color.WHITE);
        center.setFont(new Font("微软雅黑", Font.BOLD, 22));
        p.add(center, BorderLayout.CENTER);

        JLabel info = new JLabel("  标题：今天吃什么？");
        info.setForeground(Color.WHITE);
        p.add(info, BorderLayout.NORTH);

        add(p, BorderLayout.CENTER);
    }
}
