package DSA;
import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

class Transaction{
    String type;
    double amount;
    String time;
    Transaction next;

    Transaction(String type,double amount,String time){
        this.type=type;
        this.amount=amount;
        this.time=time;
    }
}

class QueueNode{
    String message;
    QueueNode next;

    QueueNode(String message){
        this.message=message;
    }
}

class Queue{

    QueueNode front=null;
    QueueNode rear=null;

    void enqueue(String message){

        QueueNode temp=new QueueNode(message);

        if(rear==null){
            front=rear=temp;
            return;
        }

        rear.next=temp;
        rear=temp;
    }

    void display(){

        if(front==null){
            System.out.println("No Transactions");
            return;
        }

        QueueNode temp=front;

        while(temp!=null){
            System.out.println(temp.message);
            temp=temp.next;
        }
    }
}

class Account{

    int accNo;
    String name;
    double balance;

    Transaction history;
    Queue transactions=new Queue();

    Account next;

    Account(int accNo,String name,double balance){
        this.accNo=accNo;
        this.name=name;
        this.balance=balance;
    }
}

class StackNode{

    int accNo;
    double amount;
    String type;
    StackNode next;

    StackNode(int accNo,double amount,String type){
        this.accNo=accNo;
        this.amount=amount;
        this.type=type;
    }
}

class LoanNode{

    int accNo;
    double amount;
    LoanNode next;

    LoanNode(int accNo,double amount){
        this.accNo=accNo;
        this.amount=amount;
    }
}

class LoanQueue{

    LoanNode front=null;
    LoanNode rear=null;

    void applyLoan(int accNo,double amount){

        LoanNode temp=new LoanNode(accNo,amount);

        if(rear==null){
            front=rear=temp;
            return;
        }

        rear.next=temp;
        rear=temp;

        System.out.println("Loan Request Added");
    }

    void processLoan(){

        if(front==null){
            System.out.println("No Loan Requests");
            return;
        }

        LoanNode temp=front;

        System.out.println("Loan Approved For Account : "+temp.accNo);
        System.out.println("Loan Amount : ₹"+temp.amount);

        front=front.next;

        if(front==null)
            rear=null;
    }

    void displayLoans(){

        LoanNode temp=front;

        if(temp==null){
            System.out.println("No Loan Requests");
            return;
        }

        while(temp!=null){

            System.out.println("Account : "+temp.accNo+" Loan : ₹"+temp.amount);

            temp=temp.next;
        }
    }
}

public class bank2{

    static Account head=null;
    static StackNode top=null;
    static LoanQueue loanQueue=new LoanQueue();

    static Scanner sc=new Scanner(System.in);

    static final String ACCOUNT_FILE="C:\\Users\\Srinikesh reddy\\OneDrive\\Documents\\Desktop\\accounts.txt";
    static final String HISTORY_FILE="C:\\Users\\Srinikesh reddy\\OneDrive\\Documents\\Desktop\\history.txt";

    static String[] accountTypes={"Savings","Current","Fixed"};
    static double[] interestRates={3.5,2.0,6.5};

    static String getTime(){

        DateTimeFormatter formatter=
        DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

        return LocalDateTime.now().format(formatter);
    }

    static void push(int accNo,double amount,String type){

        StackNode temp=new StackNode(accNo,amount,type);
        temp.next=top;
        top=temp;
    }

    static StackNode pop(){

        if(top==null) return null;

        StackNode temp=top;
        top=top.next;
        return temp;
    }

    static Account findAccount(int accNo){

        Account temp=head;

        while(temp!=null){

            if(temp.accNo==accNo)
                return temp;

            temp=temp.next;
        }

        return null;
    }

    static void addTransaction(Account acc,String type,double amount){

        String time=getTime();

        Transaction temp=new Transaction(type,amount,time);
        temp.next=acc.history;
        acc.history=temp;

        acc.transactions.enqueue(type+" ₹"+amount+" "+time);

        try{

            PrintWriter pw=new PrintWriter(new FileWriter(HISTORY_FILE,true));

            pw.println("Account Number : "+acc.accNo);
            pw.println("Transaction    : "+type);
            pw.println("Amount         : ₹"+amount);
            pw.println("Date & Time    : "+time);
            pw.println();

            pw.close();
        }
        catch(Exception e){}
    }

