package com.kanjistudy.ui;

import com.kanjistudy.model.KanjiEntry;
import com.kanjistudy.store.KanjiRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class AddKanjiPanel extends JPanel implements Refreshable {

    private final AppFrame appFrame;
    private final KanjiRepository repository;

    private final JTextField characterField = new JTextField(8);
    private final JTextField meaningField = new JTextField(16);
    private final JLabel imageLabel = new JLabel("첨부된 사진 없음");
    private File selectedImageFile;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"한자", "뜻", "등록일"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);

    public AddKanjiPanel(AppFrame appFrame, KanjiRepository repository) {
        this.appFrame = appFrame;
        this.repository = repository;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildListSection(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("한자 추가");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JButton back = new JButton("메인으로");
        back.addActionListener(e -> appFrame.showCard(AppFrame.CARD_MENU));
        header.add(title, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        characterField.setFont(new Font("SansSerif", Font.PLAIN, 24));
        meaningField.setFont(new Font("SansSerif", Font.PLAIN, 18));

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("한자:"), c);
        c.gridx = 1;
        form.add(characterField, c);

        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("뜻(한글):"), c);
        c.gridx = 1;
        form.add(meaningField, c);

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("사진(선택):"), c);

        JPanel imageRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton pickImageButton = new JButton("사진 선택");
        pickImageButton.addActionListener(e -> chooseImage());
        imageRow.add(pickImageButton);
        imageRow.add(imageLabel);
        c.gridx = 1;
        form.add(imageRow, c);

        c.gridx = 1;
        c.gridy = 3;
        JButton saveButton = new JButton("저장");
        saveButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        saveButton.addActionListener(e -> save());
        form.add(saveButton, c);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildListSection() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("등록된 한자 목록"), BorderLayout.NORTH);
        table.setRowHeight(26);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton deleteButton = new JButton("선택 삭제");
        deleteButton.addActionListener(e -> deleteSelected());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(deleteButton);
        panel.add(bottom, BorderLayout.SOUTH);

        panel.setPreferredSize(new java.awt.Dimension(600, 260));
        return panel;
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("한자 사진 선택");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = chooser.getSelectedFile();
            imageLabel.setText(selectedImageFile.getName());
        }
    }

    private void save() {
        String character = characterField.getText().trim();
        String meaning = meaningField.getText().trim();

        if (character.isEmpty() || meaning.isEmpty()) {
            JOptionPane.showMessageDialog(this, "한자와 뜻을 모두 입력해주세요.", "입력 필요", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (repository.findByCharacter(character).isPresent()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "이미 등록된 한자입니다. 그래도 추가할까요?", "중복 확인", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String imagePath = null;
        if (selectedImageFile != null) {
            try {
                imagePath = repository.copyImage(selectedImageFile.toPath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "사진을 저장하는 중 오류가 발생했습니다: " + ex.getMessage(),
                        "오류", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        KanjiEntry entry = new KanjiEntry(character, meaning, imagePath, repository.nowIso());
        repository.add(entry);

        characterField.setText("");
        meaningField.setText("");
        selectedImageFile = null;
        imageLabel.setText("첨부된 사진 없음");

        refresh();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "삭제할 항목을 목록에서 선택해주세요.");
            return;
        }
        List<KanjiEntry> all = repository.getAll();
        if (row >= all.size()) {
            return;
        }
        KanjiEntry entry = all.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "'" + entry.getCharacter() + "' 항목을 삭제할까요?", "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            repository.delete(entry.getId());
            refresh();
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (KanjiEntry entry : repository.getAll()) {
            tableModel.addRow(new Object[]{entry.getCharacter(), entry.getMeaning(), entry.getCreatedAt()});
        }
    }
}
