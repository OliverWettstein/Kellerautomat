import java.util.Scanner;

public class Kellerautomat {

    // Stack
    static class Stack {
        private long[] data = new long[16];
        private int top = -1;

        void push(long v) {
            if (top + 1 >= data.length) {
                // Array verdoppeln wenn voll
                long[] neu = new long[data.length * 2];
                System.arraycopy(data, 0, neu, 0, data.length);
                data = neu;
            }
            data[++top] = v;
        }

        long pop()      { return data[top--]; }
        int  size()     { return top + 1; }
        boolean isEmpty() { return top == -1; }

        // Lesbare Darstellung von unten nach oben
        String inhalt() {
            if (isEmpty()) return "(leer)";
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i <= top; i++) {
                if (i > 0) sb.append(", ");
                sb.append(data[i]);
            }
            return sb.append("] <- top").toString();
        }
    }

    // Hauptberechnung
    static void berechne(String ausdruck, boolean stepModus) {
        Stack keller = new Stack();

        for (String token : ausdruck.trim().split("\\s+")) {
            if (token.isEmpty()) continue;

            if (token.length() == 1 && Character.isDigit(token.charAt(0))) {
                // Zahl auf den Keller legen
                long zahl = token.charAt(0) - '0';
                keller.push(zahl);
                schritt(stepModus, "Zahl " + zahl + "  =>  Keller: " + keller.inhalt());

            } else if (token.equals("+") || token.equals("*")) {
                // Zwei Operanden holen, verrechnen, Ergebnis ablegen
                if (keller.size() < 2) {
                    System.out.println("VERWORFEN: Zu wenige Operanden fuer '" + token + "'");
                    return;
                }
                long b = keller.pop(), a = keller.pop();
                long ergebnis = token.equals("+") ? a + b : a * b;
                keller.push(ergebnis);
                schritt(stepModus, a + " " + token + " " + b + " = " + ergebnis
                        + "  =>  Keller: " + keller.inhalt());

            } else {
                System.out.println("VERWORFEN: Ungueltiges Symbol '" + token + "'");
                return;
            }
        }

        // Akzeptiert genau dann, wenn am Ende ein Ergebnis auf dem Keller liegt
        if (keller.size() == 1)
            System.out.println("AKZEPTIERT  =>  Ergebnis: " + keller.pop());
        else
            System.out.println("VERWORFEN: " + keller.size() + " Elemente im Keller: " + keller.inhalt());
    }

    // Gibt Schritt-Info aus und wartet 1 Sekunde (nur im Step-Modus)
    static void schritt(boolean stepModus, String info) {
        if (!stepModus) return;
        System.out.println(info);
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // Einabedialog
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Kellerautomat  –  Umgekehrte Polnische Notation ===");
        System.out.println("Zahlen: 0-9  |  Operatoren: + *");
        System.out.println();
        System.out.print("Modus [s = Step / l = Lauf]: ");
        boolean stepModus = sc.nextLine().trim().equalsIgnoreCase("s");

        System.out.print("UPN-Ausdruck: ");
        berechne(sc.nextLine(), stepModus);

        sc.close();
    }
}