    static void saveAccounts(){

        try{

            PrintWriter pw=new PrintWriter(new FileWriter(ACCOUNT_FILE));

            Account temp=head;

            while(temp!=null){

                pw.println("Account Number : "+temp.accNo);
                pw.println("Name           : "+temp.name);
                pw.println("Balance        : ₹"+temp.balance);
                pw.println();

                temp=temp.next;
            }

            pw.close();
        }
        catch(Exception e){}
    }

    static void loadAccounts(){

        try{

            File file=new File(ACCOUNT_FILE);

            if(!file.exists()) return;

            Scanner fs=new Scanner(file);

            while(fs.hasNextLine()){

                String line=fs.nextLine();

                if(line.startsWith("Account Number")){

                    int accNo=Integer.parseInt(line.split(": ")[1]);

                    String nameLine=fs.nextLine();
                    String name=nameLine.split(": ")[1];

                    String balanceLine=fs.nextLine();
                    double balance=Double.parseDouble(balanceLine.split(": ")[1].replace("₹",""));

                    Account temp=new Account(accNo,name,balance);
                    temp.next=head;
                    head=temp;
                }
            }

            fs.close();
        }
        catch(Exception e){}
    }

    static void createAccount(){

        System.out.print("Enter Account Number: ");
        int accNo=sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name=sc.nextLine();

        System.out.print("Enter Initial Balance: ");
        double balance=sc.nextDouble();

        Account temp=new Account(accNo,name,balance);

        temp.next=head;
        head=temp;

        addTransaction(temp,"Account Created",balance);

        saveAccounts();

        System.out.println("Account Created Successfully");
    }

    static void deposit(){

        System.out.print("Enter Account Number: ");
        int accNo=sc.nextInt();

        System.out.print("Enter Amount: ");
        double amount=sc.nextDouble();

        Account acc=findAccount(accNo);

        if(acc==null){
            System.out.println("Account Not Found");
            return;
        }

        acc.balance+=amount;

        addTransaction(acc,"Deposit",amount);

        push(accNo,amount,"Deposit");

        saveAccounts();

        System.out.println("Amount Deposited");
    }

    static void withdraw(){

        System.out.print("Enter Account Number: ");
        int accNo=sc.nextInt();

        System.out.print("Enter Amount: ");
        double amount=sc.nextDouble();

        Account acc=findAccount(accNo);

        if(acc==null){
            System.out.println("Account Not Found");
            return;
        }

        if(amount>acc.balance){
            System.out.println("Insufficient Balance");
            return;
        }

        acc.balance-=amount;

        addTransaction(acc,"Withdraw",amount);

        push(accNo,amount,"Withdraw");

        saveAccounts();

        System.out.println("Amount Withdrawn");
    }

    static void undo(){

        StackNode last=pop();

        if(last==null){
            System.out.println("No Transaction To Undo");
            return;
        }

        Account acc=findAccount(last.accNo);

        if(last.type.equals("Deposit"))
            acc.balance-=last.amount;
        else
            acc.balance+=last.amount;

        saveAccounts();

        System.out.println("Last Transaction Undone");
    }

    public static void main(String args[]){

        loadAccounts();

        while(true){

            System.out.println("\n1 Create Account");
            System.out.println("2 Deposit");
            System.out.println("3 Withdraw");
            System.out.println("4 Undo Transaction");
            System.out.println("5 Apply Loan");
            System.out.println("6 Process Loan");
            System.out.println("7 View Loan Queue");
            System.out.println("8 Exit");

            int ch=sc.nextInt();

                        switch(ch){

                case 1: createAccount(); break;
                case 2: deposit(); break;
                case 3: withdraw(); break;
                case 4: undo(); break;

                case 5:

                    System.out.print("Account Number: ");
                    int acc=sc.nextInt();

                    System.out.print("Loan Amount: ");
                    double amt=sc.nextDouble();

                    loanQueue.applyLoan(acc,amt);
                    break;

                case 6: loanQueue.processLoan(); break;
                case 7: loanQueue.displayLoans(); break;
                case 8: System.exit(0);
            }
        }
    }
}