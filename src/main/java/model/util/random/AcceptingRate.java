package model.util.random;
public class AcceptingRate {
    int[] distribution = {
            96, // 96% acceptance rate to get (Accepting) as part state result
            98, //2% (ToTrash) as part state result
            100 //2% (Recycle) as part state result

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
        AcceptingRate acseptingRate = new AcceptingRate();
        for (int i = 0; i < 100; i++) {
            System.out.println(acseptingRate.getPartState());
    }


}}


