package com.kanjistudy.ui;

import com.kanjistudy.model.KanjiEntry;
import com.kanjistudy.store.KanjiRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizPanel extends JPanel implements Refreshable {

    private final AppFrame appFrame;
    private final KanjiRepository repository;

    private final List<KanjiEntry> queue = new ArrayList<>();
    private int currentIndex = -1;

    private final JLabel kanjiLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel meaningLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton revealButton = new JButton("뜻 확인");
    private final JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));

    public QuizPanel(AppFrame appFrame, KanjiRepository repository) {
        this.appFrame = appFrame;
        this.repository = repository;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        revealButton.addActionListener(e -> reveal());
        buildRatingButtons();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("뜻 맞추기 테스트");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JButton back = new JButton("메인으로");
        back.addActionListener(e -> appFrame.showCard(AppFrame.CARD_MENU));
        header.add(title, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        kanjiLabel.setFont(new Font("SansSerif", Font.BOLD, 140));
        kanjiLabel.setAlignmentX(CENTER_ALIGNMENT);
        center.add(Box.createVerticalStrut(20));
        center.add(kanjiLabel);

        meaningLabel.setFont(new Font("SansSerif", Font.PLAIN, 26));
        meaningLabel.setAlignmentX(CENTER_ALIGNMENT);
        center.add(meaningLabel);

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);
        center.add(Box.createVerticalStrut(10));
        center.add(statusLabel);

        return center;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));

        JPanel revealRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        revealButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        revealRow.add(revealButton);
        footer.add(revealRow);

        footer.add(ratingPanel);
        return footer;
    }

    private void buildRatingButtons() {
        ratingPanel.add(ratingButton("틀림", KanjiEntry.LEVEL_WRONG));
        ratingPanel.add(ratingButton("어려움", KanjiEntry.LEVEL_HARD));
        ratingPanel.add(ratingButton("보통", KanjiEntry.LEVEL_GOOD));
        ratingPanel.add(ratingButton("쉬움", KanjiEntry.LEVEL_EASY));
        setRatingEnabled(false);
    }

    private JButton ratingButton(String text, int level) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 15));
        button.addActionListener(e -> rate(level));
        return button;
    }

    private void setRatingEnabled(boolean enabled) {
        for (java.awt.Component c : ratingPanel.getComponents()) {
            c.setEnabled(enabled);
        }
    }

    private void reveal() {
        if (currentIndex < 0 || currentIndex >= queue.size()) {
            return;
        }
        meaningLabel.setText("뜻: " + queue.get(currentIndex).getMeaning());
        revealButton.setEnabled(false);
        setRatingEnabled(true);
    }

    private void rate(int level) {
        if (currentIndex < 0 || currentIndex >= queue.size()) {
            return;
        }
        KanjiEntry entry = queue.get(currentIndex);
        entry.setLevel(level);
        entry.setReviewCount(entry.getReviewCount() + 1);
        repository.update(entry);
        nextCard();
    }

    private void nextCard() {
        currentIndex++;
        if (currentIndex >= queue.size()) {
            Collections.shuffle(queue);
            currentIndex = 0;
            statusLabel.setText("한 바퀴를 모두 돌았습니다. 다시 섞어서 계속합니다.");
        } else {
            statusLabel.setText(" ");
        }
        showCurrentCard();
    }

    private void showCurrentCard() {
        if (queue.isEmpty()) {
            kanjiLabel.setText(" ");
            meaningLabel.setText(" ");
            revealButton.setEnabled(false);
            setRatingEnabled(false);
            return;
        }
        KanjiEntry entry = queue.get(currentIndex);
        kanjiLabel.setText(entry.getCharacter());
        meaningLabel.setText(" ");
        revealButton.setEnabled(true);
        setRatingEnabled(false);
    }

    @Override
    public void refresh() {
        queue.clear();
        queue.addAll(repository.getAll());
        Collections.shuffle(queue);
        currentIndex = 0;
        statusLabel.setText(" ");

        if (queue.isEmpty()) {
            kanjiLabel.setText(" ");
            meaningLabel.setText(" ");
            revealButton.setEnabled(false);
            setRatingEnabled(false);
            JOptionPane.showMessageDialog(this,
                    "등록된 한자가 없습니다. 먼저 '한자 추가'에서 한자를 등록해주세요.",
                    "안내", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showCurrentCard();
    }
}
