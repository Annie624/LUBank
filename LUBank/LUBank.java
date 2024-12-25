import java.util.Scanner;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class LUBank {
    // based from lecture video and pptCSE241-F24-L7.pdf:slides5.8
    static final String DB_URL = "jdbc:oracle:thin:@edgar1.cse.lehigh.edu:1521:cse241";

    public static void main(String[] args) {
        Connection conn = null;
        Scanner input = new Scanner(System.in);

        do {
            try {
                // Getting user inputer for user and password
                System.out.printf("\nEnter Oracle user id: ");
                String userid = input.nextLine();
                System.out.printf("Enter Oracle password for %s: ", userid);
                String passwd = input.nextLine();
                // Initialize connection to db
                conn = DriverManager.getConnection(DB_URL, userid, passwd);
                System.out.printf("Connected Successfully. \n");
                
                LUBankCLI(input, conn); input.close();

                conn.close(); System.out.printf("Connection Closed. \n\n");
            } catch(SQLException sqle) {
                System.out.printf("SQLException : %s \n", sqle);
            }
        } while(conn == null);        
    }

    public static void LUBankCLI(Scanner input, Connection conn) {
        try {    
            PreparedStatement pStmt; ResultSet rset;

            int option = -1;
            do {
                System.out.printf("\n"); 
                // Menu based from HW_2 of CSE017 
                System.out.printf("LUBank menu: \n");
                System.out.printf("\t1: Bank Manager \n");
                System.out.printf("\t2: New Customer \n");
                System.out.printf("\t3: Existing Customer \n");
                System.out.printf("\t4: Exit LUBank \n");
                System.out.printf("Select an operation [1 to 4]: "); 

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 4]. Try again. \n"); 
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1:
                        System.out.printf("BANK MANAGER INTERFACE: \n");
                        
                        managerCLI(input, conn);
                        break;
                    case 2:
                        System.out.printf("NEW CUSTOMER INTERFACE: \n");

                        newCustomerCLI(input, conn);
                        break;
                    case 3:
                        System.out.printf("CUSTOMER INTERFACE: \n\n");
                        
                        // Get max customer_id
                        pStmt = conn.prepareStatement("SELECT MAX(customer_id) FROM customer");
                        rset = pStmt.executeQuery();
                        String max_customer_id = " ";
                        if(rset.next()) {
                            max_customer_id = rset.getString(1);
                        }
                        
                        // Verify customer id exists
                        String customer_id = " ", customer_name = " ";
                        System.out.printf("Enter customer id [C0001 to %s] (EX: [C0002]): ", max_customer_id);
                        customer_id = input.nextLine().toUpperCase();

                        pStmt = conn.prepareStatement("SELECT * FROM customer WHERE customer_id = ?");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) {
                            System.out.printf("Customer Id '%s' doesn't exist in database. \n", customer_id); 
                            continue; 
                        }
                        customer_id = rset.getString("customer_id"); 
                        customer_name = rset.getString("customer_name"); 

                        customerCLI(input, conn, customer_id, customer_name);
                        break;
                    case 4:
                        System.out.printf("Goodbye! \n");
                        break;
                    default: // Validate interger is in range
                        System.out.printf("Invalid operation not in range [1 to 4]. Try again. \n"); 
                        break;
                }
            } while(option != 4);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }

    public static void managerCLI(Scanner input, Connection conn) {
        try {
            PreparedStatement pStmt; ResultSet rset;

            int option = -1;
            do {
                String customer_id = " ";
                
                String loan_id = " ", loan_type = " ", home_address = " ";
                double loan_int_rate = 0.00, loan_amount = 0.00, loan_monthly_pay = 0.00;
                
                String acct_no = " ", acct_type = " ";
                double balance = 0.00, min_bal = 0.00, int_rate = 0.00;
                
                String card_no = " ", card_type = " ", CVV = " "; java.sql.Date expire_date;
                
                String transaction_id = " ", transaction_type = " ";
                double transaction_amount = 0.00; java.sql.Date transaction_date;
                
                System.out.printf("\n"); 
                // Menu based from HW_2 of CSE017 
                System.out.printf("Bank manager menu: \n");
                System.out.printf("\t1: View total loans \n");
                System.out.printf("\t2: View total accounts \n");
                System.out.printf("\t3: View totals on a per-customer basis \n");
                System.out.printf("\t4: View transaction frequency and dollar volume \n");
                System.out.printf("\t5: Exit interface \n");
                System.out.printf("Select an operation [1 to 5]: ");

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 5]. Try again. \n");
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1:
                        System.out.printf("LOANS: \n\n");

                        // Get all secure_loan and attributes with customer_id  
                        pStmt = conn.prepareStatement("SELECT * FROM secure_loan s JOIN loan l ON s.loan_id = l.loan_id ORDER BY s.loan_id ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            // customer_id = rset.getString("customer_id");
                            loan_id = rset.getString("loan_id");
                            loan_type = "(secure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            home_address = rset.getString("home_address");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Amount: %.2f, Loan Monthly Pay: %.2f, Home Address: %s \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay, home_address);
                        }

                        // Get all unsecure_loan and attributes with customer_id 
                        pStmt = conn.prepareStatement("SELECT * FROM unsecure_loan s JOIN loan l ON s.loan_id = l.loan_id ORDER BY s.loan_id ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            // customer_id = rset.getString("customer_id");
                            loan_id = rset.getString("loan_id");
                            loan_type = "(unsecure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Amount: %.2f, Loan Monthly Pay: %.2f \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay);
                        }

                        // Gets number of loans and total amount
                        pStmt = conn.prepareStatement("SELECT COUNT(*) as total_loans, SUM(amount) as total_loan_amount FROM loan");
                        rset = pStmt.executeQuery();
                        if((rset.next())) {
                            int total_loans = rset.getInt("total_loans");
                            double total_loan_amount = rset.getDouble("total_loan_amount");
                            System.out.printf("Total Loans: %d, Total Loans Amount: $%.2f \n", total_loans, total_loan_amount);
                        }
                        break;
                    case 2:
                        System.out.printf("BANK ACCOUNTS: \n\n");

                        // Get all check_acct and attributes   
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no ORDER BY a.acct_no ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            // customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                        }
    
                        // Get all save_acct and attributes      
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no ORDER BY a.acct_no ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            // customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                        }

                        // Get all invest_acct and attributes     
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no ORDER BY a.acct_no ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            // customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                        }
                            
                        // Gets number of accounts and total balance
                        pStmt = conn.prepareStatement("SELECT COUNT(*) as total_accounts, SUM(balance) as total_acct_bal FROM bank_acct");
                        rset = pStmt.executeQuery();
                        if((rset.next())) {
                            int total_accounts = rset.getInt("total_accounts");
                            double total_acct_bal = rset.getDouble("total_acct_bal");
                            System.out.printf("Total Accounts: %d Total Accounts Balance: $%.2f \n", total_accounts, total_acct_bal);
                        }
                        break;
                    case 3:
                        System.out.printf("TOTALS PER CUSTOMER: \n\n");

                        // Displays all bank_acct attributes
                        pStmt = conn.prepareStatement("SELECT c.customer_id, c.customer_name, COUNT(DISTINCT t.loan_id) as total_loans, SUM(l.amount) as total_loan_amount, " 
                        + "COUNT(DISTINCT o.acct_no) as total_accounts, SUM(b.balance) as total_acct_bal "
                        + "FROM customer c " 
                        + "JOIN takes_on t on c.customer_id = t.customer_id "
                        + "JOIN owns o on c.customer_id = o.customer_id "
                        + "JOIN loan l on t.loan_id = l.loan_id "
                        + "JOIN bank_acct b on o.acct_no = b.acct_no "
                        + "GROUP BY c.customer_id, c.customer_name "
                        + "ORDER BY c.customer_id ASC ");
                        rset = pStmt.executeQuery();
                        while(rset.next()) {
                            customer_id = rset.getString("customer_id");
                            String customer_name = rset.getString("customer_name");
                            int total_loans = rset.getInt("total_loans");
                            double total_loan_amount = rset.getDouble("total_loan_amount");
                            int total_accounts = rset.getInt("total_accounts");
                            double total_acct_bal = rset.getDouble("total_acct_bal");

                            System.out.printf("Customer Id: %s, Customer Name: %s, Total Loans: %d, Total Loans Amount: $%.2f, Total Accounts: %d, Total Accounts Balance: $%.2f \n", customer_id, customer_name, total_loans, total_loan_amount, total_accounts, total_acct_bal);
                        }
                        break;
                    case 4:
                        System.out.printf("TRANSACTION FREQUENCY AND DOLLAR VOLUME: \n\n");

                        // Get all loan_transaction and attributes   
                        pStmt = conn.prepareStatement("SELECT * FROM loan_transaction t ORDER BY t.transaction_id ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            transaction_id = rset.getString("transaction_id");
                            transaction_type = "(loan transaction)";
                            transaction_amount = rset.getDouble("amount");
                            transaction_date = rset.getDate("transaction_date");
                            customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            loan_id = rset.getString("loan_id");
                            System.out.printf("Transaction Id: %s, Transaction Type: %s, Transaction Amount: %.2f, Transaction Date: %s, Customer Id: %s, Account Number: %s, Loan Id: %s \n", transaction_id, transaction_type, transaction_amount, transaction_date, customer_id, acct_no, loan_id);
                        }

                        // Get all bank_transaction and attributes   
                        pStmt = conn.prepareStatement("SELECT * FROM bank_transaction t ORDER BY t.transaction_id ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            transaction_id = rset.getString("transaction_id");
                            transaction_type = "(bank transaction)";
                            transaction_amount = rset.getDouble("amount");
                            transaction_date = rset.getDate("transaction_date");
                            customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            System.out.printf("Transaction Id: %s, Transaction Type: %s, Transaction Amount: %.2f, Transaction Date: %s, Customer Id: %s, Account Number: %s \n", transaction_id, transaction_type, transaction_amount, transaction_date, customer_id, acct_no);
                        }

                        // Get all card_transaction and attributes   
                        pStmt = conn.prepareStatement("SELECT * FROM card_transaction t ORDER BY t.transaction_id ASC");
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            transaction_id = rset.getString("transaction_id");
                            transaction_type = "(card transaction)";
                            transaction_amount = rset.getDouble("amount");
                            transaction_date = rset.getDate("transaction_date");
                            customer_id = rset.getString("customer_id");
                            acct_no = rset.getString("acct_no");
                            card_no = rset.getString("card_no");
                            System.out.printf("Transaction Id: %s, Transaction Type: %s, Transaction Amount: %.2f, Transaction Date: %s, Customer Id: %s, Account Number: %s, Card Number: %s \n", transaction_id, transaction_type, transaction_amount, transaction_date, customer_id, acct_no, card_no);
                        }
                        System.out.printf("\n");

                        // Per Day
                        pStmt = conn.prepareStatement( 
                            "SELECT EXTRACT(DAY FROM transaction_date) as day, transaction_date, COUNT(*) as transact_freq, SUM(amount) as total_volume " +
                            "FROM (SELECT transaction_id, amount, transaction_date FROM loan_transaction UNION SELECT transaction_id, amount, transaction_date FROM bank_transaction UNION SELECT transaction_id, amount, transaction_date FROM card_transaction) transactions " +
                            "GROUP BY EXTRACT(DAY FROM transaction_date), transaction_date " +
                            "ORDER BY transaction_date DESC ");
                        rset = pStmt.executeQuery();
                        while(rset.next()) {
                            String date = rset.getString("transaction_date");
                            int transact_freq = rset.getInt("transact_freq");
                            double total_volume = rset.getDouble("total_volume");
                            System.out.printf("Per Day - Day: %s, Transactions: %d, Total Volume: $%.2f \n", date, transact_freq, total_volume);
                        }
                        System.out.printf("\n");

                        // Per Month
                        pStmt = conn.prepareStatement( 
                            "SELECT EXTRACT(YEAR FROM transaction_date) as year, EXTRACT(MONTH FROM transaction_date) as month, COUNT(*) as transact_freq, SUM(amount) as total_volume " +
                            "FROM (SELECT transaction_id, amount, transaction_date FROM loan_transaction UNION SELECT transaction_id, amount, transaction_date FROM bank_transaction UNION SELECT transaction_id, amount, transaction_date FROM card_transaction) transactions " +
                            "GROUP BY EXTRACT(YEAR FROM transaction_date), EXTRACT(MONTH FROM transaction_date) " +
                            "ORDER BY year, month DESC ");
                        rset = pStmt.executeQuery();
                        while(rset.next()) {
                            String month = rset.getString("month");
                            String year = rset.getString("year");
                            int transact_freq = rset.getInt("transact_freq");
                            double total_volume = rset.getDouble("total_volume");
                            System.out.printf("Per Month - Month: %s/%s, Transactions: %d, Total Volume: $%.2f \n", month, year, transact_freq, total_volume);
                        }
                        System.out.printf("\n");

                        // Per Year
                        pStmt = conn.prepareStatement( 
                            "SELECT EXTRACT(YEAR FROM transaction_date) as year, COUNT(*) as transact_freq, SUM(amount) as total_volume " +
                            "FROM (SELECT transaction_id, amount, transaction_date FROM loan_transaction UNION SELECT transaction_id, amount, transaction_date FROM bank_transaction UNION SELECT transaction_id, amount, transaction_date FROM card_transaction) transactions " +
                            "GROUP BY EXTRACT(YEAR FROM transaction_date) " +
                            "ORDER BY year DESC ");
                        rset = pStmt.executeQuery();
                        while(rset.next()) {
                            String year = rset.getString("year");
                            int transact_freq = rset.getInt("transact_freq");
                            double total_volume = rset.getDouble("total_volume");
                            System.out.printf("Per Year - Year: %s, Transactions: %d, Total Volume: $%.2f \n", year, transact_freq, total_volume);
                        }
                        break;
                    case 5:
                        System.out.printf("Exiting interface. \n");
                        break;
                    default:
                        System.out.printf("Invalid operation not in range [1 to 5]. Try again. \n");
                        break;
                }
            } while(option != 5);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }

    public static void newCustomerCLI(Scanner input, Connection conn) {
        try {
            PreparedStatement pStmt; ResultSet rset;

            int option = -1;
            do {
                System.out.printf("\n"); 
                System.out.printf("New customer menu: \n");
                System.out.printf("\t1: Register new customer \n");
                System.out.printf("\t2: Exit interface \n");
                System.out.printf("Select an operation [1 to 2]: ");

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 2]. Try again. \n");
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1:
                        // Get customer_id
                        pStmt = conn.prepareStatement("SELECT MAX(customer_id) FROM customer");
                        rset = pStmt.executeQuery();
                        String customer_id = " ";
                        if(rset.next()) {
                            customer_id = rset.getString(1);
                        }
                        // If no customer_id exist, default value
                        if(customer_id == null) { 
                            customer_id = "C0001"; 
                        } 
                        else { // Otherwise increment id
                            String numPart = customer_id.substring(1); 
                            int num = Integer.parseInt(numPart); num++;
                            customer_id = "C" + String.format("%04d", num);
                        }
                        System.out.printf("Your new customer id: %s \n", customer_id);
                        System.out.printf("Enter customer name or type 'c' to cancel: ");
                        String customer_name = input.nextLine();

                        if(customer_name.equals("c")) { // cancel // !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!error check name length
                            System.out.printf("Cancel new customer registeration. \n");  
                            continue;
                        }
                        if(customer_name.length() > 40) {
                            System.out.printf("Invalid customer name. Please input name less than 40 letters. \n");  
                            continue;
                        }

                        // Insert new customer into the database
                        pStmt = conn.prepareStatement("INSERT INTO customer(customer_id, customer_name) VALUES (?, ?)");
                        pStmt.setString(1, customer_id);
                        pStmt.setString(2, customer_name);
                        rset = pStmt.executeQuery();
                        System.out.printf("Successfully registered customer '%s'! \n", customer_name);
                        break;
                    case 2:
                        System.out.printf("Exiting interface.\n");
                        break;
                    default:
                        System.out.printf("Invalid operation not in range [1 to 2]. Try again. \n");
                        break;
                }
            } while(option != 2);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }

    public static void customerCLI(Scanner input, Connection conn, String customer_id, String customer_name) {     
        try {
            PreparedStatement pStmt; ResultSet rset;

            int option = -1;
            do {
                System.out.printf("\n"); 
                System.out.printf("Customer Id: %s \n", customer_id);
                System.out.printf("Customer name: %s \n", customer_name);
                // Menu based from HW_2 of CSE017 
                System.out.printf("Customer menu: \n");
                System.out.printf("\t1: Account deposit/withdraw \n");
                System.out.printf("\t2: Purchase using a card \n");
                System.out.printf("\t3: Payment on a loan or credit card \n");
                System.out.printf("\t4: Exit interface \n");
                System.out.printf("Select an operation [1 to 4]: "); 

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 4]. Try again. \n");
                    continue; 
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1:
                        System.out.printf("DEPOSIT OR WITHDRAW INTERFACE: \n\n");

                        String acct_no = " ", acct_type = " ";
                        double balance = 0.00, min_bal = 0.00, int_rate = 0.00;
                        List<String> bank_accts = new ArrayList<>();

                        // Get all invest_acct and attributes     
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                            bank_accts.add(acct_no); 
                        }
                                
                        // Get all save_acct and attributes      
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                            bank_accts.add(acct_no); 
                        }

                        // Get all check_acct and attributes   
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                            bank_accts.add(acct_no); 
                        }

                        System.out.printf("Enter account number [BA0001 to BA0060] (EX: %s): ", bank_accts.toString());
                        acct_no = input.nextLine().toUpperCase();

                        // Verify acct_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM owns WHERE customer_id = ? and acct_no = ?");
                        pStmt.setString(1, customer_id);
                        pStmt.setString(2, acct_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) {
                            System.out.printf("Account number '%s' doesn't exist for customer id '%s'. \n", acct_no, customer_id); 
                            continue; 
                        }

                        accountCLI(input, conn, customer_id, acct_no);
                        break;
                    case 2:
                        System.out.printf("PURCHASE INTERFACE: \n");

                        purchaseCLI(input, conn, customer_id);
                        break;
                    case 3:
                        System.out.printf("PAYMENT INTERFACE: \n");

                        paymentCLI(input, conn, customer_id);
                        break;
                    case 4:
                        System.out.printf("Exiting interface \n");
                        break;
                    default: // Validate interger is in range
                        System.out.printf("Invalid operation not in range [1 to 4]. Try again. \n"); 
                        break;
                }
            } while(option != 4);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }


    public static void accountCLI(Scanner input, Connection conn, String customer_id, String acct_no) {
        try {
            PreparedStatement pStmt; ResultSet rset;

            String acct_type = " ";
            double balance = 0.00, int_rate = 0.00, min_bal = 0.00;
            double amount = 0.00; char choice = ' ';
            

            int option = -1;
            do {
                System.out.printf("\n");

                // Check if acct_no is invest_acct and get attributes
                pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                pStmt.setString(1, acct_no);
                rset = pStmt.executeQuery();
                if((rset.next())) { 
                    acct_no = rset.getString("acct_no");
                    acct_type = "(investing account)";
                    balance = rset.getDouble("balance");
                    int_rate = rset.getDouble("int_rate");
                    System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                }
                        
                // Check if acct_no is save_acct and get attributes
                pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                pStmt.setString(1, acct_no);
                rset = pStmt.executeQuery();
                if((rset.next())) { 
                    acct_no = rset.getString("acct_no");
                    acct_type = "(savings account)";
                    balance = rset.getDouble("balance");
                    min_bal = rset.getDouble("min_bal");
                    int_rate = rset.getDouble("int_rate");
                    System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                }

                // Check if acct_no is check_acct and get attributes
                pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                pStmt.setString(1, acct_no);
                rset = pStmt.executeQuery();
                if((rset.next())) { 
                    acct_no = rset.getString("acct_no");
                    acct_type = "(checking account)";
                    balance = rset.getDouble("balance");
                    System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                }
                
                System.out.printf("Customer Id: %s \n", customer_id);
                // Menu based from HW_2 of CSE017 
                System.out.printf("Account menu: \n");
                System.out.printf("\t1: Account deposit \n");
                System.out.printf("\t2: Account withdraw \n");
                System.out.printf("\t3: Exit interface \n");
                System.out.printf("Select an operation [1 to 3]: "); 

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 3]. Try again. \n"); 
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1:
                        System.out.printf("DEPOSIT \n\n");

                        // Validate double input for purchase amount
                        System.out.printf("Enter amount to deposit [0.00 to 10000.00] (EX: [100.00]): ");
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 
                        
                        System.out.printf("Customer Id '%s' would you like to continue the deposit of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 

                        if(choice == 'y') {
                            // If valid, update in database
                            if(amount >= 0 && amount <= 10000) {
                                // Update balance in bank_acct
                                balance += amount;
                                pStmt = conn.prepareStatement("UPDATE bank_acct SET balance = balance + ? WHERE acct_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance in account '%s' is '%.2f' \n", acct_no, balance);

                                // Get transaction_id
                                pStmt = conn.prepareStatement("SELECT MAX(transaction_id) FROM (SELECT transaction_id FROM loan_transaction UNION SELECT transaction_id FROM bank_transaction UNION SELECT transaction_id FROM card_transaction) transactions");
                                rset = pStmt.executeQuery();
                                String transaction_id = " ";
                                if(rset.next()) {
                                    transaction_id = rset.getString(1);
                                }
                                // If no transactions exist, default value
                                if(transaction_id == null) { 
                                    transaction_id = "T0001"; 
                                } 
                                else { // Otherwise increment id
                                    String numPart = transaction_id.substring(1); 
                                    int num = Integer.parseInt(numPart); num++;
                                    transaction_id = "T" + String.format("%04d", num);
                                }
                                java.sql.Date transaction_date = new java.sql.Date(System.currentTimeMillis()); // Current date

                                // Insert bank_transaction
                                pStmt = conn.prepareStatement("INSERT INTO bank_transaction(transaction_id, amount, transaction_date, customer_id, acct_no) VALUES (?, ?, ?, ?, ?)");
                                pStmt.setString(1, transaction_id);
                                pStmt.setDouble(2, amount);
                                pStmt.setDate(3, transaction_date);
                                pStmt.setString(4, customer_id);
                                pStmt.setString(5, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("Successful deposit transaction! \n");
                            } 
                            else {
                                System.out.printf("Please input an amount in range [0.00 to 10000.00]. \n");
                                continue;
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to account interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 2:
                        System.out.printf("WITHDRAW \n\n");
                        
                        System.out.printf("Enter amount to withdraw [0.00 to %.2f] (EX: [100.00]): ", balance);
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 

                        double penalty = 0.00;
                        if(min_bal != 0.00 && (balance-amount) < min_bal) { // If a saving account withdrawal takes it below the minimum balance, a penalty must be imposed. 
                            penalty += 10; // $10 penalty
                            System.out.printf("Saving account withdrawal takes balance below the minimum balance, will impose a $10 penalty. \n", acct_no, balance);
                        }

                        System.out.printf("Customer Id '%s' would you like to continue the withdrawal of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 
                        amount += penalty;
                        
                        if(choice == 'y') {
                            // If valid, update amount in database 
                            if(amount >= 0 && amount <= balance) {
                                balance -= amount;

                                // Update balance in bank_acct
                                pStmt = conn.prepareStatement("UPDATE bank_acct SET balance = balance - ? WHERE acct_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance in account '%s' is '%.2f' \n", acct_no, balance);

                                // Get transaction_id
                                pStmt = conn.prepareStatement("SELECT MAX(transaction_id) FROM (SELECT transaction_id FROM loan_transaction UNION SELECT transaction_id FROM bank_transaction UNION SELECT transaction_id FROM card_transaction) transactions");
                                rset = pStmt.executeQuery();
                                String transaction_id = " ";
                                if(rset.next()) {
                                    transaction_id = rset.getString(1);
                                }
                                // If no transactions exist, default value
                                if(transaction_id == null) { 
                                    transaction_id = "T0001"; 
                                } 
                                else { // Otherwise increment id
                                    String numPart = transaction_id.substring(1); 
                                    int num = Integer.parseInt(numPart); num++;
                                    transaction_id = "T" + String.format("%04d", num);
                                }
                                java.sql.Date transaction_date = new java.sql.Date(System.currentTimeMillis()); // Current date

                                // Insert bank_transaction
                                pStmt = conn.prepareStatement("INSERT INTO bank_transaction(transaction_id, amount, transaction_date, customer_id, acct_no) VALUES (?, ?, ?, ?, ?)");
                                pStmt.setString(1, transaction_id);
                                pStmt.setDouble(2, -amount);
                                pStmt.setDate(3, transaction_date);
                                pStmt.setString(4, customer_id);
                                pStmt.setString(5, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("Successful withdrawal transaction! \n");
                            } 
                            else {
                                System.out.printf("Please input an amount in range [0.00 to %.2f]. \n", balance);
                                continue;
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to account interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 3:
                        System.out.printf("Exiting interface \n");
                        break;
                    default: // Validate integer is in range
                        System.out.printf("Invalid operation not in range [1 to 3]. Try again. \n"); 
                        break;
                }
            
            } while(option != 3);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }

    public static void purchaseCLI(Scanner input, Connection conn, String customer_id) {
        try {
            PreparedStatement pStmt; ResultSet rset;

            int option = -1;
            do {
                double amount = 0.00; char choice = ' ';
                String card_no = " ", card_type = " ", CVV = " "; java.sql.Date expire_date;

                System.out.printf("\n"); 
                System.out.printf("Customer Id: %s \n", customer_id);
                // Menu based from HW_2 of CSE017 
                System.out.printf("Purchase menu: \n");
                System.out.printf("\t1: Purchase with debit card\n");
                System.out.printf("\t2: Purchase with credit card\n");
                System.out.printf("\t3: Exit interface \n");
                System.out.printf("Select an operation [1 to 3]: "); 

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 3]. Try again. \n"); 
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1: 
                        System.out.printf("DEBIT CARD PURCHASE \n\n");

                        String pin = " ", acct_no = " "; double balance = 0.00;             
                        List<String> debit_cards = new ArrayList<>();
                
                        // Get all debit_card and attributes with customer_id
                        pStmt = conn.prepareStatement("SELECT * FROM debit_card p JOIN card c ON p.card_no = c.card_no JOIN check_acct a ON p.acct_no = a.acct_no JOIN bank_acct b ON a.acct_no = b.acct_no WHERE c.customer_id = ? ORDER BY p.card_no ASC");
                        pStmt.setString(1, customer_id); 
                        rset = pStmt.executeQuery();
                        while((rset.next())) {
                            card_no = rset.getString("card_no");
                            card_type = "(debit card)";
                            CVV = rset.getString("CVV");
                            expire_date = rset.getDate("expire_date");
                            pin = rset.getString("pin");
                            acct_no = rset.getString("acct_no");
                            balance = rset.getDouble("balance");
                            System.out.printf("Card Number: %s, Card Type: %s, CVV: %s, Expiration Date: %s, PIN: %s, Checking Account Number: %s, Balance: %.2f \n", card_no, card_type, CVV, expire_date.toString(), pin, acct_no, balance);
                            debit_cards.add(card_no); 
                        }

                        System.out.printf("Enter debit card number for purchase (EX: %s): ", debit_cards.toString());
                        card_no = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify card_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM debit_card p JOIN card c ON p.card_no = c.card_no JOIN check_acct a ON p.acct_no = a.acct_no JOIN bank_acct b ON a.acct_no = b.acct_no WHERE c.customer_id = ? and c.card_no = ?");
                        pStmt.setString(1, customer_id); 
                        pStmt.setString(2, card_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) { 
                            System.out.printf("Debit card number '%s' doesn't exist for customer id '%s'. \n", card_no, customer_id); 
                            continue; 
                        }
 
                        card_no = rset.getString("card_no");
                        card_type = "(debit card)";
                        CVV = rset.getString("CVV");
                        expire_date = rset.getDate("expire_date");
                        pin = rset.getString("pin");
                        acct_no = rset.getString("acct_no");
                        balance = rset.getDouble("balance");
                        
                        // Validate double input for purchase amount
                        System.out.printf("Enter cost amount of purchase (EX: [100.00]): ");
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 

                        System.out.printf("Card Number: %s, Card Type: %s, CVV: %s, Expiration Date: %s, PIN: %s, \nChecking Account Number: %s, Balance: %.2f \n", card_no, card_type, CVV, expire_date.toString(), pin, acct_no, balance);
                        System.out.printf("Customer Id '%s' would you like to continue the purchase amount of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 

                        if(choice == 'y') {
                            // If valid, update in database
                            if(balance >= amount) {
                                // Update balance in bank_acct
                                balance -= amount;
                                pStmt = conn.prepareStatement("UPDATE bank_acct SET balance = balance - ? WHERE acct_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance for debit card '%s' is '%.2f' \n", card_no, balance);

                                // Get transaction_id
                                pStmt = conn.prepareStatement("SELECT MAX(transaction_id) FROM (SELECT transaction_id FROM loan_transaction UNION SELECT transaction_id FROM bank_transaction UNION SELECT transaction_id FROM card_transaction) transactions");
                                rset = pStmt.executeQuery();
                                String transaction_id = " ";
                                if(rset.next()) {
                                    transaction_id = rset.getString(1);
                                }
                                // If no transactions exist, default value
                                if(transaction_id == null) { 
                                    transaction_id = "T0001"; 
                                } 
                                else { // Otherwise increment id
                                    String numPart = transaction_id.substring(1); 
                                    int num = Integer.parseInt(numPart); num++;
                                    transaction_id = "T" + String.format("%04d", num);
                                }
                                java.sql.Date transaction_date = new java.sql.Date(System.currentTimeMillis()); // Current date

                                // Insert card_transaction
                                pStmt = conn.prepareStatement("INSERT INTO card_transaction(transaction_id, amount, transaction_date, customer_id, acct_no, card_no) VALUES (?, ?, ?, ?, ?, ?)");
                                pStmt.setString(1, transaction_id);
                                pStmt.setDouble(2, -amount);
                                pStmt.setDate(3, transaction_date);
                                pStmt.setString(4, customer_id);
                                pStmt.setString(5, acct_no);
                                pStmt.setString(6, card_no);
                                pStmt.executeUpdate();
                                System.out.printf("Successful debit card transaction! \n");
                            } 
                            else {
                                System.out.printf("Purchase declined. Insufficient funds in checking account. \n");
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to purchase interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 2: 
                        System.out.printf("CREDIT CARD PURCHASE \n");

                        double credit_int_rate = 0.00, credit_lim = 0.00, min_pay = 0.00, bal_due = 0.00; 
                        List<String> credit_cards = new ArrayList<>(); 

                        // Get all credit_card and attributes with customer_id
                        pStmt = conn.prepareStatement("SELECT * FROM credit_card p JOIN card c ON p.card_no = c.card_no WHERE c.customer_id = ? ORDER BY p.card_no ASC");
                        pStmt.setString(1, customer_id); 
                        rset = pStmt.executeQuery();
                        while((rset.next())) {
                            card_no = rset.getString("card_no");
                            card_type = "(credit card)";
                            CVV = rset.getString("CVV");
                            expire_date = rset.getDate("expire_date");
                            credit_int_rate = rset.getDouble("int_rate");
                            credit_lim = rset.getDouble("credit_lim");
                            min_pay = rset.getDouble("min_pay");
                            bal_due = rset.getDouble("bal_due");
                            System.out.printf("Card Number: %s, Card Type: %s, CVV: %s, Expiration Date: %s, Credit Card Interest Rate: %.2f, Credit Limit: %.2f, Minimum Payment: %.2f, Balance Due: %.2f \n", card_no, card_type, CVV, expire_date.toString(), credit_int_rate, credit_lim, min_pay, bal_due);
                            credit_cards.add(card_no); 
                        }

                        System.out.printf("Enter credit card number for purchase (EX: %s): ", credit_cards.toString());
                        card_no = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify card_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM credit_card p JOIN card c ON p.card_no = c.card_no WHERE c.customer_id = ? and c.card_no = ?");
                        pStmt.setString(1, customer_id); 
                        pStmt.setString(2, card_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) { 
                            System.out.printf("Credit card number '%s' doesn't exist for customer id '%s'. \n", card_no, customer_id); 
                            continue; 
                        }

                        // Validate double input for purchase amount
                        System.out.printf("Enter cost amount of purchase (EX: [100.00]): ");
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 
                        
                        card_no = rset.getString("card_no");
                        card_type = "(credit card)";
                        CVV = rset.getString("CVV");
                        expire_date = rset.getDate("expire_date");
                        credit_int_rate = rset.getDouble("int_rate");
                        credit_lim = rset.getDouble("credit_lim");
                        min_pay = rset.getDouble("min_pay");
                        bal_due = rset.getDouble("bal_due");

                        System.out.printf("Card Number: %s, Card Type: %s, CVV: %s, Expiration Date: %s, Credit Card Interest Rate: %.2f, Minimum Payment: %.2f, \nCredit Limit: %.2f, Balance Due: %.2f \n", card_no, card_type, CVV, expire_date.toString(), credit_int_rate, min_pay, credit_lim, bal_due);
                        System.out.printf("Customer Id '%s' would you like to continue the purchase amount of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 

                        if(choice == 'y') {
                            // If valid, update in database
                            bal_due += amount;
                            if(credit_lim >= bal_due) {
                                // Update bal_due in credit_card
                                pStmt = conn.prepareStatement("UPDATE credit_card SET bal_due = bal_due + ? WHERE card_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, card_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance due for credit card '%s' is '%.2f' \n", card_no, bal_due);
                            }
                            else {
                                System.out.printf("Purchase declined. Outstanding balance exceeded the credit limit '%.2f' \n", credit_lim);
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to purchase interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 3:
                        System.out.printf("Exiting interface \n");
                        break;
                    default: // Validate integer is in range
                        System.out.printf("Invalid operation not in range [1 to 3]. Try again. \n"); 
                        break;
                }
            } while(option != 3);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }

    public static void paymentCLI(Scanner input, Connection conn, String customer_id) {
        try {
            PreparedStatement pStmt; ResultSet rset;
            
            int option = -1;
            do {
                String acct_no = " ", acct_type = " ";
                double balance = 0.00, int_rate = 0.00, min_bal = 0.00;
                List<String> bank_accts = new ArrayList<>();
                double amount = 0.00; char choice = ' ';

                System.out.printf("\n"); 
                System.out.printf("Customer Id: %s \n", customer_id);
                // Menu based from HW_2 of CSE017 
                System.out.printf("Payment menu: \n");
                System.out.printf("\t1: Payment on a loan \n");
                System.out.printf("\t2: Payment on a credit card \n");
                System.out.printf("\t3: Exit interface \n");
                System.out.printf("Select an operation [1 to 3]: "); 

                if(!input.hasNextInt()) { // Validate integer input
                    input.next();
                    System.out.printf("Invalid operation not an integer [1 to 3]. Try again. \n"); 
                    continue;
                }
                option = input.nextInt(); input.nextLine(); System.out.printf("\n"); 
                // Options
                switch((option)) {
                    case 1: 
                        System.out.printf("LOAN PAYMENT \n\n");
              
                        String loan_id = " ", loan_type = " ", home_address = " ";
                        double loan_int_rate = 0.00, loan_amount = 0.00, loan_monthly_pay = 0.00;
                        List<String> loans = new ArrayList<>();

                        // Get all secure_loan and attributes with customer_id  
                        pStmt = conn.prepareStatement("SELECT * FROM secure_loan s JOIN loan l ON s.loan_id = l.loan_id JOIN takes_on t ON l.loan_id = t.loan_id WHERE t.customer_id = ? ORDER BY s.loan_id ASC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            loan_id = rset.getString("loan_id");
                            loan_type = "(secure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            home_address = rset.getString("home_address");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Amount: %.2f, Loan Monthly Pay: %.2f, Home Address: %s \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay, home_address);
                            loans.add(loan_id); 
                        }

                        // Get all unsecure_loan and attributes with customer_id 
                        pStmt = conn.prepareStatement("SELECT * FROM unsecure_loan s JOIN loan l ON s.loan_id = l.loan_id JOIN takes_on t ON l.loan_id = t.loan_id WHERE t.customer_id = ? ORDER BY s.loan_id ASC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            loan_id = rset.getString("loan_id");
                            loan_type = "(unsecure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Amount: %.2f, Loan Monthly Pay: %.2f \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay);
                            loans.add(loan_id); 
                        }
                        
                        System.out.printf("Enter loan id for payment (%s): ", loans.toString());
                        loan_id = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify loan_id belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM takes_on WHERE customer_id = ? and loan_id = ?");
                        pStmt.setString(1, customer_id); 
                        pStmt.setString(2, loan_id);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) { 
                            System.out.printf("Loan id '%s' doesn't exist for customer id '%s'. \n", loan_id, customer_id); 
                            continue; 
                        }

                        // Get all invest_acct and attributes with customer_id    
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                            bank_accts.add(acct_no); 
                        }
                                
                        // Get all save_acct and attributes with customer_id     
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                            bank_accts.add(acct_no); 
                        }

                        // Get all check_acct and attributes with customer_id  
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                            bank_accts.add(acct_no); 
                        }
                        
                        System.out.printf("Enter account number (EX: %s): ", bank_accts.toString());
                        acct_no = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify acct_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM owns WHERE customer_id = ? and acct_no = ?");
                        pStmt.setString(1, customer_id);
                        pStmt.setString(2, acct_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) {
                            System.out.printf("Account number '%s' doesn't exist for customer id '%s'. \n", acct_no, customer_id); 
                            continue; 
                        }

                        // Validate double input for payment amount
                        System.out.printf("Enter amount for loan payment (EX: [100.00]): ");
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 
                        
                        // Check if loan_id is secure_loan and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM secure_loan s JOIN loan l ON s.loan_id = l.loan_id JOIN takes_on t ON l.loan_id = t.loan_id WHERE s.loan_id = ?");
                        pStmt.setString(1, loan_id);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            loan_id = rset.getString("loan_id");
                            loan_type = "(secure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            home_address = rset.getString("home_address");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Amount: %.2f, Loan Monthly Pay: %.2f, Home Address: %s \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay, home_address);
                        }

                        // Check if loan_id is unsecure_loan and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM unsecure_loan s JOIN loan l ON s.loan_id = l.loan_id JOIN takes_on t ON l.loan_id = t.loan_id WHERE s.loan_id = ?");
                        pStmt.setString(1, loan_id);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            loan_id = rset.getString("loan_id");
                            loan_type = "(unsecure loan)";
                            loan_int_rate = rset.getDouble("int_rate");
                            loan_amount = rset.getDouble("amount");
                            loan_monthly_pay = rset.getDouble("monthly_pay");
                            System.out.printf("Loan Id: %s, Loan Type: %s, Loan Interest Rate: %.2f, Loan Monthly Pay: %.2f, \nLoan Amount: %.2f \n", loan_id, loan_type, loan_int_rate, loan_amount, loan_monthly_pay);
                        }

                        // Check if acct_no is invest_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Interest Rate: %.2f, Account Balance: %.2f \n", acct_no, acct_type, balance, int_rate);
                        }
                                
                        // Check if acct_no is save_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s , Interest Rate: %.2f \nAccount Balance: %.2f, Minimum Balance: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                        }

                        // Check if acct_no is check_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                        }

                        System.out.printf("Customer Id '%s' would you like to continue the loan payment of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 

                        if(choice == 'y') {
                            // If valid, update in database
                            if(balance >= amount && loan_amount >= amount) {
                                // Update loan_amount in loan
                                loan_amount -= amount;
                                pStmt = conn.prepareStatement("UPDATE loan SET amount = amount - ? WHERE loan_id = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, loan_id);
                                pStmt.executeUpdate();
                                System.out.printf("New amount for loan id '%s' is '%.2f' \n", loan_id, loan_amount);

                                // Update balance in bank_acct
                                balance -= amount;
                                pStmt = conn.prepareStatement("UPDATE bank_acct SET balance = balance - ? WHERE acct_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance for bank account '%s' is '%.2f' \n", acct_no, balance);

                                // Get transaction_id
                                pStmt = conn.prepareStatement("SELECT MAX(transaction_id) FROM (SELECT transaction_id FROM loan_transaction UNION SELECT transaction_id FROM bank_transaction UNION SELECT transaction_id FROM card_transaction) transactions");
                                rset = pStmt.executeQuery();
                                String transaction_id = " ";
                                if(rset.next()) {
                                    transaction_id = rset.getString(1);
                                }
                                // If no transactions exist, default value
                                if(transaction_id == null) { 
                                    transaction_id = "T0001"; 
                                } 
                                else { // Otherwise increment id
                                    String numPart = transaction_id.substring(1); 
                                    int num = Integer.parseInt(numPart); num++;
                                    transaction_id = "T" + String.format("%04d", num);
                                }
                                java.sql.Date transaction_date = new java.sql.Date(System.currentTimeMillis()); // Current date

                                // Insert loan_transaction
                                pStmt = conn.prepareStatement("INSERT INTO loan_transaction(transaction_id, amount, transaction_date, customer_id, acct_no, loan_id) VALUES (?, ?, ?, ?, ?, ?)");
                                pStmt.setString(1, transaction_id);
                                pStmt.setDouble(2, -amount);
                                pStmt.setDate(3, transaction_date);
                                pStmt.setString(4, customer_id);
                                pStmt.setString(5, acct_no);
                                pStmt.setString(6, loan_id);
                                pStmt.executeUpdate();
                                System.out.printf("Successful loan transaction! \n");
                            }
                            else if(loan_amount < amount){
                                System.out.printf("Payment declined. Overpaying loan. \n");
                            } 
                            else {
                                System.out.printf("Payment declined. Insufficient funds in bank account. \n");
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to payment interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 2: 
                        System.out.printf("CREDIT CARD PAYMENT \n\n");

                        String card_no = " ", card_type = " ", CVV = " "; java.sql.Date expire_date;
                        double credit_int_rate = 0.0, credit_lim = 0.0, min_pay = 0.0, bal_due = 0.0;
                        List<String> credit_cards = new ArrayList<>(); 

                        // Get all credit_card and attributes with customer_id
                        pStmt = conn.prepareStatement("SELECT * FROM credit_card p JOIN card c ON p.card_no = c.card_no WHERE c.customer_id = ? ORDER BY p.card_no ASC");
                        pStmt.setString(1, customer_id); 
                        rset = pStmt.executeQuery();
                        while((rset.next())) {
                            card_no = rset.getString("card_no");
                            card_type = "(credit card)";
                            CVV = rset.getString("CVV");
                            expire_date = rset.getDate("expire_date");
                            credit_int_rate = rset.getDouble("int_rate");
                            credit_lim = rset.getDouble("credit_lim");
                            min_pay = rset.getDouble("min_pay");
                            bal_due = rset.getDouble("bal_due");
                            System.out.printf("Card number: %s, Card type: %s, CVV: %s, Expiration date: %s, Credit Card Interest Rate: %.2f, Credit limit: %.2f, Minimum payment: %.2f, Balance due: %.2f \n", card_no, card_type, CVV, expire_date.toString(), credit_int_rate, credit_lim, min_pay, bal_due);
                            credit_cards.add(card_no); 
                        }

                        System.out.printf("Enter credit card number for payment (EX: %s): ", credit_cards.toString());
                        card_no = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify card_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM credit_card p JOIN card c ON p.card_no = c.card_no WHERE c.customer_id = ? and c.card_no = ?");
                        pStmt.setString(1, customer_id); 
                        pStmt.setString(2, card_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) { 
                            System.out.printf("Credit card number '%s' doesn't exist for customer id '%s'. \n", card_no, customer_id); 
                            continue; 
                        }
                        
                        // Get all invest_acct and attributes     
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                            bank_accts.add(acct_no); 
                        }

                        // Get all save_acct and attributes with customer_id     
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                            bank_accts.add(acct_no); 
                        }

                        // Get all check_acct and attributes with customer_id  
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no JOIN owns o ON b.acct_no = o.acct_no WHERE o.customer_id = ? ORDER BY a.acct_no DESC");
                        pStmt.setString(1, customer_id);
                        rset = pStmt.executeQuery();
                        while((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                            bank_accts.add(acct_no); 
                        }
                        
                        System.out.printf("Enter account number (EX: %s): ", bank_accts.toString());
                        acct_no = input.nextLine().toUpperCase(); System.out.printf("\n"); 

                        // Verify acct_no belongs to customer
                        pStmt = conn.prepareStatement("SELECT * FROM owns WHERE customer_id = ? and acct_no = ?");
                        pStmt.setString(1, customer_id);
                        pStmt.setString(2, acct_no);
                        rset = pStmt.executeQuery();
                        if(!(rset.next())) {
                            System.out.printf("Account number '%s' doesn't exist for customer id '%s'. \n", acct_no, customer_id); 
                            continue; 
                        }

                        // Check if acct_no is invest_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM invest_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(investing account)";
                            balance = rset.getDouble("balance");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, int_rate);
                            
                            System.out.printf("Invalid account number. Investment accounts disallow card transactions. \n");
                            continue;
                        }

                        // Validate double input for payment amount
                        System.out.printf("Enter amount for credit card payment (EX: [100.00]): ");
                        if(!(input.hasNextDouble())) {
                            input.next();
                            System.out.printf("Please input a double. \n");  
                            continue; 
                        }
                        amount = input.nextDouble(); input.nextLine(); System.out.printf("\n"); 

                        // Check if card_no is credit_card and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM credit_card p JOIN card c ON p.card_no = c.card_no WHERE c.card_no = ?");
                        pStmt.setString(1, card_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            card_no = rset.getString("card_no");
                            card_type = "(credit card)";
                            CVV = rset.getString("CVV");
                            expire_date = rset.getDate("expire_date");
                            credit_int_rate = rset.getDouble("int_rate");
                            credit_lim = rset.getDouble("credit_lim");
                            min_pay = rset.getDouble("min_pay");
                            bal_due = rset.getDouble("bal_due");
                            System.out.printf("Card number: %s, Card type: %s, CVV: %s, Expiration date: %s, Credit Card Interest Rate: %.2f, Minimum payment: %.2f, \nCredit limit: %.2f, Balance due: %.2f \n", card_no, card_type, CVV, expire_date.toString(), credit_int_rate, min_pay, credit_lim, bal_due);
                        }
                                
                        // Check if acct_no is save_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM save_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(savings account)";
                            balance = rset.getDouble("balance");
                            min_bal = rset.getDouble("min_bal");
                            int_rate = rset.getDouble("int_rate");
                            System.out.printf("Account Number: %s, Account Type: %s Account Balance: %.2f, Minimum Balance: %.2f, Interest Rate: %.2f \n", acct_no, acct_type, balance, min_bal, int_rate);
                        }

                        // Check if acct_no is check_acct and get attributes
                        pStmt = conn.prepareStatement("SELECT * FROM check_acct a JOIN bank_acct b ON a.acct_no = b.acct_no WHERE a.acct_no = ?");
                        pStmt.setString(1, acct_no);
                        rset = pStmt.executeQuery();
                        if((rset.next())) { 
                            acct_no = rset.getString("acct_no");
                            acct_type = "(checking account)";
                            balance = rset.getDouble("balance");
                            System.out.printf("Account Number: %s, Account Type: %s, Account Balance: %.2f \n", acct_no, acct_type, balance);
                        }
                        
                        System.out.printf("Customer Id '%s' would you like to continue the credit card payment of '%.2f'? [y / n]: ", customer_id, amount);
                        choice = input.next().toLowerCase().charAt(0); System.out.printf("\n"); 

                        if(choice == 'y') {
                            // If valid, update in database
                            if(balance >= amount && bal_due >= amount) {
                                // Update bal_due in credit_card
                                bal_due -= amount;
                                pStmt = conn.prepareStatement("UPDATE credit_card SET bal_due = bal_due - ? WHERE card_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, card_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance due for credit card number '%s' is '%.2f' \n", card_no, bal_due);

                                // Update balance in bank_acct
                                balance -= amount;
                                pStmt = conn.prepareStatement("UPDATE bank_acct SET balance = balance - ? WHERE acct_no = ?");
                                pStmt.setDouble(1, amount);
                                pStmt.setString(2, acct_no);
                                pStmt.executeUpdate();
                                System.out.printf("New balance for bank account '%s' is '%.2f' \n", acct_no, balance);

                                // Get transaction_id
                                pStmt = conn.prepareStatement("SELECT MAX(transaction_id) FROM (SELECT transaction_id FROM loan_transaction UNION SELECT transaction_id FROM bank_transaction UNION SELECT transaction_id FROM card_transaction) transactions");
                                rset = pStmt.executeQuery();
                                String transaction_id = " ";
                                if(rset.next()) {
                                    transaction_id = rset.getString(1);
                                }
                                // If no transactions exist, default value
                                if(transaction_id == null) { 
                                    transaction_id = "T0001"; 
                                } 
                                else { // Otherwise increment id
                                    String numPart = transaction_id.substring(1); 
                                    int num = Integer.parseInt(numPart); num++;
                                    transaction_id = "T" + String.format("%04d", num);
                                }
                                java.sql.Date transaction_date = new java.sql.Date(System.currentTimeMillis()); // Current date

                                // Insert card_transaction
                                pStmt = conn.prepareStatement("INSERT INTO card_transaction(transaction_id, amount, transaction_date, customer_id, acct_no, card_no) VALUES (?, ?, ?, ?, ?, ?)");
                                pStmt.setString(1, transaction_id);
                                pStmt.setDouble(2, -amount);
                                pStmt.setDate(3, transaction_date);
                                pStmt.setString(4, customer_id);
                                pStmt.setString(5, acct_no);
                                pStmt.setString(6, card_no);
                                pStmt.executeUpdate();
                                System.out.printf("Successful credit card transaction! \n");
                            }
                            else if(bal_due < amount){
                                System.out.printf("Payment declined. Overpaying credit card balance due. \n");
                            }
                            else {
                                System.out.printf("Payment declined. Insufficient funds in bank account. \n");
                            }
                        }
                        else if(choice == 'n') {
                            System.out.printf("Return to payment interface\n");
                        }
                        else { // Invalid input
                            System.out.printf("Please input [y / n]. \n");  
                            continue;
                        }
                        break;
                    case 3:
                        System.out.printf("Exiting interface \n");
                        break;
                    default: // Validate integer is in range
                        System.out.printf("Invalid operation not in range [1 to 3]. Try again. \n"); 
                        break;
                }
            } while(option != 3);
        } catch(SQLException sqle) {
            System.out.printf("SQLException : %s \n", sqle);
        }
    }
}