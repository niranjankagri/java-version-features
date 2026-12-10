// A compact source file (Java 25): no class declaration, an instance main method without
// "public static" or String[] args, and IO.println from java.lang. It uses Totals from the
// file next to it: the source launcher compiles other files of the program as needed (Java 22).
// Run: java DailyReport.java
void main() {
    var sales = java.util.List.of(4097, 660, 799);
    IO.println("Orders: " + sales.size());
    IO.println("Total: " + Totals.sum(sales));
}
