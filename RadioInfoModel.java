package RadioInfo;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RadioInfoModel class responsible for the functionality of the RadioInfo application.
 *
 * @version 3.0
 *  - Fixed a race condition accessing/editing the channelList.
 *  - Made sure the background thread waits for the controller instance reference to be set.
 *
 * @author Theo Hunesjö
 */
public class RadioInfoModel {
    private List<ChannelInfo> channelList;
    private List<String> channelTypes;
    private RadioInfoController controller;
    private RadioAPIService apiService;
    private DataUpdater dataUpdater;
    private final Object lock;

    /**
     * Constructor for RadioInfoModel.
     *
     * @param apiService The RadioAPIService used to fetch data from the SR API.
     */
    public RadioInfoModel(RadioAPIService apiService) {
        // Initialize
        this.apiService = apiService;
        this.channelList = null;
        this.channelTypes = null;
        this.controller = null;
        this.dataUpdater = new DataUpdater(this);
        this.lock = new Object();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Fetch channels in the background.
                synchronized (lock) {
                    channelList = fetchChannelsFromAPI();
                    channelTypes = fetchChannelTypes(channelList);
                    // If the controller is not set, wait for it to be set.
                    while(controller == null){
                        lock.wait();
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                // Update the data for the view.
                SwingUtilities.invokeLater(() -> {
                    if (controller != null) {
                        controller.dataUpdated();
                    }
                });
            }
        }.execute();
    }

    /**
     * Sets the controller associated with this model.
     *
     * @param controller The RadioInfoController to set.
     */
    public void setController(RadioInfoController controller) {
        this.controller = controller;
        synchronized (lock) {
            lock.notifyAll();
        }
    }

    /**
     * Fetches the list of channels from the SR API.
     *
     * @return The list of ChannelInfo objects.
     */
    private List<ChannelInfo> fetchChannelsFromAPI() {
        channelList = apiService.getAllChannels();
        if (channelList.isEmpty()) {
            controller.displayErrorMessage("Kunde inte hämta kanaler från API");
        }
        return channelList;
    }

    /**
     * Fetches the unique channel types from the list of channels.
     *
     * @param channelList The list of channels.
     * @return The list of unique channel types.
     */
    private List<String> fetchChannelTypes(List<ChannelInfo> channelList) {
        List<String> channelTypes = new ArrayList<>();
        for (ChannelInfo channel : channelList) {
            String channelType = channel.getChannelType();
            if (!channelTypes.contains(channelType)) {
                channelTypes.add(channelType);
            }
        }
        return channelTypes;
    }

    /**
     * Fetches the list of programs for a specific channel from the SR API.
     *
     * @param id The ID of the channel.
     * @return The list of ProgramInfo objects.
     */
    public List<ProgramInfo> fetchProgramsById(int id) {
        synchronized (lock) {
            // Get position of channel with specified id
            int i = getChannelIndexById(id);
            if (i == -1) {
                controller.displayErrorMessage("Kunde inte hitta kanal med id: " + id);
                return null;
            }
            // Check if programs have already been fetched
            if (channelList.get(i).hasFetchedPrograms()) {
                return channelList.get(i).getProgramList();
            }
            // Fetch programs from API
            List<ProgramInfo> tempList = apiService.getProgramsForChannel(id);
            if (tempList.isEmpty()) {
                controller.displayErrorMessage("Kunde inte hämta några program från API");
            }
            channelList.get(i).addProgramList(tempList);
            dataUpdater.scheduleAutoUpdate(id);
            return channelList.get(i).getProgramList();
        }
    }

    /**
     * Retrieves the index of a channel in the channelList based on its ID.
     *
     * @param channelId The ID of the channel.
     * @return The index of the channel in the channelList, or -1 if not found.
     */
    private int getChannelIndexById(int channelId) {
        for (int i = 0; i < channelList.size(); i++) {
            ChannelInfo channel = channelList.get(i);
            if (channel.getId() == channelId) {
                return i; // Found the channel, return its index
            }
        }
        return -1; // Channel not found
    }

    /**
     * Retrieves a channel based on its name.
     *
     * @param channelName The name of the channel.
     * @return The ChannelInfo object.
     */
    public ChannelInfo getChannelByName(String channelName) {
        for (ChannelInfo channel : channelList) {
            if (channel.getName().equals(channelName)) {
                return channel;
            }
        }
        return null;
    }

    /**
     * Retrieves a list of channels of a specific type.
     *
     * @param channelType The type of channels to retrieve.
     * @return The list of ChannelInfo objects.
     */
    public List<ChannelInfo> getChannelsByType(String channelType) {
        List<ChannelInfo> channels = new ArrayList<>();
        for (ChannelInfo channel : channelList) {
            if (channel.getChannelType().equals(channelType)) {
                channels.add(channel);
            }
        }
        return channels;
    }

    /**
     * Retrieves the list of channel types.
     *
     * @return The list of channel types.
     */
    public List<String> getChannelTypes() {
        return channelTypes;
    }

    /**
     * Manually updates data for a specific channel.
     *
     * @param channelId The ID of the channel to update.
     */
    public void updateDataManually(int channelId) {
        synchronized (lock) {
            // Update data manually
            int i = getChannelIndexById(channelId);
            channelList.get(i).addProgramList(apiService.getProgramsForChannel(channelId));
            notifyDataUpdated();
        }
    }

    /**
     * Notifies the controller that data has been updated.
     */
    public void notifyDataUpdated() {
        if (controller != null) {
            controller.dataUpdated();
        }
    }

    /**
     * Retrieves a program by its title for a specific channel.
     *
     * @param channelId The ID of the channel.
     * @param title      The title of the program.
     * @return The ProgramInfo object.
     */
    public ProgramInfo getProgramByTitle(int channelId, String title) {
        List<ProgramInfo> programList = fetchProgramsById(channelId);
        for (ProgramInfo program : programList) {
            if (program.getTitle().equals(title)) {
                return program;
            }
        }
        return null;
    }
}
