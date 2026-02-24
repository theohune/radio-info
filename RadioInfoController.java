package RadioInfo;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.util.List;

/**
 * RadioInfoController class responsible for handling GUI actions and events.
 *
 * @version 3.0
 *  - Added a lock to prevent updates at the same time causing errors.
 *
 * @author Theo Hunesjö
 */
public class RadioInfoController {
    private RadioInfoModel model;
    private RadioInfoView view;
    private int channelId;
    private volatile boolean firstUpdate = true;
    private final Object updateLock;

    /**
     * Constructor for RadioInfoController.
     *
     * @param model The RadioInfoModel associated with the controller.
     * @param view  The RadioInfoView associated with the controller.
     */
    public RadioInfoController(RadioInfoModel model, RadioInfoView view) {
        this.model = model;
        this.view = view;
        this.channelId = 0;
        this.updateLock = new Object();
        model.setController(this);
        view.setController(this);
        setViewListeners();
    }

    /**
     * Sets the listeners for the view.
     */
    private void setViewListeners() {
        view.setController(this);
        view.getUpdateButton().addActionListener(getUpdateButtonListener());
        view.setProgramTableListener(getProgramTableListener());
    }

    /**
     * Creates the channel type menu in the view.
     */
    private void createViewMenu() {
        List<String> channelTypes = model.getChannelTypes();
        for (String channelType : channelTypes) {
            view.addChannelTypeToMenu(channelType, getChannelItemListener());
        }
    }

    /**
     * Callback method invoked when data is updated in the model.
     */
    public void dataUpdated() {
        // Update the view
        updateView();
    }


    /**
     * Displays an error message in the view.
     *
     * @param message The error message to be displayed.
     */
    public void displayErrorMessage(String message) {
        view.displayErrorMessage(message);
    }

    /**
     * Updates the view with data from the model.
     */
    private void updateView() {
        // Use SwingWorker to fetch and update data in the background
        new SwingWorker<List<ProgramInfo>, Void>() {
            @Override
            protected List<ProgramInfo> doInBackground() throws Exception {
                List<ProgramInfo> programList;
                synchronized (updateLock){
                    if(firstUpdate) {

                        channelId = model.getChannelByName("P1").getId();
                    }
                    programList = model.fetchProgramsById(channelId);
                }

                return programList;
            }

            @Override
            protected void done() {
                try {
                    // Update the view on the EDT when the background task is done
                    List<ProgramInfo> programList = get();
                    synchronized (updateLock) {
                        if (firstUpdate) {
                            createViewMenu();
                            firstUpdate = false;
                        }
                    }
                    updateViewWithData(programList);
                } catch (Exception ex) {
                    view.displayErrorMessage("Problem updating view with data from model.");
                }
            }
        }.execute();
    }

    /**
     * Updates the view with the given program list.
     *
     * @param programList The program list to be displayed in the view.
     */
    private void updateViewWithData(List<ProgramInfo> programList) {
        Object[][] data = new Object[programList.size()][3];

        for (int i = 0; i < programList.size(); i++) {
            ProgramInfo program = programList.get(i);
            data[i][0] = program.getTitle();
            data[i][1] = program.getStartTime();
            data[i][2] = program.getEndTime();
        }

        Object[] columnNames = {"Program", "Startar", "Slutar"};
        view.setProgramData(data, columnNames);
    }

    /**
     * Retrieves a list of channels based on the given channel type.
     *
     * @param channelType The type of channels to retrieve.
     * @return A list of channels matching the specified type.
     */
    public List<ChannelInfo> getChannelsByType(String channelType) {
        return model.getChannelsByType(channelType);
    }

    /**
     * ActionListener for the "Update" button.
     *
     * @return ActionListener for the "Update" button.
     */
    public ActionListener getUpdateButtonListener() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Use SwingWorker for manual data update
                new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        model.updateDataManually(channelId);
                        return null;
                    }
                }.execute();
            }
        };
    }

    /**
     * ActionListener for the channel type menu items.
     *
     * @return ActionListener for the channel type menu items.
     */
    public ActionListener getChannelItemListener() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JMenuItem item = (JMenuItem) e.getSource();
                String channelName = item.getText();
                ChannelInfo selectedChannel = model.getChannelByName(channelName);
                channelId = selectedChannel.getId();
                updateView();
            }
        };
    }

    /**
     * MouseAdapter for the program table.
     *
     * @return MouseAdapter for the program table.
     */
    public MouseAdapter getProgramTableListener() {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = view.getProgramTable().rowAtPoint(e.getPoint());
                int col = view.getProgramTable().columnAtPoint(e.getPoint());
                if (row >= 0 && col >= 0) {
                    String programName = (String) view.getProgramTable().getValueAt(row, 0);
                    ProgramInfo program = model.getProgramByTitle(channelId, programName);
                    view.showProgramDetails(program);
                }
            }
        };
    }
}
