import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;


public class GamePanel extends JPanel {
    //game settings
    private boolean gameover = false;
    private final int GROUND_Y = 350;
    private final Timer timer;
    private double gameSpeed = 4.0;

    //point system
    private int score = 0;
    //obstacle variables
    private ArrayList<Obstacle> obstacles = new ArrayList<>();
    private Random random = new Random();
    //player variables
    private int playerX = 100;
    private int playerY = 300;
    private int playerWidth = 40;
    private int playerHeight = 40;
    private double jumpStrength = -17.5;
    private double velocityY = 0;
    private double gravity = 0.7;
    private boolean jumping = false;

    //window dimensions
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.black);


        this.setFocusable(true);
        this.addKeyListener(new java.awt.event.KeyAdapter(){
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                int code = e.getKeyCode();
                if(code == KeyEvent.VK_SPACE){
                    jump();
                }
                if(code == KeyEvent.VK_R){
                    if(gameover){
                        restartGame();
                    }
                }
            }
        });
        spawnObstacles();

        timer = new Timer(16, e -> gameLoop());
        timer.start();
    }

    private void gameLoop(){
        if(!gameover){
            gameSpeed += 0.001; //slow smooth ramp
            score++;
            updatePlayer();

            for (Obstacle o : obstacles) {
                o.update();

                if (o.isOffScreen()) {
                    //reset to far right with new spacing
                    o.x = 800 + 300;
                    o.width = 20 + random.nextInt(60);
                }
            }

            checkCollision();
        }
        repaint();
    }

    private void updatePlayer(){
        //apply gravity
        velocityY += gravity;
        playerY += (int) velocityY;

        //ground collision
        if(playerY >= GROUND_Y - playerHeight){
            playerY = GROUND_Y - playerHeight;
            velocityY = 0;
            jumping = false;
        }
    }
    private void jump(){
        if(!jumping){
            jumping = true;
            velocityY = jumpStrength;
        }
    }
    private void checkCollision(){
        if(gameover) return;

        java.awt.Rectangle playerRect = getPlayerBounds();

        for(Obstacle o : obstacles){
            java.awt.Rectangle obstacleRect =
                    new  java.awt.Rectangle(o.x, o.y, o.width, o.height);

            if(playerRect.intersects(obstacleRect)){
                System.out.println("GAME OVER");
                gameover = true;
                timer.stop();
            }
        }
    }

    private void spawnObstacles(){
        int startX = 800;

        for(int i = 0; i < 5; i++){
            int width = 20 + random.nextInt(60); //20-80 px wide
            int spacing = 300; //even px spacing
            startX += spacing;

            obstacles.add(new Obstacle(
                    startX,
                    GROUND_Y - 50,
                    width,
                    50,
                    5
            ));
        }
    }
    private void restartGame(){
        //reset player
        playerX = 100;
        playerY = 300;
        velocityY = 0;
        jumping = false;

        //reset obstacles
        obstacles.clear();
        spawnObstacles();

        //reset game state
        gameover = false;

        //reset score
        score = 0;

        //reset game speed
        gameSpeed = 4.0;

        //restart timer
        timer.start();
    }
    //helpers
    private java.awt.Rectangle getPlayerBounds(){
        return new java.awt.Rectangle(playerX, playerY, playerWidth, playerHeight);
    }
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        //drawing the floor
        g.setColor(Color.gray);
        g.fillRect(0, GROUND_Y, getWidth(), 50);

        //obstacle
       for(Obstacle o : obstacles) {
            g.setColor(Color.blue);
            g.fillRect(o.x, o.y, o.width, o.height);

            //collision debugging frame
//            g.setColor(Color.green);
//            g.drawRect(o.x, o.y, o.width, o.height);
        }
        //player
        g.setColor(Color.white);
        g.fillRect(playerX, playerY, playerWidth, playerHeight); //temporary player square

        //for debugging collision
//        g.setColor(Color.green);
//        g.drawRect(playerX, playerY, playerWidth, playerHeight);
        //score on screen
        g.setColor(Color.white);
        g.drawString("Score: " + score, 20, 40);

        //game over text
        if(gameover){
            g.setColor(Color.red);
            g.drawString("GAME OVER - Press R to Restart", 300, 300);
        }

    }

    public double getGameSpeed() {
        return gameSpeed;
    }
}
