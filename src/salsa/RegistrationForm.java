package salsa;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RegistrationForm extends JFrame {

    private JTextField txtRegID, txtName, txtDept, txtPartner, txtContact, txtEmail, txtImagePath;
    private JLabel lblImage;
    private JButton btnRegister, btnSearch, btnUpdate, btnDelete, btnClear, btnExit, btnUpload;

    public RegistrationForm() {
        setTitle("SALSA Dance Festival Registration");
        setSize(780, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fields
        txtRegID = new JTextField(18);
        txtName = new JTextField(18);
        txtDept = new JTextField(18);
        txtPartner = new JTextField(18);
        txtContact = new JTextField(18);
        txtEmail = new JTextField(18);
        txtImagePath = new JTextField(18);
        txtImagePath.setEditable(false);

        lblImage = new JLabel();
        lblImage.setPreferredSize(new Dimension(160,160));
        lblImage.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        btnUpload = new JButton("Upload Image");
        btnUpload.addActionListener(e -> uploadImageAndCopy());

        // Layout rows
        gbc.gridx=0; gbc.gridy=0; add(new JLabel("Registration ID:"), gbc);
        gbc.gridx=1; add(txtRegID, gbc);

        gbc.gridx=0; gbc.gridy=1; add(new JLabel("Participant Name:"), gbc);
        gbc.gridx=1; add(txtName, gbc);

        gbc.gridx=0; gbc.gridy=2; add(new JLabel("Department:"), gbc);
        gbc.gridx=1; add(txtDept, gbc);

        gbc.gridx=0; gbc.gridy=3; add(new JLabel("Dance Partner:"), gbc);
        gbc.gridx=1; add(txtPartner, gbc);

        gbc.gridx=0; gbc.gridy=4; add(new JLabel("Contact Number:"), gbc);
        gbc.gridx=1; add(txtContact, gbc);

        gbc.gridx=0; gbc.gridy=5; add(new JLabel("Email Address:"), gbc);
        gbc.gridx=1; add(txtEmail, gbc);

        gbc.gridx=0; gbc.gridy=6; add(new JLabel("University ID Image:"), gbc);
        gbc.gridx=1; add(txtImagePath, gbc);
        gbc.gridx=2; add(btnUpload, gbc);

        gbc.gridx=3; gbc.gridy=1; gbc.gridheight=5; add(lblImage, gbc);
        gbc.gridheight = 1;

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRegister = new JButton("Register");
        btnSearch = new JButton("Search");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnExit = new JButton("Exit");
        btnPanel.add(btnRegister); btnPanel.add(btnSearch); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear); btnPanel.add(btnExit);

        gbc.gridx=0; gbc.gridy=7; gbc.gridwidth=4; add(btnPanel, gbc);
        gbc.gridwidth = 1;

        // Button actions
        btnRegister.addActionListener(e -> registerParticipant());
        btnSearch.addActionListener(e -> searchParticipant());
        btnUpdate.addActionListener(e -> updateParticipant());
        btnDelete.addActionListener(e -> deleteParticipant());
        btnClear.addActionListener(e -> { clearFields(); JOptionPane.showMessageDialog(this, "Fields cleared!"); });
        btnExit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    // Copy uploaded file into project Images/ folder and set relative path in txtImagePath.
    private void uploadImageAndCopy() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
        int opt = chooser.showOpenDialog(this);
        if (opt != JFileChooser.APPROVE_OPTION) return;
        File src = chooser.getSelectedFile();
        try {
            Path imagesDir = Paths.get(System.getProperty("user.dir"), "Images");
            if (!Files.exists(imagesDir)) Files.createDirectories(imagesDir);

            String fileName = src.getName();
            Path dest = imagesDir.resolve(fileName);
            // avoid overwrite: add timestamp if exists
            if (Files.exists(dest)) {
                int dot = fileName.lastIndexOf('.');
                String base = (dot > 0) ? fileName.substring(0, dot) : fileName;
                String ext = (dot > 0) ? fileName.substring(dot) : "";
                dest = imagesDir.resolve(base + "_" + System.currentTimeMillis() + ext);
            }
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

            // store relative path (portable)
            String rel = "Images/" + dest.getFileName().toString();
            txtImagePath.setText(rel);

            // display image from dest
            lblImage.setIcon(new ImageIcon(new ImageIcon(dest.toString()).getImage().getScaledInstance(160, 160, Image.SCALE_SMOOTH)));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Image upload failed: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtRegID.setText(""); txtName.setText(""); txtDept.setText(""); txtPartner.setText("");
        txtContact.setText(""); txtEmail.setText(""); txtImagePath.setText(""); lblImage.setIcon(null);
    }

    private void registerParticipant() {
        // basic validation
        if (txtRegID.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                || txtDept.getText().trim().isEmpty() || txtContact.getText().trim().isEmpty()
                || txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!");
            return;
        }
        if (!txtEmail.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Invalid email format!");
            return;
        }

        String sql = "INSERT INTO Participants (RegistrationID, ParticipantName, Department, DancePartner, ContactNumber, EmailAddress, ImagePath) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtRegID.getText().trim());
            pst.setString(2, txtName.getText().trim());
            pst.setString(3, txtDept.getText().trim());
            pst.setString(4, txtPartner.getText().trim());
            pst.setString(5, txtContact.getText().trim());
            pst.setString(6, txtEmail.getText().trim());
            pst.setString(7, txtImagePath.getText().trim());
            int rows = pst.executeUpdate();
            if (rows > 0) JOptionPane.showMessageDialog(this, "✅ Registration successful!");
            else JOptionPane.showMessageDialog(this, "❌ Registration failed!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void searchParticipant() {
        String sql = "SELECT * FROM Participants WHERE RegistrationID=?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtRegID.getText().trim());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                txtName.setText(rs.getString("ParticipantName"));
                txtDept.setText(rs.getString("Department"));
                txtPartner.setText(rs.getString("DancePartner"));
                txtContact.setText(rs.getString("ContactNumber"));
                txtEmail.setText(rs.getString("EmailAddress"));
                String imgRel = rs.getString("ImagePath");
                txtImagePath.setText(imgRel == null ? "" : imgRel);

                if (imgRel != null && !imgRel.isEmpty()) {
                    Path imgPath = Paths.get(System.getProperty("user.dir")).resolve(imgRel);
                    if (Files.exists(imgPath)) {
                        lblImage.setIcon(new ImageIcon(new ImageIcon(imgPath.toString()).getImage().getScaledInstance(160,160,Image.SCALE_SMOOTH)));
                    } else {
                        lblImage.setIcon(null);
                        JOptionPane.showMessageDialog(this, "Image file not found on disk: " + imgPath);
                    }
                } else {
                    lblImage.setIcon(null);
                }
                JOptionPane.showMessageDialog(this, "✅ Participant found!");
            } else {
                JOptionPane.showMessageDialog(this, "❌ No record found for ID: " + txtRegID.getText().trim());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateParticipant() {
        String sql = "UPDATE Participants SET ParticipantName=?, Department=?, DancePartner=?, ContactNumber=?, EmailAddress=?, ImagePath=? WHERE RegistrationID=?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtDept.getText().trim());
            pst.setString(3, txtPartner.getText().trim());
            pst.setString(4, txtContact.getText().trim());
            pst.setString(5, txtEmail.getText().trim());
            pst.setString(6, txtImagePath.getText().trim());
            pst.setString(7, txtRegID.getText().trim());
            int rows = pst.executeUpdate();
            if (rows > 0) JOptionPane.showMessageDialog(this, "✅ Update successful!");
            else JOptionPane.showMessageDialog(this, "❌ No record found to update!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteParticipant() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM Participants WHERE RegistrationID=?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, txtRegID.getText().trim());
            int rows = pst.executeUpdate();
            if (rows > 0) JOptionPane.showMessageDialog(this, "✅ Participant deleted successfully!");
            else JOptionPane.showMessageDialog(this, "❌ No record found to delete!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // main method that NetBeans will detect
    public static void main(String[] args) {
        // Use Swing thread
        SwingUtilities.invokeLater(RegistrationForm::new);
    }
}

