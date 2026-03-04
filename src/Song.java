import java.io.Serializable;
public class Song extends Media implements Serializable {
    private String s_alb;
    private int rating; //min 1 max 5
    private Genre s_genre;

    public Song(){ //default constructor
        s_name = "Song Title";
        s_art = "Artist";
        s_alb = "Album";
        s_dur = 0;
        rating = 5;
        s_genre = Genre.UNIDENTIFIED;
    }

    public Song(String s_name, String s_art,String s_alb, int s_dur,int rating, Genre s_genre) { //constructor
        this.s_name = s_name;
        this.s_art = s_art;
        this.s_alb = s_alb;
        this.s_dur = s_dur;
        this.rating = rating;
        this.s_genre = s_genre;
    }

    public String toString(){
        return "Song: "+s_name+ "\nArtist: "+s_art+ "\nAlbum: "+s_alb+ "\nSong Duration: "+min_sec_dur()+"\nGenre: "+s_genre+"\nRating: "+rating+" Stars";
    }

    //setters

    public void setS_alb(String s_alb) {
        this.s_alb = s_alb;
    }

    public void setS_genre(Genre s_genre) {
        this.s_genre = s_genre;
    }

    //getters

    public String getS_alb() {
        return s_alb;
    }

    public int getRating() {
        return rating;
    }

    public Genre getS_genre() {
        return s_genre;
    }
}
