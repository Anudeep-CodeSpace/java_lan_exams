import java.io.*;
import java.net.*;

class Connections extends Thread {

    String RollNo;
    Socket c;

    Connections(Socket client) {
        c = client;
    }
    @Override
    public void run()
    {
        try {
            test();
        }
        catch(Exception except)
        {
            System.out.println(except);
        }
    }
    
    void test() throws Exception
    {
        BufferedReader readFromC = new BufferedReader(new InputStreamReader(c.getInputStream()));
        PrintStream writeToC = new PrintStream(c.getOutputStream());
        BufferedReader qs = new BufferedReader(new FileReader("server/questions.txt"));
        BufferedReader ans = new BufferedReader(new FileReader("server/answers.txt"));
        Thread.sleep(5000);
        int marks = 0, i = 0;
        String query, sol, reply;
        writeToC.println("Enter Your Roll Number: ");
        RollNo = readFromC.readLine().trim();
        System.out.println(RollNo + " is attempting the test.");
        while((query = qs.readLine()) != null)
        {
            writeToC.println(String.valueOf(++i) + ". " + query);
            reply = readFromC.readLine().trim();
            sol = ans.readLine();
            if(reply.equalsIgnoreCase(sol)) marks++;
        }
        writeToC.println("completed999" + marks);
        System.out.println(RollNo + " completed the test with " + marks + " marks");
        ans.close();
        qs.close();
        writeToC.close();
        readFromC.close();
        c.close();
    }
}

class Server {
    public static void main(String[] args) throws Exception
    {
        ServerSocket ss = new ServerSocket(31415);
        System.out.println("Waiting for the clients....");
        int count = 0;
        while(count++ < 3) {
            Connections client = new Connections(ss.accept());
            client.start();
        }

        System.out.println("Test ended...");
        ss.close();
    }
}