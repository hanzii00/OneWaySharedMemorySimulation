import java.util.Scanner;

class SharedMemory {

    private char[] buffer;
    private int size;

    private int in = 0;
    private int out = 0;
    private int count = 0;

    private boolean finished = false;

    public SharedMemory(int size) {
        this.size = size;
        buffer = new char[size];
    }

    public synchronized void write(char c) throws InterruptedException {

        // wait if buffer is full
        while (count == size) {
            wait();
        }

        buffer[in] = c;
        in = (in + 1) % size;
        count++;

        System.out.println("Sent: " + c);

        notifyAll();
    }

    public synchronized Character read() throws InterruptedException {

        // wait if buffer empty and not finished
        while (count == 0 && !finished) {
            wait();
        }

        if (count == 0 && finished) {
            return null;
        }

        char c = buffer[out];
        out = (out + 1) % size;
        count--;

        System.out.println("Received: " + c);

        notifyAll();
        return c;
    }

    public synchronized void setFinished() {
        finished = true;
        notifyAll();
    }

    public synchronized boolean isFinished() {
        return finished && count == 0;
    }
}

class Sender extends Thread {

    private SharedMemory memory;
    private String message;

    public Sender(SharedMemory memory, String message) {
        this.memory = memory;
        this.message = message;
    }

    public void run() {
        try {
            System.out.println("Initiating Sending...");

            for (char c : message.toCharArray()) {
                memory.write(c);
            }

            memory.setFinished();

            System.out.println("Sender Terminating...");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}


class Receiver extends Thread {

    private SharedMemory memory;

    public Receiver(SharedMemory memory) {
        this.memory = memory;
    }

    public void run() {
        try {
            System.out.println("Initiating Receiving...");

            while (true) {
                Character c = memory.read();

                if (c == null) break;
            }

            System.out.println("Receiver Terminating...");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class SharedMemorySimulation {

    public static void main(String[] args) throws InterruptedException {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Message: ");
        String message = sc.nextLine();

        System.out.print("Enter Buffer Size: ");
        int size = sc.nextInt();

        SharedMemory memory = new SharedMemory(size);

        Sender sender = new Sender(memory, message);
        Receiver receiver = new Receiver(memory);

        receiver.start();
        sender.start();

        sender.join();
        receiver.join();

        System.out.println("Simulation Done.");
    }
}