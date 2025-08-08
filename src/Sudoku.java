import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Sudoku {

    class Tile extends JButton {
        int r, c;

        Tile(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    int boardwidth = 600, boardheight = 700;

    // All puzzles and their solutions
    String[][] easyPuzzle = {
        {
            "--74916-5", "2---6-3-9", "-----7-1-",
            "-586----4", "--3----9-", "--62--187",
            "9-4-7---2", "67-83----", "81--45---"
        },
        {
            "387491625", "241568379", "569327418",
            "758619234", "123784596", "496253187",
            "934176852", "675832941", "812945763"
        }
    };

    String[][] mediumPuzzle = {
        {
            "53--7----", "6--195---", "-98----6-",
            "8---6---3", "4--8-3--1", "7---2---6",
            "-6----28-", "---419--5", "----8--79"
        },
        {
            "534678912", "672195348", "198342567",
            "859761423", "426853791", "713924856",
            "961537284", "287419635", "345286179"
        }
    };

    String[][] hardPuzzle = {
        {
            "----7-1--", "8--3--2--", "-1-----8-",
            "--4---7--", "-9-----5-", "--3---6--",
            "-2-----3-", "--7--5--6", "--6-8----"
        },
        {
            "325678149", "864391275", "917245683",
            "654182793", "291763458", "783459621",
            "128576934", "437915826", "596834217"
        }
    };

    String[] puzzle;
    String[] solution;

    JFrame frame = new JFrame("Sudoku");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JPanel buttonsPanel = new JPanel();
    JPanel topPanel = new JPanel(new BorderLayout());

    JButton select = null;
    int error = 0;
    Tile[][] tiles = new Tile[9][9];

    Sudoku() {
        puzzle = easyPuzzle[0];
        solution = easyPuzzle[1];

        frame.setSize(boardwidth, boardheight);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Score/Errors Display
        textLabel.setFont(new Font("Arial", Font.BOLD, 30));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Sudoku: 0");
        textPanel.add(textLabel);

        // Difficulty + Restart Buttons
        JPanel controlPanel = new JPanel(new GridLayout(1, 4));
        String[] levels = {"Easy", "Medium", "Hard", "Restart"};
        for (String level : levels) {
            JButton btn = new JButton(level);
            btn.setFont(new Font("Arial", Font.BOLD, 16));
            controlPanel.add(btn);

            btn.addActionListener(e -> {
                if (level.equals("Easy")) {
                    puzzle = easyPuzzle[0];
                    solution = easyPuzzle[1];
                } else if (level.equals("Medium")) {
                    puzzle = mediumPuzzle[0];
                    solution = mediumPuzzle[1];
                } else if (level.equals("Hard")) {
                    puzzle = hardPuzzle[0];
                    solution = hardPuzzle[1];
                }
                error = 0;
                textLabel.setText("Sudoku: 0");
                resetBoard();
            });
        }

        JButton restartButton = (JButton) controlPanel.getComponent(3);
        restartButton.addActionListener(e -> {
            error = 0;
            textLabel.setText("Sudoku: 0");
            resetBoard();
        });

        topPanel.add(textPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.SOUTH);
        frame.add(topPanel, BorderLayout.NORTH);

        // Sudoku Board
        boardPanel.setLayout(new GridLayout(9, 9));
        setupTiles();
        frame.add(boardPanel, BorderLayout.CENTER);

        // Number Buttons
        buttonsPanel.setLayout(new GridLayout(1, 9));
        setupButtons();
        frame.add(buttonsPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    void setupTiles() {
        boardPanel.removeAll();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Tile tile = new Tile(r, c);
                tiles[r][c] = tile;
                char ch = puzzle[r].charAt(c);
                tile.setText(ch == '-' ? "" : String.valueOf(ch));
                tile.setFont(new Font("Arial", ch == '-' ? Font.PLAIN : Font.BOLD, 20));
                tile.setBackground(ch == '-' ? Color.WHITE : Color.LIGHT_GRAY);
                tile.setFocusable(false);

                // Borders for 3x3 boxes
                if ((r == 2 && c == 2) || (r == 2 && c == 5) || (r == 5 && c == 2) || (r == 5 && c == 5))
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 3, 3, Color.BLACK));
                else if (r == 2 || r == 5)
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 3, 1, Color.BLACK));
                else if (c == 2 || c == 5)
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 3, Color.BLACK));
                else
                    tile.setBorder(BorderFactory.createLineBorder(Color.BLACK));

                final int row = r, col = c;
                tile.addActionListener(e -> {
                    if (select != null && tile.getText().equals("")) {
                        String input = select.getText();
                        String correct = String.valueOf(solution[row].charAt(col));
                        if (input.equals(correct)) {
                            tile.setText(input);
                            checkCompletion();
                        } else {
                            error++;
                            textLabel.setText("Sudoku: " + error);
                        }
                    }
                });

                boardPanel.add(tile);
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    void setupButtons() {
        for (int i = 1; i <= 9; i++) {
            JButton button = new JButton(String.valueOf(i));
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.setBackground(Color.WHITE);
            button.setFocusable(false);
            buttonsPanel.add(button);

            button.addActionListener(e -> {
                if (select != null)
                    select.setBackground(Color.WHITE);
                select = button;
                select.setBackground(Color.LIGHT_GRAY);
            });
        }
    }

    void resetBoard() {
        setupTiles();
        select = null;
    }

    void checkCompletion() {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (!tiles[r][c].getText().equals(String.valueOf(solution[r].charAt(c))))
                    return;
        JOptionPane.showMessageDialog(frame, "Congratulations! Puzzle Completed with " + error + " errors.", "Completed", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        new Sudoku();
    }
}
