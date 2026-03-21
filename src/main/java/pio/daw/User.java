package pio.daw;

public class User implements Localizable {
    private String id;
    private EventType lasEvent = null;
    private Boolean inside = false;

    public User(String id){
        this.id = id;
    }

    public String getId(){
        return this.id;
    }

    public Boolean isInside(){
        return this.inside;
    }

    public EventType getLastEvent(){
        return this.lasEvent;
    }

    public int getEntryCount(){
        return entryCount;
    }

    private int entryCount = 0;

    public void registerChange(EventType e){
        if (e == EventType.ENTRY) {
            if (!this.inside) {
                this.inside = true;
                this.lasEvent = e;
                this.entryCount++;
            }
        } else if (e == EventType.EXIT) {
            if (this.inside) {
                this.inside = false;
                this.lasEvent = e;
            }
        }
    }
}