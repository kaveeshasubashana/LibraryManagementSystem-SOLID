import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalDate;

public class LibraryGUI extends JFrame {
    private final LoanService service;
    private JTextArea logArea;

    private JTextField txtIsbn, txtTitle, txtAuthor;
    private JCheckBox chkReference;

    private JTextField txtMemberId, txtName, txtEmail;
    private JComboBox<String> cmbMemberType;

    private JTextField txtFilterMember, txtFilterBook, txtLoanDays;
    private JComboBox<String> cmbSelectMember, cmbSelectAvailableBook;

    private JComboBox<LoanItem> cmbActiveLoans;
    private JTextField txtReturnDate;

    private DefaultTableModel activeLoansModel, returnedLoansModel, booksTableModel, membersTableModel;
    private JLabel lblSelectedBook, lblSelectedMember;

    public LibraryGUI(LoanService service) {
        this.service = service;

        setTitle("Library Management System (Phase 2 - SOLID Refactored)");
        setSize(1150, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 5));
        leftPanel.setPreferredSize(new Dimension(400, 680));

        leftPanel.add(createBookPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        leftPanel.add(createMemberPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        leftPanel.add(createBorrowPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        leftPanel.add(createReturnPanel());

        JScrollPane leftScroll = new JScrollPane(leftPanel);
        leftScroll.setBorder(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBorder(new EmptyBorder(10, 5, 10, 10));

        tabbedPane.addTab("1. Currently Borrowed (Active)", createActiveLoansTab());
        tabbedPane.addTab("2. Returned Books History", createReturnedLoansTab());
        tabbedPane.addTab("3. Books & Members List", createInventoryTab());
        tabbedPane.addTab("4. System Logs & Emails", createLogTab());

        add(leftScroll, BorderLayout.WEST);
        add(tabbedPane, BorderLayout.CENTER);

        redirectSystemOut();
        refreshAllViews();
    }

    private JPanel createBookPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Add New Book"));

        txtIsbn = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        chkReference = new JCheckBox("Reference Book");
        JButton btnAddBook = new JButton("Add Book");

        panel.add(new JLabel("Book ISBN:")); panel.add(txtIsbn);
        panel.add(new JLabel("Title:")); panel.add(txtTitle);
        panel.add(new JLabel("Author:")); panel.add(txtAuthor);
        panel.add(new JLabel("Type:")); panel.add(chkReference);
        panel.add(new JLabel("")); panel.add(btnAddBook);

        btnAddBook.addActionListener(e -> {
            String isbn = txtIsbn.getText().trim();
            String title = txtTitle.getText().trim();
            String author = txtAuthor.getText().trim();
            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all book fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                LibraryItem item = chkReference.isSelected()
                    ? new ReferenceBook(isbn, title, author)
                    : new BorrowableBook(isbn, title, author);
                service.addBook(item);
                txtIsbn.setText(""); txtTitle.setText(""); txtAuthor.setText(""); chkReference.setSelected(false);
                refreshAllViews();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel createMemberPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Register New Member"));

        txtMemberId = new JTextField();
        txtName = new JTextField();
        txtEmail = new JTextField();
        cmbMemberType = new JComboBox<>(new String[]{"STUDENT", "FACULTY", "GUEST"});
        JButton btnAddMember = new JButton("Register Member");

        panel.add(new JLabel("Member ID:")); panel.add(txtMemberId);
        panel.add(new JLabel("Name:")); panel.add(txtName);
        panel.add(new JLabel("Email:")); panel.add(txtEmail);
        panel.add(new JLabel("Member Type:")); panel.add(cmbMemberType);
        panel.add(new JLabel("")); panel.add(btnAddMember);

        btnAddMember.addActionListener(e -> {
            String id = txtMemberId.getText().trim();
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String type = (String) cmbMemberType.getSelectedItem();
            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all member fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                service.registerMember(new Member(id, name, email, type));
                txtMemberId.setText(""); txtName.setText(""); txtEmail.setText("");
                refreshAllViews();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Borrow Book (With Filters & Period)"));

        txtFilterMember = new JTextField();
        cmbSelectMember = new JComboBox<>();
        txtFilterBook = new JTextField();
        cmbSelectAvailableBook = new JComboBox<>();
        txtLoanDays = new JTextField("14");
        JButton btnBorrow = new JButton("Issue / Borrow Book");

        panel.add(new JLabel("Filter Member:")); panel.add(txtFilterMember);
        panel.add(new JLabel("Select Member:")); panel.add(cmbSelectMember);
        panel.add(new JLabel("Filter Available Book:")); panel.add(txtFilterBook);
        panel.add(new JLabel("Select Book:")); panel.add(cmbSelectAvailableBook);
        panel.add(new JLabel("Loan Period (Days):")); panel.add(txtLoanDays);
        panel.add(new JLabel("")); panel.add(btnBorrow);

        txtFilterMember.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateMemberDropdown));
        txtFilterBook.getDocument().addDocumentListener(new SimpleDocumentListener(this::updateAvailableBooksDropdown));

        cmbSelectMember.addActionListener(e -> {
            String selectedMember = (String) cmbSelectMember.getSelectedItem();
            if (selectedMember != null && txtLoanDays != null) {
                Member m = service.findMember(selectedMember.split(" - ")[0].trim());
                if (m != null) txtLoanDays.setText(String.valueOf(service.getDefaultLoanDays(m.getMemberType())));
            }
        });

        btnBorrow.addActionListener(e -> {
            String selectedMember = (String) cmbSelectMember.getSelectedItem();
            String selectedBook = (String) cmbSelectAvailableBook.getSelectedItem();
            if (selectedMember == null || selectedBook == null) {
                JOptionPane.showMessageDialog(this, "Please select both a member and an available book.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int loanDays = Integer.parseInt(txtLoanDays.getText().trim());
                service.borrowBook(selectedMember.split(" - ")[0].trim(), selectedBook.split(" - ")[0].trim(), loanDays);
                refreshAllViews();
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Borrow Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel createReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Return Borrowed Book"));

        cmbActiveLoans = new JComboBox<>();
        txtReturnDate = new JTextField(LocalDate.now().toString());
        JButton btnReturn = new JButton("Return Selected Book");

        panel.add(new JLabel("Active Borrowed Book:")); panel.add(cmbActiveLoans);
        panel.add(new JLabel("Return Date (YYYY-MM-DD):")); panel.add(txtReturnDate);
        panel.add(new JLabel("")); panel.add(btnReturn);

        btnReturn.addActionListener(e -> {
            LoanItem selectedItem = (LoanItem) cmbActiveLoans.getSelectedItem();
            if (selectedItem == null) {
                JOptionPane.showMessageDialog(this, "No active borrowed books to return.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            try {
                LocalDate returnDate = LocalDate.parse(txtReturnDate.getText().trim());
                Loan loan = selectedItem.loan;
                if (returnDate.isBefore(loan.getIssueDate())) {
                    JOptionPane.showMessageDialog(this, "Return date cannot be before borrowed date (" + loan.getIssueDate() + ").", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                service.returnBook(loan.getMember().getMemberId(), loan.getBook().getIsbn(), returnDate);
                txtReturnDate.setText(LocalDate.now().toString());
                refreshAllViews();
                JOptionPane.showMessageDialog(this, "Book returned! Check '2. Returned Books History' tab.", "Returned", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date! Use YYYY-MM-DD format.", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel createActiveLoansTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        activeLoansModel = new DefaultTableModel(
            new String[]{"Loan ID", "Book ISBN", "Book Title", "Borrowed By (ID & Name)", "Borrowed Date", "Due Date"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(activeLoansModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReturnedLoansTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        returnedLoansModel = new DefaultTableModel(
            new String[]{"Loan ID", "Book ISBN", "Book Title", "Returned By (ID & Name)", "Borrowed Date", "Returned Date", "Fine (Rs.)"}, 0
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(returnedLoansModel);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 8));

        // BOOKS
        JPanel booksSection = new JPanel(new BorderLayout(5, 4));
        booksSection.setBorder(BorderFactory.createTitledBorder("All Library Books (Select or Double-Click to Edit)"));
        booksTableModel = new DefaultTableModel(new String[]{"ISBN", "Title", "Author", "Category", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable booksTable = new JTable(booksTableModel);
        booksTable.setRowHeight(22);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel bookTopBar = new JPanel(new BorderLayout());
        lblSelectedBook = new JLabel(" Selected Book: None");
        JPanel bookBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        JButton btnEditBook = new JButton("Edit Selected Book");
        JButton btnDeleteBook = new JButton("Delete Selected Book");
        bookBtns.add(btnEditBook); bookBtns.add(btnDeleteBook);
        bookTopBar.add(lblSelectedBook, BorderLayout.WEST);
        bookTopBar.add(bookBtns, BorderLayout.EAST);

        booksTable.getSelectionModel().addListSelectionListener(e -> {
            int row = booksTable.getSelectedRow();
            lblSelectedBook.setText(row != -1
                ? " Selected Book: " + booksTableModel.getValueAt(row, 0) + " - " + booksTableModel.getValueAt(row, 1)
                : " Selected Book: None");
        });

        Runnable editBook = () -> {
            int row = booksTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book row first."); return; }
            String isbn = String.valueOf(booksTableModel.getValueAt(row, 0));
            JTextField editTitle = new JTextField(String.valueOf(booksTableModel.getValueAt(row, 1)));
            JTextField editAuthor = new JTextField(String.valueOf(booksTableModel.getValueAt(row, 2)));
            JCheckBox editRef = new JCheckBox("Reference Book", "Reference".equals(booksTableModel.getValueAt(row, 3)));
            JPanel dp = new JPanel(new GridLayout(4, 2, 5, 5));
            dp.add(new JLabel("ISBN:")); dp.add(new JLabel(isbn));
            dp.add(new JLabel("Title:")); dp.add(editTitle);
            dp.add(new JLabel("Author:")); dp.add(editAuthor);
            dp.add(new JLabel("Category:")); dp.add(editRef);
            if (JOptionPane.showConfirmDialog(this, dp, "Edit Book - " + isbn, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    service.updateBook(isbn, editTitle.getText().trim(), editAuthor.getText().trim(), editRef.isSelected());
                    refreshAllViews();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
            }
        };
        btnEditBook.addActionListener(e -> editBook.run());
        booksTable.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editBook.run(); } });
        btnDeleteBook.addActionListener(e -> {
            int row = booksTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book row first."); return; }
            String isbn = String.valueOf(booksTableModel.getValueAt(row, 0));
            if (JOptionPane.showConfirmDialog(this, "Delete book " + isbn + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { service.deleteBook(isbn); refreshAllViews(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
            }
        });

        booksSection.add(bookTopBar, BorderLayout.NORTH);
        booksSection.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        // MEMBERS
        JPanel membersSection = new JPanel(new BorderLayout(5, 4));
        membersSection.setBorder(BorderFactory.createTitledBorder("Registered Members (Select or Double-Click to Edit)"));
        membersTableModel = new DefaultTableModel(new String[]{"Member ID", "Name", "Email", "Member Type"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable membersTable = new JTable(membersTableModel);
        membersTable.setRowHeight(22);
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel memberTopBar = new JPanel(new BorderLayout());
        lblSelectedMember = new JLabel(" Selected Member: None");
        JPanel memberBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        JButton btnEditMember = new JButton("Edit Selected Member");
        JButton btnDeleteMember = new JButton("Delete Selected Member");
        memberBtns.add(btnEditMember); memberBtns.add(btnDeleteMember);
        memberTopBar.add(lblSelectedMember, BorderLayout.WEST);
        memberTopBar.add(memberBtns, BorderLayout.EAST);

        membersTable.getSelectionModel().addListSelectionListener(e -> {
            int row = membersTable.getSelectedRow();
            lblSelectedMember.setText(row != -1
                ? " Selected Member: " + membersTableModel.getValueAt(row, 0) + " - " + membersTableModel.getValueAt(row, 1)
                : " Selected Member: None");
        });

        Runnable editMember = () -> {
            int row = membersTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a member row first."); return; }
            String id = String.valueOf(membersTableModel.getValueAt(row, 0));
            JTextField editName = new JTextField(String.valueOf(membersTableModel.getValueAt(row, 1)));
            JTextField editEmail = new JTextField(String.valueOf(membersTableModel.getValueAt(row, 2)));
            JComboBox<String> editType = new JComboBox<>(new String[]{"STUDENT", "FACULTY", "GUEST"});
            editType.setSelectedItem(String.valueOf(membersTableModel.getValueAt(row, 3)));
            JPanel dp = new JPanel(new GridLayout(4, 2, 5, 5));
            dp.add(new JLabel("Member ID:")); dp.add(new JLabel(id));
            dp.add(new JLabel("Name:")); dp.add(editName);
            dp.add(new JLabel("Email:")); dp.add(editEmail);
            dp.add(new JLabel("Type:")); dp.add(editType);
            if (JOptionPane.showConfirmDialog(this, dp, "Edit Member - " + id, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    service.updateMember(id, editName.getText().trim(), editEmail.getText().trim(), (String) editType.getSelectedItem());
                    refreshAllViews();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
            }
        };
        btnEditMember.addActionListener(e -> editMember.run());
        membersTable.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editMember.run(); } });
        btnDeleteMember.addActionListener(e -> {
            int row = membersTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a member row first."); return; }
            String id = String.valueOf(membersTableModel.getValueAt(row, 0));
            if (JOptionPane.showConfirmDialog(this, "Delete member " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { service.deleteMember(id); refreshAllViews(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
            }
        });

        membersSection.add(memberTopBar, BorderLayout.NORTH);
        membersSection.add(new JScrollPane(membersTable), BorderLayout.CENTER);

        panel.add(booksSection);
        panel.add(membersSection);
        return panel;
    }

    private JPanel createLogTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnReport = new JButton("Print Full Report to Log");
        JButton btnClear = new JButton("Clear Log");
        btnReport.addActionListener(e -> service.generateSystemReport());
        btnClear.addActionListener(e -> logArea.setText(""));
        topBar.add(btnReport); topBar.add(btnClear);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        return panel;
    }

    public void refreshAllViews() {
        updateMemberDropdown();
        updateAvailableBooksDropdown();
        updateActiveLoansDropdown();
        updateTables();
        if (lblSelectedBook != null) lblSelectedBook.setText(" Selected Book: None");
        if (lblSelectedMember != null) lblSelectedMember.setText(" Selected Member: None");
    }

    private void updateMemberDropdown() {
        String filter = txtFilterMember.getText().trim().toLowerCase();
        cmbSelectMember.removeAllItems();
        for (Member m : service.getMembers()) {
            String display = m.getMemberId() + " - " + m.getName() + " (" + m.getMemberType() + ")";
            if (filter.isEmpty() || display.toLowerCase().contains(filter)) cmbSelectMember.addItem(display);
        }
    }

    private void updateAvailableBooksDropdown() {
        String filter = txtFilterBook.getText().trim().toLowerCase();
        cmbSelectAvailableBook.removeAllItems();
        for (LibraryItem item : service.getAvailableBooks()) {
            String display = item.getIsbn() + " - " + item.getTitle();
            if (filter.isEmpty() || display.toLowerCase().contains(filter)) cmbSelectAvailableBook.addItem(display);
        }
    }

    private void updateActiveLoansDropdown() {
        cmbActiveLoans.removeAllItems();
        for (Loan l : service.getActiveLoans()) cmbActiveLoans.addItem(new LoanItem(l));
    }

    private void updateTables() {
        activeLoansModel.setRowCount(0);
        for (Loan l : service.getActiveLoans()) {
            activeLoansModel.addRow(new Object[]{
                l.getLoanId(), l.getBook().getIsbn(), l.getBook().getTitle(),
                l.getMember().getMemberId() + " - " + l.getMember().getName(), l.getIssueDate(), l.getDueDate()
            });
        }

        returnedLoansModel.setRowCount(0);
        for (Loan l : service.getReturnedLoans()) {
            returnedLoansModel.addRow(new Object[]{
                l.getLoanId(), l.getBook().getIsbn(), l.getBook().getTitle(),
                l.getMember().getMemberId() + " - " + l.getMember().getName(),
                l.getIssueDate(), l.getReturnDate(), String.format("%.2f", l.getFineAmount())
            });
        }

        booksTableModel.setRowCount(0);
        for (LibraryItem item : service.getBooks()) {
            String status = (item instanceof Borrowable b)
                ? (b.isAvailable() ? "Available" : "Borrowed")
                : "Read Only";
            booksTableModel.addRow(new Object[]{
                item.getIsbn(), item.getTitle(), item.getAuthor(), item.getCategory(), status
            });
        }

        membersTableModel.setRowCount(0);
        for (Member m : service.getMembers()) {
            membersTableModel.addRow(new Object[]{
                m.getMemberId(), m.getName(), m.getEmail(), m.getMemberType()
            });
        }
    }

    private void redirectSystemOut() {
        PrintStream ps = new PrintStream(new OutputStream() {
            @Override public void write(int b) {
                SwingUtilities.invokeLater(() -> {
                    logArea.append(String.valueOf((char) b));
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                });
            }
            @Override public void write(byte[] b, int off, int len) {
                String text = new String(b, off, len);
                SwingUtilities.invokeLater(() -> {
                    logArea.append(text);
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                });
            }
        });
        System.setOut(ps);
    }

    private static class LoanItem {
        final Loan loan;
        LoanItem(Loan loan) { this.loan = loan; }
        @Override public String toString() {
            return loan.getLoanId() + " | " + loan.getBook().getIsbn() + " (" + loan.getBook().getTitle() + ") -> "
                 + loan.getMember().getMemberId() + " (" + loan.getMember().getName() + ")";
        }
    }

    private static class SimpleDocumentListener implements DocumentListener {
        private final Runnable cb;
        SimpleDocumentListener(Runnable cb) { this.cb = cb; }
        @Override public void insertUpdate(DocumentEvent e) { cb.run(); }
        @Override public void removeUpdate(DocumentEvent e) { cb.run(); }
        @Override public void changedUpdate(DocumentEvent e) { cb.run(); }
    }
}