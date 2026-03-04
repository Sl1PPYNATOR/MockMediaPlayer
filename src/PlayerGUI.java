import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.JFileChooser;
import java.io.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;

public class PlayerGUI extends JFrame {

    private JTable songTable;
    private JLabel playingLabel;
    private JLabel durLabel;
    private JLabel songNumbLabel;
    private DefaultTableModel tableModel;
    ArrayList<Song> cPlaylist = new ArrayList<Song>();
    ArrayList<Song> tempPlaylist = new ArrayList<Song>();
    boolean isSongPlaying = false;

    /**
     * is responsible for creating the gui, action listener, table, menu bar, etc
     */
    public PlayerGUI() {
        setTitle("Media Player");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem newPlaylist = new JMenuItem("New Playlist");
        JMenuItem savePlaylist = new JMenuItem("Save Playlist");
        JMenuItem loadPlaylist = new JMenuItem("Load Playlist");
        JMenuItem exitProgram = new JMenuItem("Exit Program");

        fileMenu.add(newPlaylist);
        fileMenu.add(savePlaylist);
        fileMenu.add(loadPlaylist);
        fileMenu.addSeparator();
        fileMenu.add(exitProgram);
        menuBar.add(fileMenu);

        newPlaylist.addActionListener(e -> createNewPlaylist());
        savePlaylist.addActionListener(e -> savePlaylist(cPlaylist));
        loadPlaylist.addActionListener(e -> loadPlaylist());

        JMenu songMenu = new JMenu("Song");

        JMenuItem addSong = new JMenuItem("Add Song");
        JMenuItem deleteSong = new JMenuItem("Delete Song");

        songMenu.add(addSong);
        songMenu.add(deleteSong);
        menuBar.add(songMenu);

        addSong.addActionListener(e -> addPlaylistSong(cPlaylist));
        deleteSong.addActionListener(e -> deletePlaylistSong(cPlaylist));

        JMenu playbackMenu = new JMenu("Playback");

        JMenuItem playSong = new JMenuItem("Play");
        JMenuItem pauseSong = new JMenuItem("Pause");
        JMenuItem stopSong = new JMenuItem("Stop");

        playbackMenu.add(playSong);
        playbackMenu.add(pauseSong);
        playbackMenu.add(stopSong);
        menuBar.add(playbackMenu);

        playSong.addActionListener(e -> playSelectedSong(cPlaylist));
        pauseSong.addActionListener(e -> pauseSelectedSong(cPlaylist));
        stopSong.addActionListener(e -> stopSelectedSong(cPlaylist));


        JMenu filterMenu = new JMenu("Options");

        JMenu sortPlaylist = new JMenu("Sort Playlist");
        JMenuItem sortTitle = new JMenuItem("By Title");
        JMenuItem sortArtist = new JMenuItem("By Artist");
        JMenuItem sortGenre = new JMenuItem("By Genre");
        JMenuItem shufflePlaylist = new JMenuItem("Shuffle Playlist");

        shufflePlaylist.addActionListener(e -> shufflePlaylist(cPlaylist));
        sortTitle.addActionListener(e -> sortPlaylistTitle(cPlaylist));
        sortArtist.addActionListener(e -> sortPlaylistArtist(cPlaylist));
        sortGenre.addActionListener(e -> sortPlaylistGenre(cPlaylist));


        filterMenu.add(sortPlaylist);
        sortPlaylist.add(sortTitle);
        sortPlaylist.add(sortArtist);
        sortPlaylist.add(sortGenre);
        filterMenu.add(shufflePlaylist);
        menuBar.add(filterMenu);


        setJMenuBar(menuBar);
        playingLabel = new JLabel("Now Playing: Nothing");
        durLabel = new JLabel("Playlist Duration: ");
        songNumbLabel = new JLabel("Songs: ");
        JPanel statusBar = new JPanel(new GridLayout(1, 3));
        statusBar.add(playingLabel);
        statusBar.add(songNumbLabel);
        statusBar.add(durLabel);
        add(statusBar, BorderLayout.NORTH);

        String[] columnNames = {"Title", "Artist", "Album", "Genre", "Duration","Rating"};

        /*
          creates table and makes it non-editable
         */
        tableModel = new DefaultTableModel(columnNames, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        songTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(songTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        JButton playButton = new JButton("Play");
        JButton pauseButton = new JButton("Pause");
        JButton nextButton = new JButton(">>");
        JButton stopButton = new JButton("Stop");
        playButton.addActionListener(e -> playSelectedSong(cPlaylist));
        pauseButton.addActionListener(e -> pauseSelectedSong(cPlaylist));
        nextButton.addActionListener(e -> playNextSong(cPlaylist));
        stopButton.addActionListener(e -> stopSelectedSong(cPlaylist));
        controlPanel.add(stopButton);
        controlPanel.add(pauseButton);
        controlPanel.add(playButton);
        controlPanel.add(nextButton);
        add(controlPanel, BorderLayout.SOUTH);

        exitProgram.addActionListener(e -> System.exit(0));

        updateTable(cPlaylist);

        setVisible(true);
    }

    /**
     * adds songs form playlist to table
     * @param upPlaylist current playlist
     */
    private void updateTable(ArrayList<Song> upPlaylist) {
        tableModel.setRowCount(0);
        for (Song song : upPlaylist) {
            Object[] row = new Object[]{
                    song.getS_name(),
                    song.getS_art(),
                    song.getS_alb(),
                    song.getS_genre(),
                    song.min_sec_dur(),
                    song.getRating()
            };
            tableModel.addRow(row);
        }
        updateSongNumb(upPlaylist);
        updatePlaylistDuration(upPlaylist);
    }

    /**
     * plays selected song from table
     * @param upPlaylist current playlist
     */
    private void playSelectedSong(ArrayList<Song> upPlaylist) {
        int selectedRow = songTable.getSelectedRow();
        if (selectedRow != -1) {
            Song selectedSong = upPlaylist.get(selectedRow);
            playingLabel.setText("Now Playing: " + selectedSong.getS_name() + " by " + selectedSong.getS_art());
            isSongPlaying = true;
        } else {
            JOptionPane.showMessageDialog(this, "Please select a song to play.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * pauses selected song from table
     * @param upPlaylist current playlist
     */
    private void pauseSelectedSong(ArrayList<Song> upPlaylist) {
        int selectedRow = songTable.getSelectedRow();
        if ((selectedRow != -1 && isSongPlaying)) {
            Song selectedSong = upPlaylist.get(selectedRow);
            playingLabel.setText("Paused: " + selectedSong.getS_name() + " by " + selectedSong.getS_art());
        } else {
            JOptionPane.showMessageDialog(this, "No song currently playing.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * plays the song that is after the current one regardless if the current one plays or is paused
     * @param upPlaylist current playlist
     */
    private void playNextSong(ArrayList<Song> upPlaylist) {
        int selectedRow = songTable.getSelectedRow();
        int nextRow = selectedRow + 1;
        if (selectedRow != -1 && nextRow < songTable.getRowCount()) {
            Song selectedSong = upPlaylist.get(nextRow);
            songTable.setRowSelectionInterval(nextRow, nextRow);
            playingLabel.setText("Now Playing: " + selectedSong.getS_name() + " by " + selectedSong.getS_art());
            isSongPlaying = true;
        }else {
            playingLabel.setText("Now Playing: Nothing");
            songTable.clearSelection();
            isSongPlaying = false;
            JOptionPane.showMessageDialog(this, "No more songs to play.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Stops currently Playing/Paused song
     * @param upPlaylist current playlist
     */
    private void stopSelectedSong(ArrayList<Song> upPlaylist) {
        playingLabel.setText("Now Playing: Nothing");
        songTable.clearSelection();
        isSongPlaying = false;
    }

    /**
     * calculates number of songs in playlists and displays them
     * @param upPlaylist current playlist
     */
    private void updateSongNumb(ArrayList<Song> upPlaylist) {
        long totalSongs = upPlaylist.size();
        songNumbLabel.setText("Songs: " + totalSongs);
    }

    /**
     * calculates total duration of all songs in playlists and displays it
     * @param upPlaylist current playlist
     */
    private void updatePlaylistDuration(ArrayList<Song> upPlaylist) {
        int playlistSec = upPlaylist.stream()
                .mapToInt(Song::getS_dur)
                .sum();
        int pHrs = playlistSec / 3600;
        int pMin = (playlistSec % 3600) / 60;
        int rPSec = playlistSec % 60;
        String durFormatted = String.format("%d:%02d:%02d", pHrs, pMin, rPSec);
        durLabel.setText("Playlist Duration: "+ durFormatted);
    }

    /**
     * creates new playlist object and makes sure user knows the consequences,
     * by creating a pop-up window
     */
    private void createNewPlaylist() {
        Object[] options = {"Continue", "Cancel"};

        int choice = JOptionPane.showOptionDialog(
                null,
                "Do you want to create a new playlist?\nCurrent playlist will be lost if not saved.",
                "Confirm Action",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.YES_OPTION) {
            ArrayList<Song> cPlaylist = new ArrayList<Song>();
            updateTable(cPlaylist);
        }
    }

    /**
     * saves current playlist to a "Playlists" folder in the jar location (default), user can choose other locations
     * @param upPlaylist current playlist
     */
    public void savePlaylist(ArrayList<Song> upPlaylist) {
        try {
            File jarDir = new File(this.getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
            File playlistFolder = new File(jarDir, "Playlists");
            if (!playlistFolder.exists()) {
                playlistFolder.mkdirs();
            }
            JFileChooser fileChooser = new JFileChooser(playlistFolder);
            fileChooser.setDialogTitle("New Playlist");
            int userSelection = fileChooser.showSaveDialog(null);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File playlistFile = fileChooser.getSelectedFile();
                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(playlistFile))) {
                    oos.writeObject(upPlaylist);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * loads playlist form a "Playlists" folder in the jar location (default), user can choose other locations
     */
    public void loadPlaylist() {
        try {
            File jarDir = new File(this.getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
            File playlistFolder = new File(jarDir, "Playlists");
            JFileChooser fileChooser = new JFileChooser(playlistFolder);
            fileChooser.setDialogTitle("Open Playlist");
            int userSelection = fileChooser.showOpenDialog(null);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File playlistFile = fileChooser.getSelectedFile();
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(playlistFile))) {
                    cPlaylist = (ArrayList<Song>) ois.readObject();
                    updateTable(cPlaylist);
                } catch (IOException | ClassNotFoundException e) {
                    System.err.println("Error reading file: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * randomizes order of playlist and adds it to the table (does not save changes)
     * @param upPlaylist current playlist
     */
    public void shufflePlaylist(ArrayList<Song> upPlaylist) {
        tempPlaylist = upPlaylist;
        Collections.shuffle(tempPlaylist);
        updateTable(tempPlaylist);
    }

    /**
     * sorts order of playlist (song name) and adds it to the table (does not save changes)
     * @param upPlaylist current playlist
     */
    public void sortPlaylistTitle(ArrayList<Song> upPlaylist){
        tempPlaylist = (ArrayList<Song>) upPlaylist.stream()
                .sorted(Comparator.comparing(Song::getS_name))
                .collect(Collectors.toList());
        updateTable(tempPlaylist);
    }

    /**
     * sorts order of playlist (artist name) and adds it to the table (does not save changes)
     * @param upPlaylist current playlist
     */
    public void sortPlaylistArtist(ArrayList<Song> upPlaylist){
        tempPlaylist = (ArrayList<Song>) upPlaylist.stream()
                .sorted(Comparator.comparing(Song::getS_art))
                .collect(Collectors.toList());
        updateTable(tempPlaylist);
    }

    /**
     * sorts order of playlist (Genre) and adds it to the table (does not save changes)
     * @param upPlaylist current playlist
     */
    public void sortPlaylistGenre(ArrayList<Song> upPlaylist){
        tempPlaylist = (ArrayList<Song>) upPlaylist.stream()
                .sorted(Comparator.comparing(Song::getS_genre))
                .collect(Collectors.toList());
        updateTable(tempPlaylist);
    }

    /**
     * creates pop up window to allow users to create and add a song to the current playlists (playlist needs to be saved manually to keep song)
     * @param upPlaylist current playlists
     */
    public void addPlaylistSong(ArrayList<Song> upPlaylist) {
        JTextField nameField = new JTextField(15);
        JTextField artField = new JTextField(15);
        JTextField albField = new JTextField(15);
        JTextField durField = new JTextField(15);

        SpinnerNumberModel ratModel = new SpinnerNumberModel(1, 1, 5, 1);
        JSpinner ratSpinner = new JSpinner(ratModel);
        JComboBox<Genre> genreCombo = new JComboBox<>(Genre.values());

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Song Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Artist:"));
        panel.add(artField);
        panel.add(new JLabel("Album:"));
        panel.add(albField);
        panel.add(new JLabel("Duration (in seconds):"));
        panel.add(durField);
        panel.add(new JLabel("Rating (1-5):"));
        panel.add(ratSpinner);
        panel.add(new JLabel("Genre:"));
        panel.add(genreCombo);

        int result = JOptionPane.showConfirmDialog(null, panel, "Enter Song Details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            String artist = artField.getText();
            String album = albField.getText();
            String durSec = durField.getText().trim();

            if (name.isEmpty() || artist.isEmpty() || album.isEmpty() || durSec.isEmpty()) {
                JOptionPane.showMessageDialog(null, "All fields must be filled out!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int duration = Integer.parseInt(durSec);

                if (duration <= 0) {
                    JOptionPane.showMessageDialog(null, "Duration must be a positive number.");
                    return;
                }

                int rating = (Integer) ratSpinner.getValue();
                Genre genre = (Genre) genreCombo.getSelectedItem();

                upPlaylist.add(new Song(name, artist, album, duration, rating, genre));

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number for duration.");
            }
        }
        updateTable(upPlaylist);
    }

    /**
     * deletes currently selected song from playlist (must save playlist manually)
     * @param upPlaylist current playlists
     */
    public void deletePlaylistSong(ArrayList<Song> upPlaylist) {
        int selectedRow = songTable.getSelectedRow();

        if (selectedRow != -1) {
            upPlaylist.remove(selectedRow);

            updateTable(upPlaylist);

            JOptionPane.showMessageDialog(null, "Song removed successfully.");
        } else {
            JOptionPane.showMessageDialog(null, "Please select a song from the table to remove.", "Selection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PlayerGUI::new); {
        }
    }
}