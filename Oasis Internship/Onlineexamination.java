import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

// User class renamed to AppUser to avoid conflicts
class AppUser {
    String username;
    String password;

    public AppUser(String username, String password) {
        this.username = username;
        this.password = password;
    }
}

// Question class
class Question {
    String question;
    String[] options;
    int correctOption;

    public Question(String question, String[] options, int correctOption) {
        this.question = question;
        this.options = options;
        this.correctOption = correctOption;
    }
}

// Main Online Examination class
public class Onlineexamination {
    JFrame frame;
    CardLayout cardLayout;
    JPanel mainPanel;

    AppUser user = new AppUser("Sakshi", "pass1"); // Updated username
    int currentQuestionIndex = 0;
    int score = 0;
    int totalTime = 60; // seconds for timer

    Question[] questions = {
        new Question("What is Java?", new String[]{"Language", "OS", "Database", "IDE"}, 0),
        new Question("Which is a Java GUI library?", new String[]{"React", "Swing", "Django", "Flask"}, 1),
        new Question("JVM stands for?", new String[]{"Java Verified Method", "Java Variable Mode", "Java Virtual Machine", "None"}, 2),
        new Question("Which company developed Java?", new String[]{"Microsoft", "Sun Microsystems", "Oracle", "IBM"}, 1),
        new Question("Which keyword is used for inheritance in Java?", new String[]{"super", "extends", "implements", "inherits"}, 1),
        new Question("Which method is the entry point of a Java program?", new String[]{"start()", "main()", "init()", "run()"}, 1),
        new Question("Which of these is not a Java data type?", new String[]{"int", "float", "String", "char"}, 2),
        new Question("What is the size of int in Java?", new String[]{"8 bit", "16 bit", "32 bit", "64 bit"}, 2),
        new Question("Which exception is checked at compile time?", new String[]{"IOException", "ArithmeticException", "NullPointerException", "ArrayIndexOutOfBoundsException"}, 0),
        new Question("Which loop is guaranteed to execute at least once?", new String[]{"for", "while", "do-while", "foreach"}, 2)
    };

    ButtonGroup optionGroup;
    JRadioButton[] optionButtons;
    JLabel questionLabel;
    JLabel timerLabel;
    Timer timer;

    public Onlineexamination() {
        frame = new JFrame("Online Examination System");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(loginPanel(), "login");
        mainPanel.add(profilePanel(), "profile");
        mainPanel.add(examPanel(), "exam");
        mainPanel.add(resultPanel(), "result");

        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel loginPanel() {
        JPanel panel = new JPanel(null);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(150, 50, 100, 30);
        panel.add(lblUser);

        JTextField txtUser = new JTextField();
        txtUser.setBounds(250, 50, 150, 30);
        panel.add(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(150, 100, 100, 30);
        panel.add(lblPass);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(250, 100, 150, 30);
        panel.add(txtPass);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(250, 150, 100, 30);
        panel.add(btnLogin);

        btnLogin.addActionListener(e -> {
            String username = txtUser.getText();
            String password = new String(txtPass.getPassword());

            if (username.equals(user.username) && password.equals(user.password)) {
                cardLayout.show(mainPanel, "profile");
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid credentials!");
            }
        });

        return panel;
    }

    private JPanel profilePanel() {
        JPanel panel = new JPanel(null);

        JLabel lblWelcome = new JLabel("Welcome, " + user.username);
        lblWelcome.setBounds(200, 50, 200, 30);
        panel.add(lblWelcome);

        JButton btnUpdatePass = new JButton("Update Password");
        btnUpdatePass.setBounds(200, 100, 150, 30);
        panel.add(btnUpdatePass);

        btnUpdatePass.addActionListener(e -> {
            String newPass = JOptionPane.showInputDialog(frame, "Enter new password:");
            if (newPass != null && !newPass.isEmpty()) {
                user.password = newPass;
                JOptionPane.showMessageDialog(frame, "Password updated successfully!");
            }
        });

        JButton btnStartExam = new JButton("Start Exam");
        btnStartExam.setBounds(200, 150, 150, 30);
        panel.add(btnStartExam);

        btnStartExam.addActionListener(e -> {
            currentQuestionIndex = 0;
            score = 0;
            startTimer();
            loadQuestion();
            cardLayout.show(mainPanel, "exam");
        });

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(200, 200, 150, 30);
        panel.add(btnLogout);

        btnLogout.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        return panel;
    }

    private JPanel examPanel() {
        JPanel panel = new JPanel(null);

        questionLabel = new JLabel("Question");
        questionLabel.setBounds(50, 20, 500, 30);
        panel.add(questionLabel);

        optionGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton("Option " + (i + 1));
            optionButtons[i].setBounds(50, 70 + (i * 40), 500, 30);
            optionGroup.add(optionButtons[i]);
            panel.add(optionButtons[i]);
        }

        timerLabel = new JLabel("Time left: " + totalTime + "s");
        timerLabel.setBounds(400, 10, 150, 30);
        panel.add(timerLabel);

        JButton btnNext = new JButton("Next");
        btnNext.setBounds(250, 230, 100, 30);
        panel.add(btnNext);

        btnNext.addActionListener(e -> nextQuestion());

        return panel;
    }

    private JPanel resultPanel() {
        JPanel panel = new JPanel(null);
        JLabel lblResult = new JLabel();
        lblResult.setBounds(200, 150, 200, 30);
        panel.add(lblResult);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(200, 200, 150, 30);
        panel.add(btnLogout);

        btnLogout.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        panel.putClientProperty("resultLabel", lblResult);
        return panel;
    }

    private void loadQuestion() {
        if (currentQuestionIndex < questions.length) {
            Question q = questions[currentQuestionIndex];
            questionLabel.setText((currentQuestionIndex + 1) + ". " + q.question);
            for (int i = 0; i < q.options.length; i++) {
                optionButtons[i].setText(q.options[i]);
            }
            optionGroup.clearSelection();
        } else {
            showResult();
        }
    }

    private void nextQuestion() {
        Question q = questions[currentQuestionIndex];

        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isSelected() && i == q.correctOption) {
                score++;
            }
        }

        currentQuestionIndex++;
        loadQuestion();
    }

    private void startTimer() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            int timeLeft = totalTime;

            public void run() {
                timerLabel.setText("Time left: " + timeLeft + "s");
                timeLeft--;
                if (timeLeft < 0) {
                    timer.cancel();
                    JOptionPane.showMessageDialog(frame, "Time's up!");
                    showResult();
                }
            }
        }, 0, 1000);
    }

    private void showResult() {
        timer.cancel();
        JPanel resultPanel = (JPanel) mainPanel.getComponent(3);
        JLabel lblResult = (JLabel) resultPanel.getClientProperty("resultLabel");
        lblResult.setText("Your Score: " + score + " / " + questions.length);
        cardLayout.show(mainPanel, "result");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Onlineexamination::new);
    }
}
