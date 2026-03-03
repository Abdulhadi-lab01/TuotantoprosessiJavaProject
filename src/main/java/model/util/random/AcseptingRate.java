package model.util.random;
public class AcseptingRate {
    int[] distribution = {
            96, // 96% acceptance rate to get (Acsepting) as part state result
            98, //2% (ToTrash) as part state result
            100 //2% (Resaicle) as part state result

    };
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

    public static void main(String[] args) {
        AcseptingRate acseptingRate = new AcseptingRate();
        for (int i = 0; i < 100; i++) {
            System.out.println(acseptingRate.getPartState());
    }


}}


