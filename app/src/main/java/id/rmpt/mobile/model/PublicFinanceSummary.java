package id.rmpt.mobile.model;

/** Agregat transaksi keuangan yang ditandai publik, bukan saldo kas penuh. */
public class PublicFinanceSummary {
    public final double income;
    public final double expense;
    public final int transactionCount;
    public final String firstDate;
    public final String lastDate;

    public PublicFinanceSummary() {
        this(0, 0, 0, "", "");
    }

    public PublicFinanceSummary(double income, double expense, int transactionCount,
                                String firstDate, String lastDate) {
        this.income = income;
        this.expense = expense;
        this.transactionCount = transactionCount;
        this.firstDate = firstDate == null ? "" : firstDate;
        this.lastDate = lastDate == null ? "" : lastDate;
    }

    public double balance() {
        return income - expense;
    }

    public boolean isEmpty() {
        return transactionCount == 0;
    }
}
