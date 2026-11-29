import static java.lang.System.out;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * A flashcard quiz that re-quizzes only the terms the user misses.
 *
 * @author Harshini Tammineedi
 * @version November 2026
 */
public class Main {

    /** Reads flashcards from a file into a list. */
    public static ArrayList<String> loadCards(String fileName) {
        ArrayList<String> cards = new ArrayList<>();
        try {
            Scanner file = new Scanner(new File(fileName));
            while (file.hasNextLine()) {
                String line = file.nextLine();
                // Skip blank lines so split() in quiz() never crashes on them.
                if (line.contains("|")) {
                    cards.add(line);
                }
            }
            file.close();
        } catch (FileNotFoundException e) {
            out.println("Could not find " + fileName);
        }
        return cards;
    }

    /** Quizzes the user on every card once and returns the cards they missed. */
    public static ArrayList<String> quiz(ArrayList<String> cards, Scanner keyboard) {
        ArrayList<String> missed = new ArrayList<>();
        int score = 0;
        for (String card : cards) {
            String[] parts = card.split("\\|");
            out.println();
            out.println("Term: " + parts[0].trim());
            out.print("Your answer: ");
            keyboard.nextLine();
            out.println("Definition: " + parts[1].trim());
            // Self-graded because a typed definition will almost never match word for word.
            out.print("Did you get it right? (y/n): ");
            if (keyboard.nextLine().equals("y")) {
                score++;
            } else {
                missed.add(card);
            }
        }
        out.println("Score: " + score + "/" + cards.size());
        return missed;
    }

    /** Saves the missed cards so they can be studied next session. */
    public static void saveMissed(ArrayList<String> missed) {
        try {
            PrintWriter writer = new PrintWriter("missed.txt");
            for (String card : missed) {
                writer.println(card);
            }
            writer.close();
        } catch (FileNotFoundException e) {
            out.println("Could not save missed terms.");
        }
    }

    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        ArrayList<String> cards = loadCards("terms.txt");
        // missed.txt uses the same format as terms.txt, so loadCards can read it too.
        if (new File("missed.txt").exists()) {
            ArrayList<String> weakCards = loadCards("missed.txt");
            // An empty file means last session was perfect, so there is nothing to offer.
            if (!weakCards.isEmpty()) {
                out.print("Study only the weak terms from last session? (y/n): ");
                if (keyboard.nextLine().equals("y")) {
                    cards = weakCards;
                }
            }
        }
        if (cards.isEmpty()) {
            out.println("No cards found. Add lines like: term | definition");
            return;
        }
        // quiz() returns the misses, so the same method runs both round one and the re-quiz.
        ArrayList<String> missed = quiz(cards, keyboard);
        if (missed.isEmpty()) {
            out.println("Perfect, nothing to review!");
        } else {
            out.println("Re-quizzing " + missed.size() + " missed terms...");
            missed = quiz(missed, keyboard);
        }
        saveMissed(missed);
    }
}