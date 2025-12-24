import java.util.*;

/* ---------- Production ---------- */
class Production {
    String lhs;
    List<String> rhs;

    Production(String l, List<String> r) {
        lhs = l;
        rhs = r;
    }
}

/* ---------- LR(0) Item ---------- */
class Item {
    int p, dot;

    Item(int p, int d) {
        this.p = p;
        this.dot = d;
    }

    public boolean equals(Object o) {
        if (!(o instanceof Item)) return false;
        Item i = (Item) o;
        return p == i.p && dot == i.dot;
    }

    public int hashCode() {
        return Objects.hash(p, dot);
    }
}

/* ---------- MAIN CLASS ---------- */
public class SLRParser_Generic {

    static final String EPS = "@";

    static List<Production> grammar = new ArrayList<>();
    static Set<String> nonTerminals = new LinkedHashSet<>();
    static Set<String> terminals = new LinkedHashSet<>();

    static Map<String, Set<String>> FIRST = new HashMap<>();
    static Map<String, Set<String>> FOLLOW = new HashMap<>();

    static List<Set<Item>> states = new ArrayList<>();
    static Map<Integer, Map<String, Integer>> GOTO = new HashMap<>();
    static Map<Integer, Map<String, String>> ACTION = new HashMap<>();

    /* ---------- MAIN ---------- */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of productions: ");
        int n = Integer.parseInt(sc.nextLine());

        List<String> rules = new ArrayList<>();
        System.out.println("Enter grammar rules (use @ for epsilon):");

        while (rules.size() < n) {
            String line = sc.nextLine().replaceAll("\\s+", "");
            if (!line.contains("->")) {
                System.out.println("Invalid format. Use A->B");
                continue;
            }
            rules.add(line);
        }

        String start = rules.get(0).split("->")[0];
        grammar.add(new Production(start + "'", List.of(start))); // augmented

        for (String r : rules) {
            String[] parts = r.split("->");
            List<String> rhs = new ArrayList<>();
            if (parts[1].equals(EPS)) rhs.add(EPS);
            else for (char c : parts[1].toCharArray())
                rhs.add(String.valueOf(c));
            grammar.add(new Production(parts[0], rhs));
        }

        for (Production p : grammar) nonTerminals.add(p.lhs);
        for (Production p : grammar)
            for (String s : p.rhs)
                if (!s.equals(EPS) && !nonTerminals.contains(s))
                    terminals.add(s);
        terminals.add("$");

        computeFirst();
        computeFollow();
        buildLR0States();
        buildSLRTable();

        printGrammar();
        printFirstFollow();
        printStates();
        printSLRTable();

