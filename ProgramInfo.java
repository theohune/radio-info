package RadioInfo;

import javax.swing.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.zone.ZoneRulesException;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * ProgramInfo class responsible for storing information about a program.
 *
 * @version 1.0
 * @author Theo Hunesjö
 */
public class ProgramInfo {
    private String currentEpisodeId;
    private String currentTitle;
    private String currentDescription;
    private String currentStartTimeCET;
    private String currentEndTimeCET;
    private int channelId;
    private ImageIcon currentImage;
    private static final DateTimeFormatter UTC_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX");
    private static final DateTimeFormatter CET_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId CET_ZONE = ZoneId.of("Europe/Stockholm");

    /**
     * Constructor for ProgramInfo.
     *
     * @param currentEpisodeId      The ID of the program episode.
     * @param currentTitle          The title of the program.
     * @param currentDescription    The description of the program.
     * @param currentStartTimeUTC   The start time of the program in UTC.
     * @param currentEndTimeUTC     The end time of the program in UTC.
     * @param channelId             The ID of the channel to which the program belongs.
     * @param currentImage          The image associated with the program.
     */
    public ProgramInfo(String currentEpisodeId, String currentTitle,
                       String currentDescription, String currentStartTimeUTC,
                       String currentEndTimeUTC, int channelId, ImageIcon currentImage) {
        this.currentEpisodeId = currentEpisodeId;
        this.currentTitle = currentTitle;
        this.currentDescription = currentDescription;
        this.currentStartTimeCET = UTCToCET(currentStartTimeUTC);
        this.currentEndTimeCET = UTCToCET(currentEndTimeUTC);
        this.channelId = channelId;
        this.currentImage = currentImage;
    }

    /**
     * Converts UTC time to CET time and formats the result.
     *
     * @param currentStartTimeUTC The start time in UTC.
     * @return The formatted start time in CET, or an error message if an exception occurs.
     */
    private String UTCToCET(String currentStartTimeUTC) {
        if(currentStartTimeUTC.isEmpty()) {
            return "";
        }
        try {
            LocalDateTime utcDateTime = LocalDateTime.parse(currentStartTimeUTC, UTC_FORMATTER);
            ZonedDateTime utcZonedDateTime = ZonedDateTime.of(utcDateTime, ZoneId.of("UTC"));

            // Convert UTC to CET
            ZonedDateTime cetZonedDateTime = utcZonedDateTime.withZoneSameInstant(CET_ZONE);

            // Format the result
            return CET_FORMATTER.format(cetZonedDateTime);
        } catch (DateTimeParseException e) {
            // Handle parsing errors
            return "Error parsing date and time";
        } catch (ZoneRulesException e) {
            // Handle zone-related errors
            return "Error handling time zones";
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            return "An unexpected error occurred";
        }
    }

    /**
     * Getter for the program title.
     *
     * @return The title of the program.
     */
    public String getTitle() {
        return currentTitle;
    }

    /**
     * Getter for the program start time.
     *
     * @return The start time of the program in CET.
     */
    public String getStartTime() {
        return currentStartTimeCET;
    }

    /**
     * Getter for the program end time.
     *
     * @return The end time of the program in CET.
     */
    public String getEndTime() {
        return currentEndTimeCET;
    }

    /**
     * Getter for the program description.
     *
     * @return The description of the program.
     */
    public String getDescription() {
        return currentDescription;
    }

    /**
     * Getter for the program image.
     *
     * @return The image associated with the program.
     */
    public ImageIcon getImage() {
        return currentImage;
    }
}
