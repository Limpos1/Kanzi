package com.kanjistudy.ui;

import com.kanjistudy.store.KanjiRepository;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

public class AppFrame extends JFrame {

    public static final String CARD_MENU = "menu";
    public static final String CARD_ADD = "add";
    public static final String CARD_WRITE = "write";
    public static final String CARD_QUIZ = "quiz";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final KanjiRepository repository = new KanjiRepository();

    private final AddKanjiPanel addKanjiPanel;
    private final WritingPracticePanel writingPracticePanel;
    private final QuizPanel quizPanel;

    public AppFrame() {
        super("일본 한자 학습");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MainMenuPanel menuPanel = new MainMenuPanel(this);
        addKanjiPanel = new AddKanjiPanel(this, repository);
        writingPracticePanel = new WritingPracticePanel(this, repository);
        quizPanel = new QuizPanel(this, repository);

        cards.add(menuPanel, CARD_MENU);
        cards.add(addKanjiPanel, CARD_ADD);
        cards.add(writingPracticePanel, CARD_WRITE);
        cards.add(quizPanel, CARD_QUIZ);

        add(cards);

        // size to fit the tallest card (the writing-practice canvas) instead of a
        // fixed guess, so nothing gets visually clipped by neighboring components
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    public void showCard(String name) {
        switch (name) {
            case CARD_ADD:
                addKanjiPanel.refresh();
                break;
            case CARD_WRITE:
                writingPracticePanel.refresh();
                break;
            case CARD_QUIZ:
                quizPanel.refresh();
                break;
            default:
                break;
        }
        cardLayout.show(cards, name);
    }
}
