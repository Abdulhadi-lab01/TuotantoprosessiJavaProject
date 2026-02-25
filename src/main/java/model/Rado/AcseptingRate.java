package model.Rado;

public class AcseptingRate {
    int[][] distribution = {
            {96, 1}, // 96% acceptance rate to get (Acsepting) as part state result
            {98, 2}, //2% (ToTrash) as part state result
            {100, 3} //2% (Resaicle) as part state result

    };
    public PartState getPartState() {
        int randomValue = (int) (Math.random() * 100) + 1; // Generate a random value between 1 and 100
        if (randomValue <= distribution[0][0]) {
            return PartState.Acsepting;
        } else if (randomValue <= distribution[1][0]) {
            return PartState.Resaicle;
        } else {
            return PartState. ToTrash;
        }

    }


    }


