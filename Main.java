import java.util.Scanner;

public class Main{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        // Genrating a random number between 1 and 100
        int mynumber = (int)(Math.random() * 100) + 1;
        int usernumber = 0;

        System.out.println("Welcome to the Number Guessing Game!");

        do {
            System.out.print("Guess a number between 1 and 100: ");
            usernumber = sc.nextInt();

            if (usernumber < mynumber) {
                System.out.println("Too low! Try again.");
            } else if (usernumber > mynumber) {
                System.out.println("Too high! Try again.");
            } else {
                System.out.println("Congratulations! You've guessed the correct number: " + mynumber);
            }
        } while (usernumber != mynumber);

        System.out.println("My number was: " + mynumber);

        System.out.println("Thank you for playing the Number Guessing Game!");
    }
}