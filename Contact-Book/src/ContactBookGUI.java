import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class ContactBookGUI {
    private JFrame frame;
    private JTextArea displayArea;
    private JLabel statusLabel;
    private JLabel countLabel;
    private JTextField searchField;
    private DefaultListModel<String> contactListModel;
    private JList<String> contactList;
    private ContactManager contactManager;

    public ContactBookGUI() {
        contactManager = new ContactManager();

        setSystemLookAndFeel();

        frame = new JFrame("Contact Book Manager");
        frame.setSize(760, 560);
        frame.setMinimumSize(new Dimension(700, 520));
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(12, 12));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));

        JLabel titleLabel = new JLabel("Contact Book");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitleLabel = new JLabel("Manage personal, business, and family contacts");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(90, 90, 90));

        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(new BoxLayout(titleContainer, BoxLayout.Y_AXIS));
        titleContainer.add(titleLabel);
        titleContainer.add(Box.createVerticalStrut(4));
        titleContainer.add(subtitleLabel);

        countLabel = new JLabel("0 contacts");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        headerPanel.add(titleContainer, BorderLayout.WEST);
        headerPanel.add(countLabel, BorderLayout.EAST);
        frame.add(headerPanel, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Contacts"));

        searchField = new JTextField();
        searchField.setToolTipText("Search by name, phone, or email");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        leftPanel.add(searchField, BorderLayout.NORTH);

        contactListModel = new DefaultListModel<>();
        contactList = new JList<>(contactListModel);
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        leftPanel.add(new JScrollPane(contactList), BorderLayout.CENTER);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);
        displayArea.setMargin(new Insets(10, 10, 10, 10));
        displayArea.setText("Select a contact to view details.");
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Details"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scrollPane);
        splitPane.setResizeWeight(0.35);
        splitPane.setDividerLocation(250);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        centerPanel.add(splitPane, BorderLayout.CENTER);
        frame.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout(0, 10));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 0));

        JButton addButton = createActionButton("Add Contact");
        JButton removeButton = createActionButton("Remove Contact");
        JButton displayButton = createActionButton("Display Contacts");
        JButton updateButton = createActionButton("Update Contact");

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(updateButton);

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        footerPanel.add(buttonPanel, BorderLayout.CENTER);
        footerPanel.add(statusLabel, BorderLayout.SOUTH);

        frame.add(footerPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addContact());
        removeButton.addActionListener(e -> removeContact());
        displayButton.addActionListener(e -> displayContacts());
        updateButton.addActionListener(e -> updateContact());

        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedContactDetails();
            }
        });

        searchField.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void onChange() {
                refreshContactList(searchField.getText());
            }
        });

        frame.getRootPane().registerKeyboardAction(
                e -> searchField.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        refreshContactList("");

        frame.setVisible(true);
    }

    private void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(0, 40));
        return button;
    }

    private void addContact() {
        String[] options = {"Person", "Business", "Family"};
        int choice = JOptionPane.showOptionDialog(
                frame,
                "Select contact type:",
                "Add Contact",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == -1) return;

        String name = JOptionPane.showInputDialog(frame, "Enter name:");
        if (name == null || name.isEmpty()) return;
        String phone = JOptionPane.showInputDialog(frame, "Enter phone:");
        String email = JOptionPane.showInputDialog(frame, "Enter email:");

        switch (choice) {
            case 0 -> contactManager.addContact(new Person(name, phone, email));
            case 1 -> {
                String company = JOptionPane.showInputDialog(frame, "Enter company:");
                contactManager.addContact(new BusinessContact(name, phone, email, company));
            }
            case 2 -> {
                String relationship = JOptionPane.showInputDialog(frame, "Enter relationship:");
                contactManager.addContact(new FamilyContact(name, phone, email, relationship));
            }
        }
        JOptionPane.showMessageDialog(frame, "Contact added successfully!");
        statusLabel.setText("Added contact: " + name);
        refreshContactList(searchField.getText());
    }

    private void removeContact() {
        String selected = contactList.getSelectedValue();
        String name;

        if (selected != null) {
            name = selected;
        } else {
            name = JOptionPane.showInputDialog(frame, "Enter the name of the contact to remove:");
            if (name == null || name.isEmpty()) return;
        }

        if (contactManager.removeContact(name)) {
            JOptionPane.showMessageDialog(frame, "Contact removed successfully!");
            statusLabel.setText("Removed contact: " + name);
            refreshContactList(searchField.getText());
            displayArea.setText("Select a contact to view details.");
        } else {
            JOptionPane.showMessageDialog(frame, "Contact not found!");
            statusLabel.setText("Contact not found: " + name);
        }
    }

    private void displayContacts() {
        displayArea.setText(contactManager.displayContacts());
        statusLabel.setText("Displayed contacts");
    }

    private void updateContact() {
        String selected = contactList.getSelectedValue();
        String name;

        if (selected != null) {
            name = selected;
        } else {
            name = JOptionPane.showInputDialog(frame, "Enter the name of the contact to update:");
            if (name == null || name.isEmpty()) return;
        }

        Contact contact = contactManager.findContact(name);
        if (contact != null) {
            String newName = JOptionPane.showInputDialog(frame, "Enter new name:", contact.getName());
            if (newName == null || newName.trim().isEmpty()) return;
            String newPhone = JOptionPane.showInputDialog(frame, "Enter new phone:", contact.getPhone());
            String newEmail = JOptionPane.showInputDialog(frame, "Enter new email:", contact.getEmail());
            contact.updateContact(newName, newPhone, newEmail);
            JOptionPane.showMessageDialog(frame, "Contact updated successfully!");
            statusLabel.setText("Updated contact: " + newName);
            refreshContactList(searchField.getText());
            contactList.setSelectedValue(newName, true);
        } else {
            JOptionPane.showMessageDialog(frame, "Contact not found!");
            statusLabel.setText("Contact not found: " + name);
        }
    }

    private void refreshContactList(String filter) {
        String query = filter == null ? "" : filter.trim().toLowerCase();
        contactListModel.clear();

        for (Contact contact : contactManager.getContacts()) {
            String searchable = (contact.getName() + " " + contact.getPhone() + " " + contact.getEmail()).toLowerCase();
            if (query.isEmpty() || searchable.contains(query)) {
                contactListModel.addElement(contact.getName());
            }
        }

        countLabel.setText(contactManager.getContacts().size() + " contacts");

        if (!contactListModel.isEmpty() && contactList.getSelectedIndex() == -1) {
            contactList.setSelectedIndex(0);
        }

        if (contactListModel.isEmpty()) {
            displayArea.setText("No contacts match your search.");
        }
    }

    private void showSelectedContactDetails() {
        String selectedName = contactList.getSelectedValue();
        if (selectedName == null) {
            return;
        }

        Contact contact = contactManager.findContact(selectedName);
        if (contact == null) {
            displayArea.setText("Contact not found.");
            return;
        }

        displayArea.setText(contact.getContactInfo());
        statusLabel.setText("Viewing: " + selectedName);
    }

    public static void main(String[] args) {
        new ContactBookGUI();
    }

    static class ContactManager {
        private final List<Contact> contacts;

        public ContactManager() {
            contacts = new ArrayList<>();
        }

        public void addContact(Contact contact) {
            contacts.add(contact);
        }

        public boolean removeContact(String name) {
            return contacts.removeIf(contact -> contact.getName().equalsIgnoreCase(name));
        }

        public String displayContacts() {
            if (contacts.isEmpty()) {
                return "No contacts available.";
            }
            StringBuilder builder = new StringBuilder();
            for (Contact contact : contacts) {
                builder.append(contact.getContactInfo()).append("\n");
            }
            return builder.toString();
        }

        public Contact findContact(String name) {
            for (Contact contact : contacts) {
                if (contact.getName().equalsIgnoreCase(name)) {
                    return contact;
                }
            }
            return null;
        }

        public List<Contact> getContacts() {
            return new ArrayList<>(contacts);
        }
    }

    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void onChange();

        @Override
        default void insertUpdate(javax.swing.event.DocumentEvent e) {
            onChange();
        }

        @Override
        default void removeUpdate(javax.swing.event.DocumentEvent e) {
            onChange();
        }

        @Override
        default void changedUpdate(javax.swing.event.DocumentEvent e) {
            onChange();
        }
    }

    interface ContactActions {
        void updateContact(String name, String phone, String email);

        String getContactInfo();
    }

    abstract static class Contact implements ContactActions {
        private String name;
        private String phone;
        private String email;

        public Contact(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public String getPhone() {
            return phone;
        }

        public String getEmail() {
            return email;
        }

        @Override
        public void updateContact(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        @Override
        public String getContactInfo() {
            return "Name: " + name + ", Phone: " + phone + ", Email: " + email;
        }
    }

    static class BusinessContact extends Contact {
        private final String company;

        public BusinessContact(String name, String phone, String email, String company) {
            super(name, phone, email);
            this.company = company;
        }

        @Override
        public String getContactInfo() {
            return super.getContactInfo() + ", Company: " + company;
        }
    }

    static class FamilyContact extends Contact {
        private final String relationship;

        public FamilyContact(String name, String phone, String email, String relationship) {
            super(name, phone, email);
            this.relationship = relationship;
        }

        @Override
        public String getContactInfo() {
            return super.getContactInfo() + ", Relationship: " + relationship;
        }
    }

    static class Person extends Contact {
        public Person(String name, String phone, String email) {
            super(name, phone, email);
        }
    }
}
