public class Obstacle {
    public int x,y, width, height, speed;

    public Obstacle(int x, int y, int width, int height,int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public void update(){
        x -= speed;
    }

    public boolean isOffScreen(){
        return x + width < 0;
    }
}
