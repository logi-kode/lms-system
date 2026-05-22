import java.util.*;

class Submission {
    String submissionID;
    String studentID;
    String assignmentID;
    long timestamp;
    String fileContent;

    public Submission(String submissionID, String studentID, String assignmentID, String fileContent) {
        this.submissionID = submissionID;
        this.studentID    = studentID;
        this.assignmentID = assignmentID;
        this.fileContent  = fileContent;
        this.timestamp    = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "[" + submissionID + "] Student: " + studentID
             + " | Assignment: " + assignmentID
             + " | Time: " + timestamp;
    }
}

// MODUL 1 – SUBMISSION 

class SubmissionEngine {

    // Queue: memproses submission sesuai urutan kedatangan (FIFO)
    private final Queue<Submission> submissionQueue = new LinkedList<>();

    // Stack: menyimpan riwayat submission untuk keperluan undo (LIFO)
    private final Deque<Submission> undoStack = new ArrayDeque<>();

    // HashMap: pencarian O(1) berdasarkan submissionID
    private final Map<String, Submission> submissionIndex = new HashMap<>();

    /**
     * Menambahkan submission baru ke sistem.
     * Time complexity: O(1) untuk enqueue dan HashMap put.
     */
    public void addSubmission(Submission s) {
        submissionQueue.offer(s); 
        undoStack.push(s);  
        submissionIndex.put(s.submissionID, s);
        System.out.println("Submission ditambahkan: " + s);
    }

    /**
     * Membatalkan submission terakhir yang dilakukan mahasiswa.
     * Time complexity: O(1) untuk stack pop dan HashMap remove.
     */
    public void undoSubmission() {
        if (undoStack.isEmpty()) {
            System.out.println("Tidak ada submission yang bisa di-undo.");
            return;
        }
        Submission last = undoStack.pop();
        submissionQueue.remove(last);
        submissionIndex.remove(last.submissionID);
        System.out.println("Submission di-undo: " + last);
    }

    /**
     * Memproses submission berikutnya dari queue (urutan FIFO).
     * Time complexity: O(1) untuk dequeue.
     */
    public void processSubmission() {
        if (submissionQueue.isEmpty()) {
            System.out.println("Queue kosong. Tidak ada submission untuk diproses.");
            return;
        }
        Submission s = submissionQueue.poll();
        System.out.println("Memproses submission: " + s);
    }

    /**
     * Mencari submission berdasarkan submissionID.
     * Time complexity: O(1) rata-rata untuk HashMap get.
     */
    public Submission searchSubmission(String submissionID) {
        Submission s = submissionIndex.get(submissionID);
        if (s == null) {
            System.out.println("Submission tidak ditemukan: " + submissionID);
        } else {
            System.out.println("Ditemukan: " + s);
        }
        return s;
    }

    public int queueSize()  { return submissionQueue.size(); }
    public int indexSize()  { return submissionIndex.size(); }
}

// MODUL 2 – AUTO-GRADING EXPRESSION EVALUATION

class ExpressionEvaluator {

