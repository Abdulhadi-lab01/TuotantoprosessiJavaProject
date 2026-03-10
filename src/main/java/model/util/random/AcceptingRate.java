package model.util.random;

/**
 * Determines the quality control outcome for parts based on a probability distribution.
 * Uses a weighted random selection to simulate real-world acceptance rates:
 * - 97% acceptance rate (Accepting)
 * - 2% rejection to trash (ToTrash)
 * - 2% recycling/rework (Recycle)
 */
public class AcceptingRate {
    /**
     * Cumulative distribution for part states.
     * Index 0: 97% acceptance rate (Accepting)
     * Index 1: 98% cumulative for rejection (ToTrash)
     * Index 2: 100% cumulative for recycling (Recycle)
     */
    int[] distribution = {
            97, // 97% acceptance rate to get (Accepting) as part state result
            98, // 1% (ToTrash) as part state result
            100 // 2% (Recycle) as part state result

    };

    /**
     * Determines the quality control outcome for a part using random selection.
     * Generates a random value and maps it to a PartState based on the distribution.
     *
     * @return the determined PartState (Accepting, ToTrash, or Recycle)
     */
    public PartState getPartState() {
        int randomValue = (int) (Math.random() * 100) + 1; // Generate a random value between 1 and 100
        if (randomValue <= distribution[0]) {
            return PartState.Accepting;
        } else if (randomValue <= distribution[1]) {
            return PartState.ToTrash;
        } else {
            return PartState.Recycle;
        }

    }

    /**
     * Main method for testing the AcceptingRate distribution.
     * Generates 100 random part states to verify the probability distribution.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        AcceptingRate acseptingRate = new AcceptingRate();
        for (int i = 0; i < 100; i++) {
            System.out.println(acseptingRate.getPartState());
    }


}}


