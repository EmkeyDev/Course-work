import java.sql.SQLOutput;
import java.util.*;

public class BudgetApp {
    // Account and balanced
    static HashMap<String, Integer> balanceByAccount = new HashMap<>();

    // Spending by category
    static HashMap<String, Integer> categorySpend = new HashMap<>();

    // Goal target amounts
    static HashMap<String, Integer> goalTarget = new HashMap<>();

    // Money saved toward goals
    static HashMap<String, Integer> goalSaved = new HashMap<>();

    // Locked accounts
    static HashSet<String> lockedAccounts = new HashSet<>();

    // Optional action history
    static ArrayList<String> ledger = new ArrayList<>();


    static void main() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("If you need help, type 'help'");
        // Timing experiment
        long start = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            categorySpend.put("cat" + i, i);
        }
        long end = System.nanoTime();
        System.out.println("[Timing] 10,000 HashMap puts: " + (end - start) / 1_000_000 + " ms");
        categorySpend.clear();

        while (true) {
            System.out.print("> ");
            String enter = scanner.nextLine();
            handleCommand(enter);
        }
    }

    static void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        String cmd = parts[0].toUpperCase(); // игнорируем регистр

        switch (cmd) {
            case "HELP":
                help();
                break;

            case "OPEN":
                if (parts.length < 2) {
                    System.out.println("Usage: OPEN <account>");
                } else {
                    openAccount(parts[1]);
                }
                break;

            case "DEPOSIT":
                if (parts.length < 3) {
                    System.out.println("Usage: DEPOSIT <account> <amount>");
                } else {
                    deposit(parts[1], parts[2]);
                }
                break;

            case "WITHDRAW":
                if (parts.length < 3) {
                    System.out.println("Usage: WITHDRAW <account> <amount>");
                } else {
                    withdraw(parts[1], parts[2]);
                }
                break;

            case "TRANSFER":
                if (parts.length < 4) {
                    System.out.println("Usage: TRANSFER <from> <to> <amount>");
                } else {
                    transfer(parts[1], parts[2], parts[3]);
                }
                break;

            case "BALANCE":
                if (parts.length < 2) {
                    System.out.println("Usage: BALANCE <account>");
                } else {
                    balance(parts[1]);
                }
                break;

            case "ACCOUNTS":
                accounts();
                break;

            case "SPEND":
                if (parts.length < 4) {
                    System.out.println("Usage: SPEND <account> <category> <amount>");
                } else {
                    spend(parts[1], parts[2], parts[3]);
                }
                break;

            case "CATEGORY":
                if (parts.length < 2) {
                    System.out.println("Usage: CATEGORY <category>");
                } else {
                    category(parts[1]);
                }
                break;

            case "TOP_CATEGORIES":
                if (parts.length < 2) {
                    System.out.println("Usage: TOP_CATEGORIES <k>");
                } else {
                    topCategories(parts[1]);
                }
                break;

            case "SET_GOAL":
                if (parts.length < 3) {
                    System.out.println("Usage: SET_GOAL <goal> <target>");
                } else {
                    setGoal(parts[1], parts[2]);
                }
                break;

            case "SAVE":
                if (parts.length < 4) {
                    System.out.println("Usage: SAVE <account> <goal> <amount>");
                } else {
                    save(parts[1], parts[2], parts[3]);
                }
                break;

            case "GOAL_STATUS":
                if (parts.length < 2) {
                    System.out.println("Usage: GOAL_STATUS <goal>");
                } else {
                    goalStatus(parts[1]);
                }
                break;

            case "GOALS":
                goals();
                break;

            case "LOCK":
                if (parts.length < 2) {
                    System.out.println("Usage: LOCK <account>");
                } else {
                    lock(parts[1]);
                }
                break;

            case "UNLOCK":
                if (parts.length < 2) {
                    System.out.println("Usage: UNLOCK <account>");
                } else {
                    unlock(parts[1]);
                }
                break;

            case "RESET":
                reset();
                break;

            case "LEDGER":
                ledger();
                break;

            case "EXIT":
                System.out.println("Exiting...");
                System.exit(0);
                break;

            default:
                System.out.println("Unknown command");
        }
    }

    static void help() {
        System.out.println("HELP — show all command");
        System.out.println("OPEN <account>");
        System.out.println("DEPOSIT <account> <amount>");
        System.out.println("WITHDRAW <account> <amount>");
        System.out.println("TRANSFER <from> <to> <amount>");
        System.out.println("BALANCE <account>");
        System.out.println("ACCOUNTS");
        System.out.println("SPEND <account> <category> <amount>");
        System.out.println("CATEGORY <category>");
        System.out.println("TOP_CATEGORIES <k>");
        System.out.println("SET_GOAL <goal> <target>");
        System.out.println("SAVE <account> <goal> <amount>");
        System.out.println("GOAL_STATUS <goal>");
        System.out.println("GOALS");
        System.out.println("LOCK <account>");
        System.out.println("UNLOCK <account>");
        System.out.println("RESET");
        System.out.println("LEDGER");
        System.out.println("EXIT");
    }

    static void openAccount(String account) {
        if (balanceByAccount.containsKey(account)) {
            System.out.println("Account exists");
        } else {
            balanceByAccount.put(account, 0);
            System.out.println("Account " + account + " created");
            ledger.add("OPEN " + account);
        }
    }

    static void deposit(String account, String amountStr) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        if (lockedAccounts.contains(account)) {
            System.out.println("Account locked");
            return;
            }
        try {
            int amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                System.out.println("Amount must be positive");
                return;
            }
            balanceByAccount.put(account, balanceByAccount.get(account) + amount);
            System.out.println(amount + " deposited to " + account);
            ledger.add("DEPOSIT " + account + " " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount");
        }
    }

    static void withdraw(String account, String amountStr) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        if (lockedAccounts.contains(account)) {
            System.out.println("Account locked");
            return;
        }
        try {
            int amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                System.out.println("Amount must be positive");
                return;
            }
            int balance = balanceByAccount.get(account);
            if (balance < amount) {
                System.out.println("Insufficient funds");
                return;
            }
            balanceByAccount.put(account, balance - amount);
            System.out.println(amount + " withdrawn from " + account);
            ledger.add("WITHDRAW " + account + " " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount");
        }
    }

    static void transfer(String from, String to, String amountStr) {
        if (!balanceByAccount.containsKey(from) || !balanceByAccount.containsKey(to)) {
            System.out.println("Account not found");
            return;
        }
        if (lockedAccounts.contains(from)) {
            System.out.println("Account locked");
            return;
        }
        try {
            int amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                System.out.println("Amount must be positive");
                return;
            }
            int fromBalance = balanceByAccount.get(from);
            if (fromBalance < amount) {
                System.out.println("Insufficient funds");
                return;
            }
            balanceByAccount.put(from, fromBalance - amount);
            balanceByAccount.put(to, balanceByAccount.get(to) + amount);
            System.out.println(amount + " transferred from " + from + " to " + to);
            ledger.add("TRANSFER " + from + " " + to + " " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount");
        }
    }

    static void balance(String account) {
        if (!balanceByAccount.containsKey(account)) { System.out.println("Account not found"); return; }
        System.out.println("Balance of " + account + " = " + balanceByAccount.get(account));
    }

    static void accounts() {
        if (balanceByAccount.isEmpty()) {
            System.out.println("No accounts");
            return;
        }
        for (String acc : balanceByAccount.keySet()) {
            System.out.println(acc + ": " + balanceByAccount.get(acc));
        }
    }

    static void spend(String account, String category, String amountStr) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        if (lockedAccounts.contains(account)) {
            System.out.println("Account locked");
            return;
        }
        try {
            int amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                System.out.println("Amount must be positive");
                return;
            }
            int balance = balanceByAccount.get(account);
            if (balance < amount) {
                System.out.println("Insufficient funds");
                return;
            }
            balanceByAccount.put(account, balance - amount);
            categorySpend.put(category, categorySpend.getOrDefault(category, 0) + amount);
            System.out.println(amount + " spent from " + account + " on " + category);
            ledger.add("SPEND " + account + " " + category + " " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount");
        }
    }

    static void category(String category) {
        int spent = categorySpend.getOrDefault(category, 0);
        System.out.println("Total spent in " + category + " = " + spent);
    }

    static void topCategories(String kStr) {
        try {
            int k = Integer.parseInt(kStr);
            if (k <= 0) return;
            List<Map.Entry<String, Integer>> list = new ArrayList<>(categorySpend.entrySet());
            // Bubble sort (O(m²))
            for (int i = 0; i < list.size(); i++) {
                for (int j = 0; j < list.size() - i - 1; j++) {
                    if (list.get(j).getValue() < list.get(j + 1).getValue()) {
                        Map.Entry<String, Integer> tmp = list.get(j);
                        list.set(j, list.get(j + 1));
                        list.set(j + 1, tmp);
                    }
                }
            }
            for (int i = 0; i < Math.min(k, list.size()); i++) {
                System.out.println((i + 1) + ") " + list.get(i).getKey() + ": " + list.get(i).getValue());
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number");
        }
    }

    static void setGoal(String goal, String targetStr) {
        try {
            int target = Integer.parseInt(targetStr);
            if (target <= 0) {
                System.out.println("Target must be positive");
                return;
            }
            goalTarget.put(goal, target);
            goalSaved.putIfAbsent(goal, 0);
            System.out.println("Goal " + goal + " set to " + target);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number");
        }
    }

    static void save(String account, String goal, String amountStr) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        if (lockedAccounts.contains(account)) {
            System.out.println("Account locked");
            return;
        }
        if (!goalTarget.containsKey(goal)) {
            goalTarget.put(goal, 0);
            goalSaved.put(goal, 0);
            System.out.println("Warning: Goal did not exist, created with target 0");
        }
        try {
            int amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                System.out.println("Amount must be positive");
                return;
            }
            int balance = balanceByAccount.get(account);
            if (balance < amount) {
                System.out.println("Insufficient funds");
                return;
            }
            balanceByAccount.put(account, balance - amount);
            goalSaved.put(goal, goalSaved.getOrDefault(goal, 0) + amount);
            System.out.println(amount + " saved from " + account + " to " + goal);
            ledger.add("SAVE " + account + " " + goal + " " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount");
        }
    }

    static void goalStatus(String goal) {
        if (!goalTarget.containsKey(goal)) {
            System.out.println("Goal not found");
            return;
        }
        int target = goalTarget.get(goal);
        int saved = goalSaved.getOrDefault(goal, 0);
        int progress = target == 0 ? 0 : Math.min(100, saved * 100 / target);
        System.out.println("Target=" + target + ", Saved=" + saved + ", Progress=" + progress + "%");
    }

    static void goals() {
        if (goalTarget.isEmpty()) {
            System.out.println("No goals");
            return;
        }
        for (String g : goalTarget.keySet()) {
            int saved = goalSaved.getOrDefault(g, 0);
            int target = goalTarget.get(g);
            System.out.println(g + ": Saved=" + saved + ", Target=" + target);
        }
    }

    static void lock(String account) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        lockedAccounts.add(account);
        System.out.println(account + " locked");
    }

    static void unlock(String account) {
        if (!balanceByAccount.containsKey(account)) {
            System.out.println("Account not found");
            return;
        }
        lockedAccounts.remove(account);
        System.out.println(account + " unlocked");
    }

    static void reset() {
        balanceByAccount.clear();
        categorySpend.clear();
        goalTarget.clear();
        goalSaved.clear();
        lockedAccounts.clear();
        ledger.clear();
        System.out.println("All data reset");
    }

    static void ledger() {
        if (ledger.isEmpty()) System.out.println("Ledger empty");
        else for (String entry : ledger) System.out.println(entry);
    }
}

