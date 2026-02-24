package RadioInfo;

import java.util.Collections;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DataUpdater class responsible for updating data in the model at a specified interval.
 *
 * @version 2.0
 *  - Added synchronization to the channelTimers map.
 * @author Theo Hunesjö
 */
public class DataUpdater {
    private static final long UPDATE_INTERVAL = 3600000; // 1 hour in milliseconds

    private RadioInfoModel model;
    private Map<Integer, Timer> channelTimers;

    /**
     * Constructor for DataUpdater.
     *
     * @param model The RadioInfoModel to update data in.
     */
    public DataUpdater(RadioInfoModel model) {
        this.model = model;
        this.channelTimers = Collections.synchronizedMap(new ConcurrentHashMap<>());
    }

    /**
     * Schedule automatic updates for a specific channel.
     *
     * @param channelId The ID of the channel to schedule updates for.
     */
    public void scheduleAutoUpdate(int channelId) {
        synchronized (channelTimers) {
            if (!channelTimers.containsKey(channelId)) {
                Timer timer = new Timer(true);
                timer.scheduleAtFixedRate(new TimerTask() {
                    @Override
                    public void run() {
                        updateData(channelId);
                    }
                }, UPDATE_INTERVAL, UPDATE_INTERVAL);

                channelTimers.put(channelId, timer);
            }
        }
    }

    /**
     * Update data for a specific channel in the model.
     *
     * @param channelId The ID of the channel to update.
     */
    private void updateData(int channelId) {
        // Retrieve and update data for the specific channel in the model
        model.updateDataManually(channelId);
        System.out.println("Data updated for channel " + channelId);
    }
}