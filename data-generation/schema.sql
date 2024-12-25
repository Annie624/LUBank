drop table card_transaction;
drop table bank_transaction;
drop table loan_transaction;
-- drop table transaction;

drop table credit_card;
drop table debit_card;
drop table card;

drop table owns;

drop table asset;
drop table invest_acct;
drop table save_acct;
drop table check_acct;
drop table bank_acct;

drop table takes_on;

drop table unsecure_loan;
drop table secure_loan;
drop table loan;

drop table customer;



create table customer
    (customer_id varchar(10),
    customer_name varchar(40) not null,
    primary key (customer_id));



create table loan
    (loan_id varchar(10),
    int_rate numeric(5,2) check (int_rate >= 0),
    amount numeric(12,2) check (amount >= 0),
    monthly_pay numeric(12,2) check (monthly_pay >= 0),
    primary key (loan_id));

create table secure_loan
    (loan_id varchar(10),
    home_address varchar(100),
    primary key (loan_id),
    foreign key (loan_id) references loan on delete cascade);

create table unsecure_loan
    (loan_id varchar(10),
    primary key (loan_id),
    foreign key (loan_id) references loan on delete cascade);



create table takes_on 
    (customer_id varchar(10),
    loan_id varchar(10),
    primary key (customer_id, loan_id),
    foreign key (customer_id) references customer on delete cascade,
    foreign key (loan_id) references loan on delete cascade);



create table bank_acct
    (acct_no varchar(12),
    balance numeric(12,2) check (balance >= 0),
    primary key (acct_no));

create table check_acct
    (acct_no varchar(12),
    primary key (acct_no),
    foreign key (acct_no) references bank_acct on delete cascade);

create table save_acct
    (acct_no varchar(12),
    int_rate numeric(5,2) check (int_rate >= 0),
    min_bal numeric(12,2) check (min_bal >= 0),
    primary key (acct_no),
    foreign key (acct_no) references bank_acct on delete cascade);

create table invest_acct
    (acct_no varchar(12),
    int_rate numeric(5,2) check (int_rate >= 0),
    primary key (acct_no),
    foreign key (acct_no) references bank_acct on delete cascade);

create table asset
    (asset_id varchar(10),
    asset_name varchar(20) not null,
    acct_no varchar(12),
    primary key (asset_id),
    foreign key (acct_no) references invest_acct on delete cascade);



create table owns
    (customer_id varchar(10),
    acct_no varchar(12),
    primary key (customer_id, acct_no),
    foreign key (customer_id) references customer on delete cascade,
    foreign key (acct_no) references bank_acct on delete cascade);



create table card
    (card_no varchar(16),
    expire_date date,
    CVV varchar(3), 
    customer_id varchar(10),
    primary key (card_no), 
    foreign key (customer_id) references customer on delete cascade);

create table debit_card
    (card_no varchar(16),
    -- expire_date date,
    -- CVV varchar(3), 
    -- customer_id varchar(10),
    pin varchar(4),
    acct_no varchar(12),
    primary key (card_no), 
    -- foreign key (customer_id) references customer on delete cascade,
    foreign key (card_no) references card on delete cascade,
    foreign key (acct_no) references check_acct on delete cascade);

create table credit_card
    (card_no varchar(16),
    -- expire_date date,
    -- CVV varchar(3), 
    -- customer_id varchar(10),
    int_rate numeric(5,2) check (int_rate >= 0),
    credit_lim numeric(12,2) check (credit_lim >= 0),
    min_pay numeric(12,2) check (min_pay >= 0),
    bal_due numeric(12,2) check (bal_due >= 0),
    primary key (card_no),
    -- foreign key (customer_id) references customer on delete cascade
    foreign key (card_no) references card on delete cascade);



-- create table transaction
--     (transaction_id varchar(10),
--     amount numeric(12,2),
--     transaction_date date, 
--     customer_id varchar(10),
--     acct_no varchar(12),
--     primary key (transaction_id),
--     foreign key (customer_id) references customer on delete cascade,
--     foreign key (acct_no) references bank_acct on delete cascade);

create table loan_transaction
    (transaction_id varchar(10),
    amount numeric(12,2),
    transaction_date date, 
    customer_id varchar(10),
    acct_no varchar(12),
    loan_id varchar(10),
    primary key (transaction_id),
    foreign key (customer_id) references customer on delete cascade,
    foreign key (acct_no) references bank_acct on delete cascade,
    -- foreign key (transaction_id) references transaction on delete cascade,
    foreign key (loan_id) references loan on delete cascade);

create table bank_transaction
    (transaction_id varchar(10),
    amount numeric(12,2),
    transaction_date date, 
    customer_id varchar(10),
    acct_no varchar(12),
    primary key (transaction_id),
    foreign key (customer_id) references customer on delete cascade,
    foreign key (acct_no) references bank_acct on delete cascade
    -- foreign key (transaction_id) references transaction on delete cascade
    );

create table card_transaction
    (transaction_id varchar(10),
    amount numeric(12,2),
    transaction_date date, 
    customer_id varchar(10),
    acct_no varchar(12),
    card_no varchar(16),
    primary key (transaction_id),
    foreign key (customer_id) references customer on delete cascade,
    foreign key (acct_no) references bank_acct on delete cascade,
    -- foreign key (transaction_id) references transaction on delete cascade,
    foreign key (card_no) references card on delete cascade);



commit;