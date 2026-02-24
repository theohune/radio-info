package RadioInfo;

import javax.swing.*;
import java.util.List;

/**
 * ChannelInfo class responsible for storing information about a channel.
 *
 * @version 1.0
 * @author Theo Hunesjö
 */
public class ChannelInfo {
    private int id;
    private String name;
    private ImageIcon image;
    private String tagLine;
    private String siteURL;
    private String channelType;

    private List<ProgramInfo> programList;

    /**
     * Constructor for ChannelInfo
     */
    public ChannelInfo(int id, String name, ImageIcon image, String tagLine, String siteURL, String channelType) {
        this.id = id;
        this.name = name;
        this.image = image;
        this.tagLine = tagLine;
        this.siteURL = siteURL;
        this.channelType = channelType;
    }

    /**
     * Getter for the ID of the channel.
     *
     * @return The ID of the channel
     */
    public boolean hasFetchedPrograms() {
        return programList != null;
    }

    /**
     * Getter for the program list of the channel.
     *
     * @return the program list for the channel.
     */
    public List<ProgramInfo> getProgramList() {
        return programList;
    }

    /**
     * Getter for the type of the channel.
     *
     * @return The type of channel
     */
    public String getChannelType() {
        return channelType;
    }

    /**
     * Getter for the name of the channel.
     *
     * @return The name of the channel
     */
    public String getName() {
        return name;
    }

    /**
     * Getter for the ID of the channel.
     *
     * @return The ID of the channel
     */
    public int getId() {
        return id;
    }

    /**
     * Method that adds a program list to the channel.
     * @param programList
     */
    public void addProgramList(List<ProgramInfo> programList) {

        this.programList = programList;
    }
}
