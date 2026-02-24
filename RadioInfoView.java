package RadioInfo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.util.List;

/**
 * RadioInfoView class responsible for the GUI.
 *
 * @version 2.0
 *  - Made sure the error message is displayed in the EDT.
 * @author Theo Hunesjö
 */
public class RadioInfoView{

    private JFrame frame;
    private JMenuBar menuBar;
    private JMenu channelTypeMenu;
    private JTable programTable;
    private JButton updateButton;
    private RadioInfoController controller;

    /**
     * Constructor for RadioInfoView. Initializes the GUI components.
     */
    public RadioInfoView() {
        initializeGUI();
    }

    /**
     * Initializes the GUI components.
     */
    private void initializeGUI() {
        frame = new JFrame("RadioInfo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        menuBar = new JMenuBar();
        channelTypeMenu = new JMenu("Kanaler");

        menuBar.add(channelTypeMenu);

        updateButton = new JButton("Uppdatera");
        // Action listener in controller class.

        programTable = new JTable();
        programTable.setDefaultEditor(Object.class, null);
        JScrollPane tableScrollPane = new JScrollPane(programTable);

        frame.setLayout(new BorderLayout());
        frame.setJMenuBar(menuBar);
        frame.add(updateButton, BorderLayout.NORTH);
        frame.add(tableScrollPane, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    /**
     * Adds a channel type to the menu.
     *
     * @param channelType          The channel type to add.
     * @param channelItemListener The ActionListener for the channel items.
     */
    public void addChannelTypeToMenu(String channelType, ActionListener channelItemListener) {
        JMenu channelTypeSubMenu = new JMenu(channelType);
        List<ChannelInfo> channels = controller.getChannelsByType(channelType);
        addChannelsToMenu(channels, channelTypeSubMenu, channelItemListener);  // Use channelTypeItem as the parent
        channelTypeMenu.add(channelTypeSubMenu);
    }

    /**
     * Adds channels to the specified menu.
     *
     * @param channels              The list of channels to add.
     * @param channelTypeSubMenu   The submenu to add channels to.
     * @param channelItemListener The ActionListener for the channel items.
     */
    private void addChannelsToMenu(List<ChannelInfo> channels, JMenu channelTypeSubMenu, ActionListener channelItemListener) {
        for (ChannelInfo channel : channels) {
            JMenuItem channelItem = new JMenuItem(channel.getName());
            channelItem.addActionListener(channelItemListener);
            channelTypeSubMenu.add(channelItem);
        }
    }

    /**
     * Sets the program data in the program table.
     *
     * @param data        The data to set.
     * @param columnNames The column names.
     */
    public void setProgramData(Object[][] data, Object[] columnNames) {
        programTable.setModel(new DefaultTableModel(data, columnNames));
    }

    /**
     * Sets the program table listener.
     *
     * @param programTableListener The MouseAdapter for the program table.
     */
    public void setProgramTableListener(MouseAdapter programTableListener) {
        programTable.addMouseListener(programTableListener);
    }

    /**
     * Sets the controller for the view.
     *
     * @param controller The RadioInfoController to set.
     */
    public void setController(RadioInfoController controller) {
        this.controller = controller;
        updateButton.addActionListener(controller.getUpdateButtonListener());
    }

    /**
     * Gets the frame of the view.
     *
     * @return The JFrame.
     */
    public JFrame getFrame() {
        return frame;
    }

    /**
     * Gets the update button.
     *
     * @return The JButton.
     */
    public JButton getUpdateButton() {
        return updateButton;
    }

    /**
     * Gets the program table.
     *
     * @return The JTable.
     */
    public JTable getProgramTable() {
        return programTable;
    }

    /**
     * Displays an error message in a JOptionPane.
     *
     * @param errorMessage The error message to display.
     */
    public void displayErrorMessage(String errorMessage) {

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, errorMessage);
        });
    }

    /**
     * Shows program details in a new frame.
     *
     * @param program The ProgramInfo object.
     */
    public void showProgramDetails(ProgramInfo program) {
        JFrame programDetailsFrame = new JFrame("Programbeskrivning");
        programDetailsFrame.setSize(700, 400);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Create a JLabel to display the image
        ImageIcon programImage = program.getImage();
        JLabel imageLabel = new JLabel();

        // Set the size explicitly to ensure visibility
        Image scaledImage = programImage.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        ImageIcon scaledImageIcon = new ImageIcon(scaledImage);
        imageLabel.setIcon(scaledImageIcon);

        mainPanel.add(imageLabel, BorderLayout.WEST);

        // Create a JTextArea to display program details
        JTextArea programDetailsTextArea = new JTextArea();
        programDetailsTextArea.append(program.getTitle() + "\n");
        programDetailsTextArea.append(program.getDescription() + "\n");
        programDetailsTextArea.setEditable(false);

        JScrollPane detailsScrollPane = new JScrollPane(programDetailsTextArea);
        mainPanel.add(detailsScrollPane, BorderLayout.CENTER);

        programDetailsFrame.add(mainPanel);
        programDetailsFrame.setVisible(true);
    }
}
