package _BaiTapLon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainApp {

    private static JTextArea problemTextArea, inputTextArea, outputTextArea;
    private static JTextArea userCodeTextArea, aiCodeTextArea, testcaseTextArea;
    private static JLabel resultLabel;

    public static void main(String[] args) {
        try {
            BLL.initSystem();
            System.out.println("Khởi tạo CSDL thành công");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi khởi tạo CSDL: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Hệ Thống Đề Thi AI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);

        problemTextArea = new JTextArea(4, 20); 
        problemTextArea.setLineWrap(true); 
        problemTextArea.setWrapStyleWord(true);
        
        inputTextArea = new JTextArea(3, 20); 
        inputTextArea.setLineWrap(true); 
        inputTextArea.setWrapStyleWord(true);
        
        outputTextArea = new JTextArea(3, 20); 
        outputTextArea.setLineWrap(true); 
        outputTextArea.setWrapStyleWord(true);
        
        userCodeTextArea = new JTextArea(8, 20);
        aiCodeTextArea = new JTextArea(8, 20); 
        aiCodeTextArea.setEditable(false); 
        aiCodeTextArea.setBackground(new Color(240, 248, 255));
        
        testcaseTextArea = new JTextArea(5, 20); 
        testcaseTextArea.setEditable(false);
        
        resultLabel = new JLabel("Trạng thái: Đang chờ code...", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        resultLabel.setForeground(Color.GRAY);

        JButton saveButton = new JButton("1. Lưu đề bài");
        JButton generateButton = new JButton("2. AI tạo test case");
        JButton autoCodeButton = new JButton("3. AI tạo code mẫu");
        JButton checkButton = new JButton("4. Chấm code");
        JButton viewDbButton = new JButton("5. Quản lý CSDL (Xem/Sửa/Xóa)");
        
        saveButton.addActionListener(e -> saveProblem());
        generateButton.addActionListener(e -> generateTestCaseByAI());
        autoCodeButton.addActionListener(e -> generateCodeByAI());
        checkButton.addActionListener(e -> checkUserCode());
        viewDbButton.addActionListener(e -> openDatabaseManagerWindow());

        Container pane = frame.getContentPane();
        pane.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; 
        c.insets = new Insets(5, 5, 5, 5);

        c.gridx = 0; c.gridy = 0; c.weightx = 1.0; pane.add(new JLabel("1. Mô tả đề bài:"), c);
        c.gridy = 1; c.weighty = 0.2; c.gridwidth = 4; pane.add(new JScrollPane(problemTextArea), c);
        
        c.gridy = 2; c.gridwidth = 2; pane.add(new JLabel("2. Input:"), c);
        c.gridx = 2; pane.add(new JLabel("3. Output:"), c);
        c.gridx = 0; c.gridy = 3; c.weighty = 0.1; pane.add(new JScrollPane(inputTextArea), c);
        c.gridx = 2; pane.add(new JScrollPane(outputTextArea), c);
        
        c.gridx = 0; c.gridy = 4; c.weighty = 0; pane.add(new JLabel("Code muốn check:"), c);
        c.gridx = 2; pane.add(new JLabel("Code AI sinh ra:"), c);
        c.gridx = 0; c.gridy = 5; c.weighty = 0.3; pane.add(new JScrollPane(userCodeTextArea), c);
        c.gridx = 2; pane.add(new JScrollPane(aiCodeTextArea), c);
        
        c.gridx = 0; c.gridy = 6; c.weighty = 0; c.gridwidth = 4; pane.add(new JLabel("Testcase:"), c);
        c.gridy = 7; c.weighty = 0.2; pane.add(new JScrollPane(testcaseTextArea), c);
        c.gridy = 8; c.weighty = 0; pane.add(resultLabel, c);
        
        c.gridy = 9; c.gridwidth = 1; c.weightx = 0.2;
        c.gridx = 0; pane.add(saveButton, c);
        c.gridx = 1; pane.add(generateButton, c);
        c.gridx = 2; pane.add(autoCodeButton, c);
        c.gridx = 3; pane.add(checkButton, c);
        
        c.gridy = 10; c.gridx = 0; c.gridwidth = 4;
        pane.add(viewDbButton, c);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    
    private static String getFullProblemText() {
        return "Mô tả: " + problemTextArea.getText() + " | Input: " + inputTextArea.getText() + " | Output: " + outputTextArea.getText();
    }

    private static void saveProblem() {
        if (problemTextArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng nhập mô tả đề bài", "Lỗi", JOptionPane.WARNING_MESSAGE); 
            return; 
        }
        try {
            BLL.saveProblem(problemTextArea.getText(), inputTextArea.getText(), outputTextArea.getText());
            JOptionPane.showMessageDialog(null, "Lưu vào CSDL thành công");
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Lỗi CSDL: " + e.getMessage()); }
    }

    private static void generateTestCaseByAI() {
        if (problemTextArea.getText().isEmpty()) { 
        	JOptionPane.showMessageDialog(null, "Thiếu đề bài"); 
        	return; 
        }
        
        testcaseTextArea.setText("Đang gọi API AI... \n");
        new Thread(() -> {
            try {
                String prompt = "Tạo 5 testcase (chỉ xuất ra Input và Output) cho bài toán: " + getFullProblemText();
                String result = BLL.callAI(prompt);
                SwingUtilities.invokeLater(() -> testcaseTextArea.setText("Testcase AI tạo:\n\n" + result));
            } catch (Exception ex) { 
            	SwingUtilities.invokeLater(() -> testcaseTextArea.setText("Lỗi: " + ex.getMessage())); 
            }
        }).start();
    }
    
    private static void generateCodeByAI() {
        if (problemTextArea.getText().isEmpty()) { 
        	JOptionPane.showMessageDialog(null, "Thiếu đề bài."); 
        	return; 
        }
        aiCodeTextArea.setText("Đang gọi API AI...");
        new Thread(() -> {
            try {
                String prompt = "Viết mã nguồn C++ giải bài toán sau (chỉ trả về phần code): " + getFullProblemText();
                String result = BLL.callAI(prompt);
                result = result.replace("```cpp", "").replace("```", "").trim();
                
                final String code = result;
                SwingUtilities.invokeLater(() -> aiCodeTextArea.setText(code));
            } catch (Exception ex) { 
            	SwingUtilities.invokeLater(() -> aiCodeTextArea.setText("Lỗi: " + ex.getMessage())); 
            }
        }).start();
    }

    private static void checkUserCode() {
        String cppCode = userCodeTextArea.getText();
        if (cppCode.trim().isEmpty()) { 
        	JOptionPane.showMessageDialog(null, "Chưa nhập code C++!"); 
        	return; 
        }

        String in = JOptionPane.showInputDialog(null, "Nhập INPUT để chấm:"); 
        if (in == null) 
        	return;
        
        String out = JOptionPane.showInputDialog(null, "Nhập OUTPUT ĐÚNG:"); 
        if (out == null) 
        	return;

        resultLabel.setText("Đang chấm code..."); resultLabel.setForeground(Color.BLUE);

        new Thread(() -> {
            try {
                String result = BLL.checkCppCode(cppCode, in, out);
                
                SwingUtilities.invokeLater(() -> {
                    if (result.equals("CE")) {
                        resultLabel.setText("KẾT QUẢ: CE"); 
                        resultLabel.setForeground(Color.RED);
                    } else if (result.equals("TLE")) {
                        resultLabel.setText("KẾT QUẢ: TLE"); 
                        resultLabel.setForeground(Color.ORANGE);
                    } else if (result.startsWith("AC|")) {
                        resultLabel.setText("<html>" + result.substring(3) + "<br><b style='color:green;'>KẾT QUẢ: AC</b></html>");
                    } else if (result.startsWith("WA|")) {
                        resultLabel.setText("<html>" + result.substring(3) + "<br><b style='color:red;'>KẾT QUẢ: WA</b></html>");
                    }
                });
            } catch (Exception ex) { 
            	SwingUtilities.invokeLater(() -> resultLabel.setText("Lỗi: " + ex.getMessage())); 
            }
        }).start();
    }
    
    private static void openDatabaseManagerWindow() {
        JDialog dbDialog = new JDialog();
        dbDialog.setTitle("Kho Đề Bài (CSDL)");
        dbDialog.setSize(800, 400);
        dbDialog.setLocationRelativeTo(null);
        dbDialog.setModal(true);

        String[] columns = {"ID", "Mô tả", "Input Format", "Output Format"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { 
            	return false; 
            }
        };
        JTable table = new JTable(tableModel);

        loadDataToTable(tableModel);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { 
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow != -1) {
                        int id = (int) tableModel.getValueAt(selectedRow, 0);
                        String desc = (String) tableModel.getValueAt(selectedRow, 1);
                        String in = (String) tableModel.getValueAt(selectedRow, 2);
                        String out = (String) tableModel.getValueAt(selectedRow, 3);                        
                        Problem selectedProblem = new Problem(id, desc, in, out);
                        openDetailWindow(selectedProblem, tableModel, dbDialog);
                    }
                }
            }
        });

        dbDialog.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JLabel hintLabel = new JLabel("Nhấn đúp chuột vào một hàng để Xem chi tiết, Chỉnh sửa hoặc Xóa.");
        hintLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dbDialog.add(hintLabel, BorderLayout.SOUTH);

        dbDialog.setVisible(true);
    }
    
    private static void loadDataToTable(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        try {
            java.util.List<Problem> list = BLL.getAllProblems();
            
            for (Problem p : list) {
                Object[] row = { p.getId(), p.getDescription(), p.getInputFormat(), p.getOutputFormat() };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Không thể tải dữ liệu: " + e.getMessage());
        }
    }

    private static void openDetailWindow(Problem p, DefaultTableModel tableModel, JDialog parentDialog) {
        JDialog detailDialog = new JDialog();
        detailDialog.setTitle("Chi tiết đề bài #" + p.getId());
        detailDialog.setSize(500, 500);
        detailDialog.setLocationRelativeTo(null);
        detailDialog.setLayout(new BorderLayout(10, 10));
        
        detailDialog.setModal(true);

        JPanel formPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        JTextArea descEdit = new JTextArea(p.getDescription());
        JTextArea inEdit = new JTextArea(p.getInputFormat());
        JTextArea outEdit = new JTextArea(p.getOutputFormat());
        
        descEdit.setLineWrap(true);
        descEdit.setWrapStyleWord(true);
        inEdit.setLineWrap(true);
        inEdit.setWrapStyleWord(true);
        outEdit.setLineWrap(true);
        outEdit.setWrapStyleWord(true);
        
        formPanel.add(new JScrollPane(descEdit));
        formPanel.add(new JScrollPane(inEdit));
        formPanel.add(new JScrollPane(outEdit));

        JButton updateBtn = new JButton("Sửa đề bài");
        JButton deleteBtn = new JButton("Xóa đề bài");
        deleteBtn.setForeground(Color.RED);

        updateBtn.addActionListener(e -> {
            try {
                BLL.updateProblem(p.getId(), descEdit.getText(), inEdit.getText(), outEdit.getText());
                JOptionPane.showMessageDialog(null, "Đã sửa thành công");
                loadDataToTable(tableModel); 
                detailDialog.dispose();
            } catch (Exception ex) { 
            	JOptionPane.showMessageDialog(null, "Lỗi sửa: " + ex.getMessage()); 
            }
        });

        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn xóa đề này không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    BLL.deleteProblem(p.getId());
                    JOptionPane.showMessageDialog(null, "Đã xóa thành công");
                    loadDataToTable(tableModel);
                    detailDialog.dispose();
                } catch (Exception ex) { 
                	JOptionPane.showMessageDialog(null, "Lỗi xóa: " + ex.getMessage()); 
                }
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        detailDialog.add(new JLabel(" Chỉnh sửa đề bài:", SwingConstants.CENTER), BorderLayout.NORTH);
        detailDialog.add(formPanel, BorderLayout.CENTER);
        detailDialog.add(btnPanel, BorderLayout.SOUTH);
        
        parentDialog.setVisible(false);
        
        detailDialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                parentDialog.setVisible(true);
            }
        });

        detailDialog.setVisible(true);
    }
}