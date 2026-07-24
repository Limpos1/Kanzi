package com.kanjistudy.ui;

import com.kanjistudy.model.KanjiEntry;
import com.kanjistudy.store.KanjiRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

public class WritingPracticePanel extends JPanel implements Refreshable {

    private final AppFrame appFrame;
    private final KanjiRepository repository;

    private final JComboBox<KanjiEntry> kanjiSelector = new JComboBox<>();
    private final JCheckBox hideKanjiCheckBox = new JCheckBox("뜻만 보고 쓰기 (한자 숨기기)");
    private final JLabel promptLabel = new JLabel(" ", SwingConstants.CENTER);
    private final DrawingCanvas canvas = new DrawingCanvas();

    public WritingPracticePanel(AppFrame appFrame, KanjiRepository repository) {
        this.appFrame = appFrame;
        this.repository = repository;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);

        kanjiSelector.addActionListener(e -> onSelectionChanged());
        hideKanjiCheckBox.addActionListener(e -> onSelectionChanged());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("쓰기 연습");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JButton back = new JButton("메인으로");
        back.addActionListener(e -> appFrame.showCard(AppFrame.CARD_MENU));
        header.add(title, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(10, 10));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        selectorRow.add(new JLabel("연습할 한자: "));
        selectorRow.add(kanjiSelector);
        top.add(selectorRow);
        top.add(hideKanjiCheckBox);

        promptLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        top.add(promptLabel);

        center.add(top, BorderLayout.NORTH);

        JPanel canvasWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        canvasWrapper.add(canvas);
        center.add(canvasWrapper, BorderLayout.CENTER);

        return center;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton clearButton = new JButton("지우기 (다시 쓰기)");
        clearButton.addActionListener(e -> canvas.clear());
        controls.add(clearButton);
        return controls;
    }

    private void onSelectionChanged() {
        KanjiEntry entry = (KanjiEntry) kanjiSelector.getSelectedItem();
        canvas.clear();
        if (entry == null) {
            promptLabel.setText(" ");
            canvas.setGuideChar(null);
            return;
        }
        boolean hide = hideKanjiCheckBox.isSelected();
        canvas.setShowGuide(!hide);
        canvas.setGuideChar(entry.getCharacter());
        if (hide) {
            promptLabel.setText("뜻: " + entry.getMeaning() + "  →  한자를 기억해서 써보세요");
        } else {
            promptLabel.setText("뜻: " + entry.getMeaning() + "  (희미한 한자를 따라 써보세요)");
        }
    }

    @Override
    public void refresh() {
        List<KanjiEntry> all = repository.getAll();
        kanjiSelector.removeAllItems();
        for (KanjiEntry entry : all) {
            kanjiSelector.addItem(entry);
        }
        if (all.isEmpty()) {
            promptLabel.setText(" ");
            canvas.setGuideChar(null);
            canvas.clear();
            JOptionPane.showMessageDialog(this,
                    "등록된 한자가 없습니다. 먼저 '한자 추가'에서 한자를 등록해주세요.",
                    "안내", JOptionPane.INFORMATION_MESSAGE);
        } else {
            kanjiSelector.setSelectedIndex(0);
            onSelectionChanged();
        }
    }
}
