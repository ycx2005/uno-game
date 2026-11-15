package uno.model;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Production {@link Shuffler} backed by {@link Random}. */
public final class RandomShuffler implements Shuffler {

    private final Random random;

    public RandomShuffler(Random random) {
        this.random = random;
    }

    @Override
    public void shuffle(List<Card> cards) {
        Collections.shuffle(cards, random);
    }
}
