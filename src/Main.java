import java.util.*;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        String modesMessage = """
                Do you want to play against the computer?
                1 - Yes
                2 - No
                """;
        String roundsModeMessage = """
                How many rounds do you want to play?
                1 - One Round
                2 - Three Rounds
                """;

        String roleMessage = """
                Do you want to play with X or O?
                1 - X
                2 - O
                """;

        String playAgainMessage = """
                Do you want to play again?
                1 - Yes
                2 - No
                """;


        // for 3 round game
        int roundCounter = 0;
        int[] winTracker = {1, 1, 1}; // 1 is tie game


        int input;
        do {

            System.out.println("\nWelcome To Tic Tac Toe Game.");
            int userInput = takeIntInput(1, 2, modesMessage, scanner);
            boolean isSoloPlayerGame = setGameMode(userInput);

            userInput = takeIntInput(1, 2, roundsModeMessage, scanner);
            boolean is3RoundGame = setRoundMode(userInput);

            userInput = isSoloPlayerGame ? takeIntInput(1, 2, roleMessage, scanner) : 1;
            int userRole = setRole(userInput);


            //player 1(O) -> 0
            //player 2(X) -> -1
            int currentRole = -1; // X always start

            int position = 0;
            int[][] board = {
                    {1, 2, 3},
                    {4, 5, 6},
                    {7, 8, 9}
            };
            ArrayList<Integer> remainingPositions = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));


            while (true) {

                boolean isTileAvailable = false;
                if (isSoloPlayerGame && userRole != currentRole) { // computer turn
                    chooseRandomTile(currentRole, board, remainingPositions);
                    updateRemainingPositions(board, remainingPositions);
                } else {
                    do {

                        if (is3RoundGame) {
                            System.out.println("Round " + (roundCounter + 1) + " / 3");
                        }
                        printBoard(board);

                        try {

                            printRole(currentRole, "Enter a position to change: ");
                            position = scanner.nextInt();
                            isTileAvailable = isValidPosition(position, board);

                        } catch (InputMismatchException e) {
                            System.out.println("Please Enter a valid number. ");
                            scanner.nextLine();
                            continue;
                        } catch (ArrayIndexOutOfBoundsException e) {
                            System.out.println(e.getMessage());
                            continue;
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }

                        if (isTileAvailable) {
                            changeTile(currentRole, position, board);
                            updateRemainingPositions(board, remainingPositions);
                        } else {
                            System.out.println("This position is already taken.");
                        }
                    } while (!isTileAvailable);
                }

                if (is3RoundGame) {

                    if (isWinner(currentRole, board)) {
                        printBoard(board);
                        winTracker[roundCounter] = currentRole;
                        if (roundCounter == 2) {
                            end3RoundGame(winTracker);
                            break;
                        }
                        System.out.println(getRoleAsChar(currentRole) + " wins this round.");
                        roundCounter++;
                        board = resetBoard();
                        updateRemainingPositions(board, remainingPositions);
                    }
                    if (remainingPositions.isEmpty()) {
                        if (roundCounter == 2) {
                            end3RoundGame(winTracker);
                            break;
                        }
                        System.out.println("Tie Game!");
                        roundCounter++;
                        board = resetBoard();
                        updateRemainingPositions(board, remainingPositions);
                    }

                } else if (isWinner(currentRole, board)) {
                    printBoard(board);
                    System.out.println(getRoleAsChar(currentRole) + " Wins the game!");
                    break;
                } else if (remainingPositions.isEmpty()) {
                    System.out.println("Tie Game!");
                    break;
                }
                currentRole = changeRole(currentRole);


            }
            input = takeIntInput(1, 2, playAgainMessage, scanner);
        } while (input != 2);

    }

    private static boolean setGameMode(int userInput) {
        if (userInput == 1)
            return true;
        return false;
    }

    private static int setRole(int role) {
        if (role == 1)
            return -1;
        return 0;
    }

    private static boolean setRoundMode(int userInput) {
        return userInput == 1 ? false : true; // 1-one round, 2-three rounds
    }

    private static void end3RoundGame(int[] winTrack) {
        int winner = calculate3RoundsWinner(winTrack);
        if (winner != 1) {
            System.out.println(getRoleAsChar(winner) + " is the winner");
        } else {
            System.out.println("Draw Game");
        }
    }

    private static int calculate3RoundsWinner(int[] winTrack) {
        int round = 1;
        int xCounter = 0;// -1 -> X
        int oCounter = 0;// 0 -> O
        int drawCounter = 0;// 1 -> Draw
        for (int winRole : winTrack) {
            if (winRole == -1) {
                xCounter++;
            } else if (winRole == 0) {
                oCounter++;
            } else {
                drawCounter++;
            }
            if (winRole != 1)
                System.out.println(getRoleAsChar(winRole) + " Won round " + round);
            else
                System.out.println("Tie game round " + round);
            round++;
        }

        if (xCounter > oCounter && xCounter > drawCounter)
            return -1;
        else if (oCounter > xCounter && oCounter > drawCounter) {
            return 0;
        } else return 1;
    }

    private static int[][] resetBoard() {
        System.out.println("Resetting board...");

        return new int[][]{
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        };
    }


    private static int takeIntInput(int firstChoice, int secondChoice, String message, Scanner scanner) {
        int input = 0;
        while (input != firstChoice && input != secondChoice) {
            System.out.print(message);
            try {
                input = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Please Enter a valid number.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        }
        return input;

    }

    private static void chooseRandomTile(int role, int[][] board, ArrayList<Integer> remainingPositions) {
        Random random = new Random();
        int randomTile = remainingPositions.get(random.nextInt(remainingPositions.size()));
        changeTile(role, randomTile, board);
    }

    private static void printRole(int role, String message) {
        System.out.print(getRoleAsChar(role) + " " + message);
    }

    private static char getRoleAsChar(int role) {
        if (role == 0) {
            return 'O';
        }
        return 'X';
    }

    private static void updateRemainingPositions(int[][] board, ArrayList<Integer> remainingPositions) {
        remainingPositions.clear();
        for (int[] row : board) {
            for (int position : row) {
                if (position != -1 && position != 0)
                    remainingPositions.add(position);
            }
        }
    }

    private static boolean isWinner(int role, int[][] board) {
        /*
         *  will handle: X|X|X in all rows and X in all columns, and X|  along with the other side
         *                                     X                      |X|
         *                                     X                        |X
         *  */

        for (int i = 0; i < board.length; i++) {
            if (board[i][0] == role && board[i][1] == role && board[i][2] == role) // ex X|X|X
                return true;
            if (board[0][i] == role && board[1][i] == role && board[2][i] == role) // column
                return true;
        }
        if ((board[0][0] == role && board[1][1] == role && board[2][2] == role) ||  // X|
                (board[0][2] == role && board[1][1] == role && board[2][0] == role))//  |X|
            return true;                                                            //    |X

        return false;
    }


    public static boolean isValidPosition(int position, int[][] board) {
        if (position > 9 || position < 1)
            throw new ArrayIndexOutOfBoundsException("Please Enter a valid position from the board. ");

        for (int[] row : board) {
            for (int number : row) {
                if (position == number)
                    return true;
            }
        }
        return false;
    }

    public static void changeTile(int role, int position, int[][] board) {

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == position) {
                    board[i][j] = role;
                    break;
                }

            }

        }
    }

    public static int changeRole(int role) {
        if (role == -1)
            return 0;
        return -1;
    }

    public static void printBoard(int[][] board) {
        int counter = 1;
        for (int[] array : board) {
            for (int number : array) {


                if (number == 0) {
                    System.out.print(" O ");
                } else if (number == -1) {
                    System.out.print(" X ");
                } else {
                    System.out.print(" " + number + " ");
                }


                if (counter == 1 || counter == 2 || counter == 4 || counter == 5 || counter == 7 || counter == 8) {
                    System.out.print("|");
                }
                if (counter == 3 || counter == 6) {
                    System.out.println();
                    System.out.println("---+---+---");
                }
                counter++;
            }
        }
        System.out.println();
    }
}