    /**
     * Mengembalikan precedence suatu operator.
     */
    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        if (op == '^')              return 3;
        return 0;
    }

    /**
     * Mengkonversi ekspresi infix ke postfix menggunakan algoritma Shunting-Yard.
     * Mendukung operator: +, -, *, /, ^
     * Mendukung parentheses: ( )
     * Time complexity: O(n), n = panjang ekspresi.
     */
    public String infixToPostfix(String exp) {
        StringBuilder result = new StringBuilder();
        Deque<Character> stack = new ArrayDeque<>();

        for (int i = 0; i < exp.length(); i++) {
            char c = exp.charAt(i);

            // Lewati spasi
            if (c == ' ') continue;

            // Jika operand (huruf atau angka), langsung ke output
            if (Character.isLetterOrDigit(c)) {
                result.append(c).append(' ');
            }
            // Jika kurung buka, push ke stack
            else if (c == '(') {
                stack.push(c);
            }
            // Jika kurung tutup, pop hingga bertemu kurung buka
            else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    result.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty()) stack.pop(); // buang '('
            }
            // Jika operator
            else {
                while (!stack.isEmpty()
                        && stack.peek() != '('
                        && precedence(stack.peek()) >= precedence(c)) {
                    result.append(stack.pop()).append(' ');
                }
                stack.push(c);
            }
        }

        // Pop sisa operator di stack
        while (!stack.isEmpty()) {
            result.append(stack.pop()).append(' ');
        }

        return result.toString().trim();
    }

    /**
     * Mengevaluasi ekspresi postfix dan mengembalikan hasilnya.
     * Asumsi: token dipisahkan spasi, operand berupa angka integer.
     * Time complexity: O(n), n = jumlah token.
     */
    public double evaluatePostfix(String exp) {
        Deque<Double> stack = new ArrayDeque<>();
        String[] tokens = exp.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            // Cek apakah token adalah angka
            try {
                stack.push(Double.parseDouble(token));
            } catch (NumberFormatException e) {
                // Token adalah operator
                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                        "Ekspresi postfix tidak valid: operand tidak cukup.");
                }
                double b = stack.pop();
                double a = stack.pop();
                switch (token.charAt(0)) {
                    case '+': stack.push(a + b); break;
                    case '-': stack.push(a - b); break;
                    case '*': stack.push(a * b); break;
                    case '/':
                        if (b == 0) throw new ArithmeticException("Division by zero.");
                        stack.push(a / b);
                        break;
                    case '^': stack.push(Math.pow(a, b)); break;
                    default:
                        throw new IllegalArgumentException(
                            "Operator tidak dikenal: " + token);
                }
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Ekspresi postfix tidak valid.");
        }
        return stack.pop();
    }
}

public class LMSSystem {

    public static void main(String[] args) {

        System.out.println("MODUL 1: SUBMISSION ENGINE\n");

        SubmissionEngine engine = new SubmissionEngine();

        Submission s1 = new Submission("SUB-001", "STU-A", "ASGN-01", "jawaban1.pdf");
        Submission s2 = new Submission("SUB-002", "STU-B", "ASGN-01", "jawaban2.pdf");
        Submission s3 = new Submission("SUB-003", "STU-C", "ASGN-01", "jawaban3.pdf");

        engine.addSubmission(s1);
        engine.addSubmission(s2);
        engine.addSubmission(s3);

        System.out.println("\nUndo submission terakhir");
        engine.undoSubmission();

        System.out.println("\n-- Cari submission --");
        engine.searchSubmission("SUB-001");
        engine.searchSubmission("SUB-003");

        System.out.println("\nProses submission (FIFO)");
        engine.processSubmission();
        engine.processSubmission();
        engine.processSubmission(); // queue sudah kosong

        System.out.println("\nMODUL 2: EXPRESSION EVALUATION\n");

        ExpressionEvaluator evaluator = new ExpressionEvaluator();

        String infix1 = "A + B * C";
        String postfix1 = evaluator.infixToPostfix(infix1);
        System.out.println("Infix   : " + infix1);
        System.out.println("Postfix : " + postfix1);

        String infix2 = "( A + B ) * ( C - D )";
        String postfix2 = evaluator.infixToPostfix(infix2);
        System.out.println("\nInfix   : " + infix2);
        System.out.println("Postfix : " + postfix2);

        // Evaluasi dengan angka
        String infix3 = "3 + 4 * 2";
        String postfix3 = evaluator.infixToPostfix(infix3);
        double result  = evaluator.evaluatePostfix(postfix3);
        System.out.println("\nInfix   : " + infix3);
        System.out.println("Postfix : " + postfix3);
        System.out.println("Hasil   : " + result);

        String infix4 = "( 2 + 3 ) * ( 8 - 3 )";
        String postfix4 = evaluator.infixToPostfix(infix4);
        double result4  = evaluator.evaluatePostfix(postfix4);
        System.out.println("\nInfix   : " + infix4);
        System.out.println("Postfix : " + postfix4);
        System.out.println("Hasil   : " + result4);
    }
}