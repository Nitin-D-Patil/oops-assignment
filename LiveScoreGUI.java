import javax.swing.*;
import java.awt.*;
import java.util.Random;

// ---------------- CUSTOM EXCEPTIONS ----------------
// Inheritance (Exception class is parent)
// These are user-defined exceptions (OOP concept)

class MatchNotStartedException extends Exception {
    public MatchNotStartedException(String msg) {
        super(msg); // calling parent class constructor
    }
}

class MatchOverException extends Exception {
    public MatchOverException(String msg) {
        super(msg);
    }
}

// ---------------- MATCH CLASS ----------------
// Encapsulation: Data (runs, wickets, etc.) is hidden (private)
// Methods provide controlled access

class Match {
    private int runs = 0;
    private int wickets = 0;
    private int overs = 0;
    private int balls = 0;
    private boolean started = false;
    private boolean finished = false;

    // Method to start match (Abstraction)
    public synchronized void startMatch() {
        started = true;
        finished = false;
        runs = wickets = overs = balls = 0;
    }

    // Method to simulate one ball
    public synchronized void playBall() throws Exception {

        // Exception Handling
        if (!started)
            throw new MatchNotStartedException("Match not started!");

        if (finished)
            throw new MatchOverException("Match already finished!");

        Random rand = new Random();
        int outcome = rand.nextInt(8); // 0–6 runs or 7 = wicket

        if (outcome == 7) {
            wickets++;
        } else {
            runs += outcome;
        }

        balls++;
        if (balls == 6) {
            overs++;
            balls = 0;
        }

        // Match ending condition
        if (overs == 5 || wickets == 10) {
            finished = true;
        }
    }

    // Getter method (Encapsulation)
    public synchronized String getScore() {
        return runs + "/" + wickets + " (" + overs + "." + balls + ")";
    }

    public synchronized boolean isFinished() {
        return finished;
    }
}

// ---------------- SCORE UPDATER THREAD ----------------
// Inheritance: Thread class is extended
// This class runs in parallel (Multithreading)

class ScoreUpdater extends Thread {
    private Match match;
    private JTextArea commentary;

    // Constructor (Object Initialization)
    public ScoreUpdater(Match match, JTextArea commentary) {
        this.match = match;
        this.commentary = commentary;
    }

    // Polymorphism: run() method overridden from Thread class
    public void run() {
        while (true) {
            try {
                Thread.sleep(2000); // Thread control

                if (!match.isFinished()) {
                    match.playBall(); // calling method of another class
                    commentary.append("Ball played! Score: " + match.getScore() + "\n");
                } else {
                    commentary.append("🏁 Match Finished!\n");
                    break;
                }

            } catch (Exception e) {
                // Exception handling
                commentary.append("Error: " + e.getMessage() + "\n");
            }
        }
    }
}

// ---------------- DISPLAY THREAD ----------------
// Another thread running simultaneously
// Demonstrates multithreading clearly

class ScoreDisplay extends Thread {
    private Match match;
    private JLabel scoreLabel;

    public ScoreDisplay(Match match, JLabel scoreLabel) {
        this.match = match;
        this.scoreLabel = scoreLabel;
    }

    public void run() {
        while (true) {
            // Accessing data via method (Encapsulation)
            scoreLabel.setText("Score: " + match.getScore());
            try {
                Thread.sleep(1000);
            } catch (Exception e) {}
        }
    }
}

// ---------------- GUI CLASS ----------------
// Inheritance: JFrame class extended (OOP concept)

public class LiveScoreGUI extends JFrame {

    // Object Creation (OOP)
    private Match match = new Match();

    private JTextArea commentary = new JTextArea(10, 30);
    private JLabel scoreLabel = new JLabel("Score: 0/0 (0.0)");

    private ScoreUpdater updater;

    public LiveScoreGUI() {

        setTitle("🏏 Live Score System");
        setSize(400, 350);
        setLayout(new FlowLayout());

        commentary.setEditable(false);
        JScrollPane scroll = new JScrollPane(commentary);

        JButton startBtn = new JButton("Start Match");
        JButton resetBtn = new JButton("Reset");

        add(scoreLabel);
        add(startBtn);
        add(resetBtn);
        add(scroll);

        // Event Handling (GUI + OOP interaction)
        startBtn.addActionListener(e -> {
            match.startMatch();
            commentary.setText("Match Started!\n");

            // Creating thread object
            updater = new ScoreUpdater(match, commentary);
            updater.start(); // starting thread
        });

        resetBtn.addActionListener(e -> {
            match.startMatch();
            commentary.setText("Match Reset!\n");
        });

        // Starting display thread
        new ScoreDisplay(match, scoreLabel).start();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new LiveScoreGUI(); // Object creation
    }
}