        while (true) {
            System.out.print("\nEnter input string to parse (type 'exit' to stop): ");
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;
            parseWithTrace(input);
        }
    }

    /* ---------- FIRST ---------- */
    static void computeFirst() {
        for (String nt : nonTerminals) FIRST.put(nt, new HashSet<>());
        boolean changed;
        do {
            changed = false;
            for (Production p : grammar) {
                boolean nullable = true;
                for (String s : p.rhs) {
                    if (terminals.contains(s)) {
                        changed |= FIRST.get(p.lhs).add(s);
                        nullable = false; break;
                    } else if (s.equals(EPS)) {
                        changed |= FIRST.get(p.lhs).add(EPS);
                        break;
                    } else {
                        for (String f : FIRST.get(s))
                            if (!f.equals(EPS))
                                changed |= FIRST.get(p.lhs).add(f);
                        if (!FIRST.get(s).contains(EPS)) {
                            nullable = false; break;
                        }
                    }
                }
                if (nullable) changed |= FIRST.get(p.lhs).add(EPS);
            }
        } while (changed);
    }

    /* ---------- FOLLOW ---------- */
    static void computeFollow() {
        for (String nt : nonTerminals) FOLLOW.put(nt, new HashSet<>());
        FOLLOW.get(grammar.get(0).lhs).add("$");

        boolean changed;
        do {
            changed = false;
            for (Production p : grammar) {
                for (int i = 0; i < p.rhs.size(); i++) {
                    String B = p.rhs.get(i);
                    if (!nonTerminals.contains(B)) continue;
                    boolean nullable = true;
                    for (int j = i + 1; j < p.rhs.size(); j++) {
                        String beta = p.rhs.get(j);
                        if (terminals.contains(beta)) {
                            changed |= FOLLOW.get(B).add(beta);
                            nullable = false; break;
                        } else {
                            for (String f : FIRST.get(beta))
                                if (!f.equals(EPS))
                                    changed |= FOLLOW.get(B).add(f);
                            if (!FIRST.get(beta).contains(EPS)) {
                                nullable = false; break;
                            }
                        }
                    }
                    if (nullable)
                        changed |= FOLLOW.get(B).addAll(FOLLOW.get(p.lhs));
                }
            }
        } while (changed);
    }

    /* ---------- CLOSURE & GOTO ---------- */
    static Set<Item> closure(Set<Item> I) {
        Set<Item> res = new LinkedHashSet<>(I);
        boolean changed;
        do {
            changed = false;
            for (Item it : new ArrayList<>(res)) {
                Production p = grammar.get(it.p);
                if (it.dot < p.rhs.size()) {
                    String B = p.rhs.get(it.dot);
                    if (nonTerminals.contains(B))
                        for (int i = 0; i < grammar.size(); i++)
                            if (grammar.get(i).lhs.equals(B))
                                changed |= res.add(new Item(i, 0));
                }
            }
        } while (changed);
        return res;
    }

    static Set<Item> go(Set<Item> I, String X) {
        Set<Item> J = new LinkedHashSet<>();
        for (Item it : I)
            if (it.dot < grammar.get(it.p).rhs.size()
                    && grammar.get(it.p).rhs.get(it.dot).equals(X))
                J.add(new Item(it.p, it.dot + 1));
        return closure(J);
    }

    /* ---------- LR(0) STATES ---------- */
    static void buildLR0States() {
        states.add(closure(Set.of(new Item(0, 0))));
        for (int i = 0; i < states.size(); i++) {
            Set<String> symbols = new LinkedHashSet<>();
            for (Item it : states.get(i))
                if (it.dot < grammar.get(it.p).rhs.size())
                    symbols.add(grammar.get(it.p).rhs.get(it.dot));
            for (String X : symbols) {
                Set<Item> J = go(states.get(i), X);
                if (!J.isEmpty()) {
                    int idx = states.indexOf(J);
                    if (idx == -1) {
                        states.add(J);
                        idx = states.size() - 1;
                    }
                    GOTO.computeIfAbsent(i, k -> new HashMap<>()).put(X, idx);
                }
            }
        }
    }

    /* ---------- SLR TABLE ---------- */
    static void buildSLRTable() {
        for (int i = 0; i < states.size(); i++) {
            ACTION.putIfAbsent(i, new HashMap<>());
            if (GOTO.containsKey(i))
                for (var e : GOTO.get(i).entrySet())
                    if (terminals.contains(e.getKey()))
                        ACTION.get(i).put(e.getKey(), "S" + e.getValue());
            for (Item it : states.get(i)) {
                Production p = grammar.get(it.p);
                if (it.dot == p.rhs.size()) {
                    if (p.lhs.equals(grammar.get(0).lhs))
                        ACTION.get(i).put("$", "acc");
                    else
                        for (String a : FOLLOW.get(p.lhs))
                            ACTION.get(i).putIfAbsent(a, "r" + it.p);
                }
            }
        }
    }

    /* ---------- PARSE WITH TRACE --------*/
    static void parseWithTrace(String userInput) {

    String parseInput = userInput + "$";   // full input with end marker
    Stack<Integer> stack = new Stack<>();
    stack.push(0);

    int idx = 0;
    int step = 0;

    System.out.println();
    System.out.printf("%-5s %-20s %-15s %-20s %-10s%n",
            "Step", "Stack", "Input", "Remaining Input", "Action");
    System.out.println("--------------------------------------------------------------------------");

    while (true) {

        int state = stack.peek();
        String lookahead = String.valueOf(parseInput.charAt(idx));

        // Consumed input INCLUDING $
        String consumed = "$" + userInput.substring(0, idx);

        // Remaining input INCLUDING $
        String remaining = parseInput.substring(idx);

        String action = ACTION.get(state).get(lookahead);

        // ERROR
        if (action == null) {
            System.out.printf("%-5d %-20s %-15s %-20s %-10s%n",
                    step, stack, consumed, remaining, "ERROR");
            System.out.println("\nInput REJECTED");
            return;
        }

        // Print step
        System.out.printf("%-5d %-20s %-15s %-20s %-10s%n",
                step++, stack, consumed, remaining, action);

        // ACCEPT
        if (action.equals("acc")) {
            System.out.println("\nInput ACCEPTED ");
            return;
        }

        // SHIFT
        if (action.startsWith("S")) {
            int nextState = Integer.parseInt(action.substring(1));
            stack.push(nextState);
            idx++;
        }

        // REDUCE
        else if (action.startsWith("r")) {
            int prodNo = Integer.parseInt(action.substring(1));
            Production p = grammar.get(prodNo);

            // Pop RHS symbols
            if (!p.rhs.get(0).equals(EPS)) {
                for (int i = 0; i < p.rhs.size(); i++)
                    stack.pop();
            }
            // Push GOTO state
           
            int top = stack.peek();                // top state (Integer)
            int gotoState = GOTO.get(top).get(p.lhs);
            stack.push(gotoState);

        }
    }
    
}

    /* ---------- OUTPUT ---------- */
    static void printGrammar() {
        System.out.println("\nGRAMMAR:");
        for (int i = 0; i < grammar.size(); i++)
            System.out.println("(" + i + ") " + grammar.get(i).lhs + " -> " + grammar.get(i).rhs);
    }

    static void printFirstFollow() {
        System.out.println("\nFIRST & FOLLOW:");
        for (String nt : nonTerminals)
            System.out.println(nt + " FIRST=" + FIRST.get(nt) + " FOLLOW=" + FOLLOW.get(nt));
    }

    static void printStates() {
        System.out.println("\nLR(0) STATES:");
        for (int i = 0; i < states.size(); i++) {
            System.out.println("I" + i + ":");
            for (Item it : states.get(i)) {
                Production p = grammar.get(it.p);
                System.out.print("  (" + it.p + ") " + p.lhs + " -> ");
                for (int j = 0; j < p.rhs.size(); j++) {
                    if (j == it.dot) System.out.print(". ");
                    System.out.print(p.rhs.get(j) + " ");
                }
                if (it.dot == p.rhs.size()) System.out.print(". ");
                System.out.println();
            }
        }
    }

    static void printSLRTable() {
        System.out.println("\nSLR PARSING TABLE:");
        System.out.print("State\t");
        for (String t : terminals) System.out.print(t + "\t");
        for (String nt : nonTerminals)
            if (!nt.equals(grammar.get(0).lhs)) System.out.print(nt + "\t");
        System.out.println();

        for (int i = 0; i < states.size(); i++) {
            System.out.print(i + "\t");
            for (String t : terminals)
                System.out.print(ACTION.get(i).getOrDefault(t, "-") + "\t");
            for (String nt : nonTerminals)
                if (!nt.equals(grammar.get(0).lhs)) {
                    Integer g = GOTO.getOrDefault(i, Map.of()).get(nt);
                    System.out.print((g == null ? "-" : g) + "\t");
                }
            System.out.println();
        }
    }
}
