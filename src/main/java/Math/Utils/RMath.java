package Math.Utils;

import java.util.Random;

public class RMath {

    private static Random random;

    public static float round(float num,int precision){
        int factor = (int) Math.pow(10,precision);
        return (float) Math.round(num * factor) / factor;
    }

    public static int getNextInt(int min,int max) {
        if (max < min){
            System.err.println("Max cant be smaller than Min");
        }
        random = new Random();
        return random.nextInt(min,max);
    }

}
