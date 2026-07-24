package com.kanjistudy.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;

public class MainMenuPanel extends JPanel {

    public MainMenuPanel(AppFrame appFrame) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JLabel title = new JLabel("일본 한자 학습", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setAlignmentX(CENTER_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(50));
        add(menuButton("한자 추가", () -> appFrame.showCard(AppFrame.CARD_ADD)));
        add(Box.createVerticalStrut(20));
        add(menuButton("쓰기 연습", () -> appFrame.showCard(AppFrame.CARD_WRITE)));
        add(Box.createVerticalStrut(20));
        add(menuButton("뜻 맞추기 테스트", () -> appFrame.showCard(AppFrame.CARD_QUIZ)));
        add(Box.createVerticalStrut(20));
        add(menuButton("종료", () -> System.exit(0)));
    }

    private JButton menuButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 20));
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(300, 55));
        button.addActionListener(e -> action.run());
        return button;
    }
}
