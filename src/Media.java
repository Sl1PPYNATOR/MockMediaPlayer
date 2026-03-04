import java.io.Serializable;

public class Media implements Serializable {
    String s_name;
    String s_art;
    int s_dur;

    /**
     * formates the duration to a readable human format
     * @return song duration
     */
    public String min_sec_dur() {
        int s_min = s_dur / 60;
        int s_sec = s_dur % 60;
        if (s_sec < 10) {
            return s_min + ":0" + s_sec;
        } else {
            return s_min + ":" + s_sec;
        }
    }


    public void setS_art(String s_art) {
        this.s_art = s_art;
    }

    public void setS_dur(int s_dur) {
        this.s_dur = s_dur;
    }

    public void setS_name(String s_name) {
        this.s_name = s_name;
    }

    public String getS_art() {
        return s_art;
    }

    public int getS_dur() {
        return s_dur;
    }

    public String getS_name() {
        return s_name;
    }
}
