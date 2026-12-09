import java.io.*;
import java.util.*;

public class Main {

    static class Account {
        String number, name, pin;
        long balance;
        int wrongAttempts;   // 3 means the card is blocked
        Stack<String> history = new Stack<>();

        Account(String number, String name, String pin, long balance, int wrongAttempts) {
            this.number = number;
            this.name = name;
            this.pin = pin;
            this.balance = balance;
            this.wrongAttempts = wrongAttempts;
        }
    }

    static final String ACCOUNT_FILE = "accounts.txt";
    static final String HISTORY_FILE = "transactions.txt";
    static final int[] NOTES = {500, 200, 100};
    static final int MAX_ATTEMPTS = 3;
    static final int STATEMENT_SIZE = 5;
    static final long MAX_DEPOSIT = 100000;

    static Account[] accounts;
    static Queue<String> queue = new LinkedList<>();
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            loadData();
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load data: " + e.getMessage());
            return;
        }
        for (Account a : accounts) queue.add(a.number);

        while (true) {
            System.out.println("\n===== ATM MAIN MENU =====");
            System.out.println("1. Serve next customer");
            System.out.println("2. Add customer to queue");
            System.out.println("3. View queue");
            System.out.println("0. Exit");
            String choice = read("Choose: ");
            if (choice == null || choice.equals("0")) break;
            switch (choice) {
                case "1": serveNext(); saveData(); break;
                case "2": joinQueue(); break;
                case "3": showQueue(); break;
                default: System.out.println("Invalid option.");
            }
        }
        saveData();
        System.out.println("Data saved. Goodbye!");
    }

    // Returns null when input ends, so data can still be saved
    static String read(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    // Linear search by account number: O(n)
    static Account findAccount(String number) {
        for (Account a : accounts) {
            if (a.number.equalsIgnoreCase(number)) return a;
        }
        return null;
    }

    static void joinQueue() {
        String number = read("Account number: ");
        if (number == null) return;
        Account a = findAccount(number);
        if (a == null) System.out.println("Account not found.");
        else if (queue.contains(a.number)) System.out.println("Already in the queue.");
        else {
            queue.add(a.number);
            System.out.println(a.name + " added to the queue.");
        }
    }

    static void showQueue() {
        if (queue.isEmpty()) System.out.println("Queue is empty.");
        int position = 1;
        for (String number : queue) {
            System.out.println(position++ + ". " + findAccount(number).name + " (" + number + ")");
        }
    }

    static void serveNext() {
        String number = queue.poll();
        if (number == null) {
            System.out.println("No customers waiting.");
            return;
        }
        Account a = findAccount(number);
        System.out.println("Now serving: " + a.name + " (" + a.number + ")");
        if (login(a)) customerMenu(a);
    }

    static boolean login(Account a) {
        while (a.wrongAttempts < MAX_ATTEMPTS) {
            String pin = read("PIN: ");
            if (pin == null) return false;
            if (pin.equals(a.pin)) {
                a.wrongAttempts = 0;
                System.out.println("Login successful. Welcome, " + a.name + ".");
                showBalance(a);
                return true;
            }
            a.wrongAttempts++;
            System.out.println("Incorrect PIN. Attempts left: " + (MAX_ATTEMPTS - a.wrongAttempts));
        }
        System.out.println("Card is blocked. Please contact your bank.");
        return false;
    }

    static void customerMenu(Account a) {
        while (true) {
            System.out.println("\n1. Account details  2. Balance  3. Deposit");
            System.out.println("4. Withdraw  5. Mini statement  6. Logout");
            String choice = read("Choose: ");
            if (choice == null || choice.equals("6")) return;
            switch (choice) {
                case "1": System.out.println(a.number + " | " + a.name); break;
                case "2": showBalance(a); break;
                case "3": deposit(a); break;
                case "4": withdraw(a); break;
                case "5": miniStatement(a); break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    static void showBalance(Account a) {
        System.out.println("Balance: " + a.balance);
    }

    // Returns -1 for anything that is not a whole number
    static long readAmount() {
        String text = read("Amount: ");
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void deposit(Account a) {
        long amount = readAmount();
        if (amount <= 0 || amount % 100 != 0 || amount > MAX_DEPOSIT) {
            System.out.println("Enter a multiple of 100, up to " + MAX_DEPOSIT + ".");
            return;
        }
        a.balance += amount;
        a.history.push("Deposit " + amount + " | Balance " + a.balance);
        System.out.println("Deposit successful. Balance: " + a.balance);
    }

    static void withdraw(Account a) {
        long amount = readAmount();
        if (amount <= 0 || amount % 100 != 0) {
            System.out.println("Amount must be a positive multiple of 100.");
        } else if (amount > a.balance) {
            System.out.println("Insufficient balance.");
        } else {
            a.balance -= amount;
            a.history.push("Withdraw " + amount + " | Balance " + a.balance);
            System.out.println("Dispensed: " + dispense(amount));
            showBalance(a);
        }
    }

    // Greedy method: use as many of the largest note as possible first
    static String dispense(long amount) {
        StringJoiner result = new StringJoiner(", ");
        for (int note : NOTES) {
            long count = amount / note;
            if (count > 0) {
                result.add(note + " x " + count);
                amount %= note;
            }
        }
        return result.toString();
    }

    // Top of the stack is the latest transaction
    static void miniStatement(Account a) {
        if (a.history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        int shown = 0;
        for (int i = a.history.size() - 1; i >= 0 && shown < STATEMENT_SIZE; i--) {
            System.out.println(++shown + ". " + a.history.get(i));
        }
    }

    // accounts.txt line: number,name,pin,balance,wrongAttempts
    static void loadData() throws IOException {
        List<Account> list = new ArrayList<>();
        File file = new File(ACCOUNT_FILE);
        if (!file.exists()) {
            list.add(new Account("ACC101", "Riya", "1234", 5000, 0));
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] p = line.trim().split(",");
                    list.add(new Account(p[0], p[1], p[2], Long.parseLong(p[3]), Integer.parseInt(p[4])));
                }
            }
        }
        accounts = list.toArray(new Account[0]);

        File history = new File(HISTORY_FILE);
        if (!history.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(history))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 2);
                Account a = findAccount(p[0]);
                if (a != null && p.length == 2) a.history.push(p[1]);
            }
        }
    }

    static void saveData() {
        try (PrintWriter acc = new PrintWriter(ACCOUNT_FILE);
             PrintWriter his = new PrintWriter(HISTORY_FILE)) {
            for (Account a : accounts) {
                acc.println(a.number + "," + a.name + "," + a.pin + "," + a.balance + "," + a.wrongAttempts);
                for (String t : a.history) his.println(a.number + "," + t);
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
