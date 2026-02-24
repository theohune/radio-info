package RadioInfo;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import javax.swing.*;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * RadioAPIService class responsible for fetching data from the SR API.
 *
 * @version 1.0
 * @author Theo Hunesjö
 */
public class RadioAPIService {
    private static final String API_BASE_URL = "http://api.sr.se/api/v2/channels/?pagination=false";
    private static final DateTimeFormatter UTC_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter CET_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId CET_ZONE = ZoneId.of("Europe/Stockholm");

    /**
     * Constructor for RadioAPIService.
     */
    public RadioAPIService() {
        // Initialize
    }

    /**
     * Fetches information about all channels from the SR API.
     *
     * @return List of ChannelInfo objects containing channel information.
     */
    public List<ChannelInfo> getAllChannels() {
        List<ChannelInfo> channelList = new ArrayList<>();

        try {
            URL url = new URL(API_BASE_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            SAXParserFactory saxParserFactory = SAXParserFactory.newInstance();
            SAXParser saxParser = saxParserFactory.newSAXParser();

            RadioHandler handler = new RadioHandler();
            saxParser.parse(connection.getInputStream(), handler);

            channelList = handler.getChannelList();

        } catch (IOException | SAXException | ParserConfigurationException e) {
            // Error is handled in Model
        }

        return channelList;
    }

    /**
     * Fetches program information for a specific channel.
     *
     * @param channelId The ID of the channel for which to fetch programs.
     * @return List of ProgramInfo objects containing program information.
     */
    public List<ProgramInfo> getProgramsForChannel(int channelId) {
        List<ProgramInfo> programList = new ArrayList<>();

        try {
            // Get the current date and time
            LocalDateTime currentDateTime = LocalDateTime.now();
            LocalDate firstDay;
            LocalDate otherDay;
            if (currentDateTime.getHour() < 12) {
                // If the current time is before 12:00, we want to get the programs for the previous day
                firstDay = currentDateTime.toLocalDate().minusDays(1);
                otherDay = firstDay.plusDays(1);

            } else {
                firstDay = currentDateTime.toLocalDate();
                otherDay = firstDay.plusDays(1);
            }
            // Calculate the start and end date-time for the 12-hour window
            // Accounts for the fact that API uses UTC.
            LocalDateTime startDate = currentDateTime.minusHours(13);
            LocalDateTime endDate = currentDateTime.plusHours(11);

            // Format the start and end date-time as strings in the desired format
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedStartDate = startDate.format(formatter);
            String formattedEndDate = endDate.format(formatter);

            // Format the days. The API expects the format yyyy-MM-dd.
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String formattedFirstDay = firstDay.format(dateFormatter);
            String formattedOtherDay = otherDay.format(dateFormatter);

            URL url = new URL("https://api.sr.se/v2/scheduledepisodes?channelid=" + channelId + "&pagination=false&date=" + formattedFirstDay);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            SAXParserFactory saxParserFactory = SAXParserFactory.newInstance();
            SAXParser saxParser = saxParserFactory.newSAXParser();

            ProgramHandler programHandler = new ProgramHandler(channelId, formattedStartDate, formattedEndDate);
            saxParser.parse(connection.getInputStream(), programHandler);

            // Parse the programs for the other day
            url = new URL("https://api.sr.se/v2/scheduledepisodes?channelid=" + channelId + "&pagination=false&date=" + formattedOtherDay);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            saxParser.parse(connection.getInputStream(), programHandler);

            // Get the list of programs
            programList = programHandler.getProgramList();

        } catch (IOException | SAXException | ParserConfigurationException e) {
            // Error is handled in Model
        }

        return programList;
    }

    /**
     * Handler for SAX parsing of channel information.
     */
    private static class RadioHandler extends DefaultHandler {
        private List<ChannelInfo> channelList = new ArrayList<>();
        private int currentId;
        private String currentName = "";
        private String currentTagLine = "";
        private String currentSiteURL = "";
        private String currentImageURL = "";
        private String channelType = "";

        /**
         * Getter for the list of channels.
         *
         * @return List of ChannelInfo objects.
         */
        public List<ChannelInfo> getChannelList() {
            return channelList;
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            switch (qName) {
                case "channel":
                    currentId = Integer.parseInt(attributes.getValue("id"));
                    currentName = attributes.getValue("name");
                    break;
                case "tagline":
                    currentTagLine = "";
                    break;
                case "siteurl":
                    currentSiteURL = "";
                    break;
                case "image":
                    currentImageURL = "";
                    break;
                case "channeltype":
                    channelType = "";
                    break;

            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            String str = new String(ch, start, length).trim();
            if (currentTagLine.isEmpty()) {
                currentTagLine += str;
            } else if (currentSiteURL.isEmpty()) {
                currentSiteURL += str;
            } else if (currentImageURL.isEmpty()) {
                currentImageURL += str;
            } else if (channelType.isEmpty()) {
                channelType += str;
            }
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            if (qName.equalsIgnoreCase("channel")) {
                ChannelInfo channelInfo = new ChannelInfo(currentId, currentName, new ImageIcon(currentImageURL), currentTagLine, currentSiteURL, channelType);
                channelList.add(channelInfo);
            }
        }
    }

    /**
     * Handler for SAX parsing of program information.
     */
    private static class ProgramHandler extends DefaultHandler {
        private List<ProgramInfo> programList = new ArrayList<>();
        private int channelId;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private String currentEpisodeId = "";
        private String currentTitle = "";
        private String currentDescription = "";
        private String currentStartTimeUTC = "";
        private String currentEndTimeUTC = "";
        private String currentImageURL = "";

        /**
         * Constructor for ProgramHandler.
         *
         * @param channelId          The ID of the channel for which to fetch programs.
         * @param formattedStartDate The formatted start date.
         * @param formattedEndDate   The formatted end date.
         */
        public ProgramHandler(int channelId, String formattedStartDate, String formattedEndDate) {
            this.channelId = channelId;
            this.startDate = LocalDateTime.parse(formattedStartDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            this.endDate = LocalDateTime.parse(formattedEndDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        /**
         * Getter for the list of programs.
         *
         * @return List of ProgramInfo objects.
         */
        public List<ProgramInfo> getProgramList() {
            return programList;
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            switch (qName) {
                case "episodeid":
                    currentEpisodeId = "";
                    break;
                case "title":
                    currentTitle = "";
                    break;
                case "description":
                    currentDescription = "";
                    break;
                case "starttimeutc":
                    currentStartTimeUTC = "";
                    break;
                case "endtimeutc":
                    currentEndTimeUTC = "";
                    break;
                case "imageurl":
                    currentImageURL = "";
                    break;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            String str = new String(ch, start, length).trim();
            if (currentTitle.isEmpty()) {
                currentTitle += str;
            } else if (currentDescription.isEmpty()) {
                currentDescription += str;
            } else if (currentStartTimeUTC.isEmpty()) {
                currentStartTimeUTC += str;
            } else if (currentEndTimeUTC.isEmpty()) {
                currentEndTimeUTC += str;
            } else if (currentImageURL.isEmpty()) {
                currentImageURL += str;
            } else if (currentEpisodeId.isEmpty()) {
                currentEpisodeId += str;
            }
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            if (qName.equalsIgnoreCase("scheduledepisode")) {
                LocalDateTime startTime = LocalDateTime.parse(currentStartTimeUTC, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX"));
                if (startTime.isAfter(startDate) && startTime.isBefore(endDate)) {
                    URL url;
                    if (currentImageURL.isEmpty()) {
                        currentImageURL = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ac/No_image_available.svg/600px-No_image_available.svg.png";
                    }
                    try {
                        url = new URL(currentImageURL);
                    } catch (MalformedURLException e) {
                        return;
                    }

                    ProgramInfo programInfo = new ProgramInfo(currentEpisodeId, currentTitle, currentDescription,
                            currentStartTimeUTC, currentEndTimeUTC, channelId, new ImageIcon(url));
                    programList.add(programInfo);
                }
            }
        }
    }
}
