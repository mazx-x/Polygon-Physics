package Math.Matrix;

import Math.Vector2.Vector2;

public class Matrix {
    private float[][] data;

    public Matrix(float[][] data){
        this.data = data;

    }

    public float[][] getData() {
        return data;
    }

    public void setMatrixData(float[][] newData){
        this.data = newData;
    }

    public float getDet(){
        return this.data[0][0] * this.data[1][1] - this.data[0][1] * this.data[1][0];
    }

    public float[] mulByVec(Vector2 vec){
        float[] vecMatrix = {vec.x,vec.y};
        return new float[] {this.data[0][0] * vecMatrix[0] + this.data[1][0] * vecMatrix[1],
                            this.data[0][1] * vecMatrix[0] + this.data[1][1] * vecMatrix[1]
        };
    }

}
