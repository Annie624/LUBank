# Project: CSE 241 Database Systems Fall 2024 

- Name: Annie Poon
- Project: LUBank

# Directory Structure

<pre>
anp426poon <-- cd
├── anp426
│   ├── LUBank.class
│   ├── Manifest.txt
│   └── ojdbc11.jar
├── LUBank
│   └── LUBank.java
├── data-generation
│   └── data.java
│   └── schema.java
├── anp426.jar
├── Makefile
└── README.md 

</pre>

# To Compile, Run, and Clean Program

Method 1:
<pre>
javac -d anp426 LUBank/LUBank.java
jar cfmv anp426.jar anp426/Manifest.txt -C anp426 LUBank.class

java -jar anp426.jar

rm -f anp426/*.class anp426.jar

</pre>

Method 2:
<pre>
make

make run

make clean

</pre>

# Assumptions
- Preferred test for 3: Existing Customer is to Enter customer id: 'C0002' cause they have: 2 checking accounts, 1 investing account, and 1 savings account to use. 1 secure and 1 unsecure loan. 
- No password/PIN validations
- Rounding is weird for doubles. When testing, it sometimes rounds up but also sometime rounds down. 
- Withdraws are not checked to be at ATM.
- Deposits over 10000 won't be authorized for online deposits and must call the bank to deposit.
- Penalties for saving account withdraws is $10.
- If after applying the penalty results in negative balance, transaction would be rejected.
- New customer can be created but they won't have a way to own an account or take on a loan or own a payment card and since they don't have account they can't create a transaction, they just exist.
- Some customer ids don't have a loan, don't have a payment card, don't have bank accounts.
- Some bank accounts have multiple owners (joint accounts).
- Some loans have multiple owners (joint loans).
- Assets are not implemented.
- Interest rates are not implemented.
- 

# Interfaces:
1. managerCLI(input, conn);
2. newCustomerCLI(input, conn);
3. customerCLI(input, conn, customer_id, customer_name);


## 1. BANK MANAGER INTERFACE: (managerCLI)
1. View total loans 
    - Displays loans table data
    - Displays total number of loans and amount in loans

2. View total accounts 
    - Displays accounts table data
    - Displays total number of accounts and balance in accounts
    
3. View totals on a per-customer basis 
    - Displays total number of loans and amount in loans for each customer
    - Displays total number of accounts and balance in accounts for each customer

4. View transaction frequency and dollar volume
    - Displays transaction table data
    - Displays number of transactions and amount in transactions for each day, month, year

## 2. NEW CUSTOMER INTERFACE: (newCustomerCLI)
1. Register new customer 
    - Generates incremented customer id for user. 
    - User enters a name. Then validate name is under 40 letters.
    - Adds new customer

## 3. CUSTOMER INTERFACE: (customerCLI)
User enters their customer id. Then validate customer id exists.
1. accountCLI(input, conn, customer_id, acct_no);
2. purchaseCLI(input, conn, customer_id);
3. paymentCLI(input, conn, customer_id);

### 3.1 DEPOSIT OR WITHDRAW INTERFACE: (accountCLI)
User selects a bank account to deposit or withdraw from. Then validate bank account number.
1. Account deposit 
    - User adds money to bank account.
    - Adds a positive amount to bank transaction.

2. Account withdraw
    - User takes out money from bank account.
    - Adds a negative amount to bank transaction.

### 3.2 PURCHASE INTERFACE: (purchaseCLI)
1. Purchase with debit card
    - User selects a debit card to pay with. Then validate card number.
    - User enters the cost of the purchase. 
    - After confirming purchase and validateing amount, linked checking account balance will be decreased accordingly. 
    - Adds a negative amount to card transaction.

2. Purchase with credit card
    - User selects a credit card to pay with. Then validate card number.
    - User enters the cost of the purchase. 
    - After confirming purchase and validateing amount, balance due of credit card will be decreased accordingly.

### 3.3 PAYMENT INTERFACE: (paymentCLI)
1. Payment on a loan 
    - User selects a loan to pay towards. Then validate loan id.
    - User selects a bank account to pay with. Then validate bank account number.
    - User enters amount they want to pay towards the loan.
    - After confirming payment and validateing amount, loan amount and account balance will be decreased accordingly.
    - Adds a negative loan amount to transaction.

2. Payment on a credit card 
    - User selects a credit card to pay towards. Then validate card number.
    - User selects a bank account to pay with. Then validate bank account number.
    - User enters amount they want to pay towards the credit card.
    - After confirming payment and validateing amount, balance due of credit card and account balance will be decreased accordingly.
    - Adds a negative amount to card transaction.

# Test Example Output

<pre>
Enter Oracle user id: [USER_ID]
Enter Oracle password for [USER_ID]: [PASSWORD]

Connected Successfully. 
LUBank menu: 
        1: Bank Manager 
        2: New Customer 
        3: Existing Customer 
        4: Exit LUBank 
Select an operation [1 to 4]: 1

BANK MANAGER INTERFACE: 

Bank manager menu: 
        1: View total loans 
        2: View total accounts 
        3: View totals on a per-customer basis 
        4: View transaction frequency and dollar volume 
        5: Exit interface 
Select an operation [1 to 5]: 5

Exiting interface. 

LUBank menu: 
        1: Bank Manager 
        2: New Customer 
        3: Existing Customer 
        4: Exit LUBank 
Select an operation [1 to 4]: 2

NEW CUSTOMER INTERFACE: 

New customer menu: 
        1: Register new customer 
        2: Exit interface 
Select an operation [1 to 2]: 1

Your new customer id: C0061 
Enter customer name or type 'c' to cancel: Annie Poon
Successfully registered customer 'Annie Poon'! 

New customer menu: 
        1: Register new customer 
        2: Exit interface 
Select an operation [1 to 2]: 2

Exiting interface.

LUBank menu: 
        1: Bank Manager 
        2: New Customer 
        3: Existing Customer 
        4: Exit LUBank 
Select an operation [1 to 4]: 3

CUSTOMER INTERFACE: 

Enter customer id [C0001 to C0061] (EX: [C0002]): c0002

Customer Id: C0002 
Customer name: Jane Doe 
Customer menu: 
        1: Account deposit/withdraw 
        2: Purchase using a card 
        3: Payment on a loan or credit card 
        4: Exit interface 
Select an operation [1 to 4]: 1

DEPOSIT OR WITHDRAW INTERFACE: 

Account Number: BA0060, Account Type: (investing account), Account Balance: 4400.00, Interest Rate: 3.90 
Account Number: BA0040, Account Type: (savings account) Account Balance: 6300.00, Minimum Balance: 1000.00, Interest Rate: 1.60 
Account Number: BA0015, Account Type: (checking account), Account Balance: 3400.00 
Account Number: BA0002, Account Type: (checking account), Account Balance: 3000.00 
Enter account number [BA0001 to BA0060] (EX: [BA0060, BA0040, BA0015, BA0002]): ba0002

Account Number: BA0002, Account Type: (checking account), Account Balance: 3000.00 
Customer Id: C0002 
Account menu: 
        1: Account deposit 
        2: Account withdraw 
        3: Exit interface 
Select an operation [1 to 3]: 1

DEPOSIT 

Enter amount to deposit [0.00 to 10000.00] (EX: [100.00]): 10000

Customer Id 'C0002' would you like to continue the deposit of '10000.00'? [y / n]: y

New balance in account 'BA0002' is '13000.00' 
Successful deposit transaction! 

Account Number: BA0002, Account Type: (checking account), Account Balance: 13000.00 
Customer Id: C0002 
Account menu: 
        1: Account deposit 
        2: Account withdraw 
        3: Exit interface 
Select an operation [1 to 3]: 2

WITHDRAW 

Enter amount to withdraw [0.00 to 13000.00] (EX: [100.00]): 100

Customer Id 'C0002' would you like to continue the withdrawal of '100.00'? [y / n]: y

New balance in account 'BA0002' is '12900.00' 
Successful withdrawal transaction! 

Account Number: BA0002, Account Type: (checking account), Account Balance: 12900.00 
Customer Id: C0002 
Account menu: 
        1: Account deposit 
        2: Account withdraw 
        3: Exit interface 
Select an operation [1 to 3]: 3

Exiting interface 

Customer Id: C0002 
Customer name: Jane Doe 
Customer menu: 
        1: Account deposit/withdraw 
        2: Purchase using a card 
        3: Payment on a loan or credit card 
        4: Exit interface 
Select an operation [1 to 4]: 2

PURCHASE INTERFACE: 

Customer Id: C0002 
Purchase menu: 
        1: Purchase with debit card
        2: Purchase with credit card
        3: Exit interface 
Select an operation [1 to 3]: 1

DEBIT CARD PURCHASE 

Card Number: P0002, Card Type: (debit card), CVV: 456, Expiration Date: 2025-05-15, PIN: 2345, Checking Account Number: BA0002, Balance: 12900.00 
Enter debit card number for purchase (EX: [P0002]): p0002

Enter cost amount of purchase (EX: [100.00]): 100

Card Number: P0002, Card Type: (debit card), CVV: 456, Expiration Date: 2025-05-15, PIN: 2345, 
Checking Account Number: BA0002, Balance: 12900.00 
Customer Id 'C0002' would you like to continue the purchase amount of '100.00'? [y / n]: y

New balance for debit card 'P0002' is '12800.00' 
Successful debit card transaction! 

Customer Id: C0002 
Purchase menu: 
        1: Purchase with debit card
        2: Purchase with credit card
        3: Exit interface 
Select an operation [1 to 3]: 2

CREDIT CARD PURCHASE 
Card Number: P0060, Card Type: (credit card), CVV: 456, Expiration Date: 2025-07-10, Credit Card Interest Rate: 15.00, Credit Limit: 9500.00, Minimum Payment: 285.00, Balance Due: 2400.00 
Enter credit card number for purchase (EX: [P0060]): p0060

Enter cost amount of purchase (EX: [100.00]): 100

Card Number: P0060, Card Type: (credit card), CVV: 456, Expiration Date: 2025-07-10, Credit Card Interest Rate: 15.00, Minimum Payment: 285.00, 
Credit Limit: 9500.00, Balance Due: 2400.00 
Customer Id 'C0002' would you like to continue the purchase amount of '100.00'? [y / n]: y

New balance due for credit card 'P0060' is '2500.00' 

Customer Id: C0002 
Purchase menu: 
        1: Purchase with debit card
        2: Purchase with credit card
        3: Exit interface 
Select an operation [1 to 3]: 3

Exiting interface 

Customer Id: C0002 
Customer name: Jane Doe 
Customer menu: 
        1: Account deposit/withdraw 
        2: Purchase using a card 
        3: Payment on a loan or credit card 
        4: Exit interface 
Select an operation [1 to 4]: 3

PAYMENT INTERFACE: 

Customer Id: C0002 
Payment menu: 
        1: Payment on a loan 
        2: Payment on a credit card 
        3: Exit interface 
Select an operation [1 to 3]: 1

LOAN PAYMENT 

Loan Id: L0002, Loan Type: (secure loan), Loan Interest Rate: 4.75, Loan Amount: 20000.00, Loan Monthly Pay: 500.00, Home Address: 456 Oak Avenue 
Loan Id: L0020, Loan Type: (secure loan), Loan Interest Rate: 4.00, Loan Amount: 15000.00, Loan Monthly Pay: 375.00, Home Address: 1708 Beech Drive 
Loan Id: L0040, Loan Type: (unsecure loan), Loan Interest Rate: 4.10, Loan Amount: 15500.00, Loan Monthly Pay: 385.00 
Enter loan id for payment ([L0002, L0020, L0040]): l0002

Account Number: BA0060, Account Type: (investing account), Account Balance: 4400.00, Interest Rate: 3.90 
Account Number: BA0040, Account Type: (savings account) Account Balance: 6300.00, Minimum Balance: 1000.00, Interest Rate: 1.60 
Account Number: BA0015, Account Type: (checking account), Account Balance: 3400.00 
Account Number: BA0002, Account Type: (checking account), Account Balance: 12800.00 
Enter account number (EX: [BA0060, BA0040, BA0015, BA0002]): ba0002

Enter amount for loan payment (EX: [100.00]): 100

Loan Id: L0002, Loan Type: (secure loan), Loan Interest Rate: 4.75, Loan Amount: 20000.00, Loan Monthly Pay: 500.00, Home Address: 456 Oak Avenue 
Account Number: BA0002, Account Type: (checking account), 
Account Balance: 12800.00 
Customer Id 'C0002' would you like to continue the loan payment of '100.00'? [y / n]: y

New amount for loan id 'L0002' is '19900.00' 
New balance for bank account 'BA0002' is '12700.00' 
Successful loan transaction! 

Customer Id: C0002 
Payment menu: 
        1: Payment on a loan 
        2: Payment on a credit card 
        3: Exit interface 
Select an operation [1 to 3]: 2

CREDIT CARD PAYMENT 

Card number: P0060, Card type: (credit card), CVV: 456, Expiration date: 2025-07-10, Credit Card Interest Rate: 15.00, Credit limit: 9500.00, Minimum payment: 285.00, Balance due: 2500.00 
Enter credit card number for payment (EX: [P0060]): p0060

Account Number: BA0060, Account Type: (investing account), Account Balance: 4400.00, Interest Rate: 3.90 
Account Number: BA0040, Account Type: (savings account) Account Balance: 6300.00, Minimum Balance: 1000.00, Interest Rate: 1.60 
Account Number: BA0015, Account Type: (checking account), Account Balance: 3400.00 
Account Number: BA0002, Account Type: (checking account), Account Balance: 12700.00 
Enter account number (EX: [BA0060, BA0040, BA0015, BA0002]): ba0002

Enter amount for credit card payment (EX: [100.00]): 100

Card number: P0060, Card type: (credit card), CVV: 456, Expiration date: 2025-07-10, Credit Card Interest Rate: 15.00, Minimum payment: 285.00, 
Credit limit: 9500.00, Balance due: 2500.00 
Account Number: BA0002, Account Type: (checking account), Account Balance: 12700.00 
Customer Id 'C0002' would you like to continue the credit card payment of '100.00'? [y / n]: y

New balance due for credit card number 'P0060' is '2400.00' 
New balance for bank account 'BA0002' is '12600.00' 
Successful credit card transaction! 

Customer Id: C0002 
Payment menu: 
        1: Payment on a loan 
        2: Payment on a credit card 
        3: Exit interface 
Select an operation [1 to 3]: 3

Exiting interface 

Customer Id: C0002 
Customer name: Jane Doe 
Customer menu: 
        1: Account deposit/withdraw 
        2: Purchase using a card 
        3: Payment on a loan or credit card 
        4: Exit interface 
Select an operation [1 to 4]: 4

Exiting interface 

LUBank menu: 
        1: Bank Manager 
        2: New Customer 
        3: Existing Customer 
        4: Exit LUBank 
Select an operation [1 to 4]: 4

Goodbye! 
Connection Closed. 

</pre>

# Resources Used

* HW4 Capacity.java for database connection code
* CSE 017 HW_2 for menu code
* ChatGPT for schema data generation and makefile that I didn't end up needing since I used one main java file