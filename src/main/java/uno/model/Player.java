package uno.model;

/** A player: a name, a hand and whether they have called UNO for their next play. */
public class Player {

    private final String name;
    private final Hand hand = new Hand();
    private boolean saidUno;

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public boolean hasSaidUno() {
        return saidUno;
    }

    public void setSaidUno(boolean saidUno) {
        this.saidUno = saidUno;
    }

    @Override
    public String toString() {
        return name;
    }
}
